package edu.ustb.iecoregen.gwdemo;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.graphwalker.core.model.Edge;
import org.graphwalker.core.model.Model;
import org.graphwalker.core.model.Vertex;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Deterministically converts a SequenceDiagramJson into a GraphWalker Model.
 * Every vertex and edge receives a unique ID to prevent accidental node merging.
 */
public class GraphWalkerBuilder {

    public static final String START_VERTEX_ID = "v_start";
    public static final String END_VERTEX_ID = "v_end";
    public static final String RESET_EDGE_ID = "e_reset";

    public enum EdgeKind {
        STEP,
        EXPECT,
        ALT_BRANCH,
        LOOP_SKIP,
        LOOP_ENTER,
        JOIN,
        RESET
    }

    public static class EdgeMeta {
        public final String edgeId;
        public final String edgeName;
        public final EdgeKind kind;
        public final String target;
        public final String call;
        public final String expectedReturn;
        public final List<String> checks;
        public final String condition;
        public final Integer iterations;

        public EdgeMeta(String edgeId, String edgeName, EdgeKind kind,
                        String target, String call, String expectedReturn,
                        List<String> checks, String condition, Integer iterations) {
            this.edgeId = edgeId;
            this.edgeName = edgeName;
            this.kind = kind;
            this.target = target;
            this.call = call;
            this.expectedReturn = expectedReturn;
            this.checks = checks == null ? Collections.emptyList() : List.copyOf(checks);
            this.condition = condition;
            this.iterations = iterations;
        }
    }

    public static class BuiltGraph {
        public final Model model;
        public final Vertex startVertex;
        public final Vertex endVertex;
        public final Map<String, EdgeMeta> edgeMetaById;

        public BuiltGraph(Model model, Vertex startVertex, Vertex endVertex, Map<String, EdgeMeta> edgeMetaById) {
            this.model = model;
            this.startVertex = startVertex;
            this.endVertex = endVertex;
            this.edgeMetaById = Collections.unmodifiableMap(edgeMetaById);
        }
    }

    private int counter = 0;
    private final Model model;
    private final Map<String, EdgeMeta> edgeMetaById = new LinkedHashMap<>();

    private GraphWalkerBuilder(String modelName) {
        this.model = new Model().setName(modelName).setId("m_" + sanitize(modelName));
    }

    public static BuiltGraph build(SequenceDiagramJson diagram) {
        GraphWalkerBuilder builder = new GraphWalkerBuilder(diagram.scenario);
        Vertex start = builder.addVertex(START_VERTEX_ID, START_VERTEX_ID);
        Vertex flowExit = builder.buildFlow(diagram.flow, start);
        Vertex end = builder.addVertex(END_VERTEX_ID, END_VERTEX_ID);
        builder.addEdge("e_complete", "e_complete", flowExit, end,
                new EdgeMeta("e_complete", "e_complete", EdgeKind.JOIN, null, null, null, null, null, null));
        builder.addEdge(RESET_EDGE_ID, RESET_EDGE_ID, end, start,
                new EdgeMeta(RESET_EDGE_ID, RESET_EDGE_ID, EdgeKind.RESET, null, null, null, null, null, null));
        return new BuiltGraph(builder.model, start, end, builder.edgeMetaById);
    }

    private Vertex buildFlow(List<SequenceDiagramJson.FlowNode> nodes, Vertex entry) {
        Vertex cursor = entry;
        // 拿到所有流程节点，从入口开始，逐个查看节点是什么类型
        for (SequenceDiagramJson.FlowNode node : nodes) {
            switch (node.type) {
                case "step" -> { //遇到step按照操作处理
                    int id = nextId();
                    Vertex next = addVertex("v_step_" + id, "v_step_" + id);
                    String edgeId = "e_step_" + id;
                    String edgeName = "e_step_" + id + "_" + sanitize(node.target + "_" + node.call);
                    addEdge(edgeId, edgeName, cursor, next, new EdgeMeta(
                            edgeId, edgeName, EdgeKind.STEP,
                            node.target.trim(), node.call.trim(),
                            trimOrNull(node.expectedReturn), node.checks, null, null));
                    cursor = next;
                }
                case "expect" -> {//遇到expect按照预期检查处理
                    int id = nextId();
                    Vertex next = addVertex("v_expect_" + id, "v_expect_" + id);
                    String edgeId = "e_expect_" + id;
                    String label = node.expectedReturn != null ? node.expectedReturn : "checks";
                    String edgeName = "e_expect_" + id + "_" + sanitize(label);
                    addEdge(edgeId, edgeName, cursor, next, new EdgeMeta(
                            edgeId, edgeName, EdgeKind.EXPECT,
                            null, null, trimOrNull(node.expectedReturn), node.checks, null, null));
                    cursor = next;
                }
                case "alt" -> {//按照条件分支处理
                    int altId = nextId();
                    Vertex merge = addVertex("v_alt_end_" + altId, "v_alt_end_" + altId);
                    for (int b = 0; b < node.branches.size(); b++) {
                        SequenceDiagramJson.Branch branch = node.branches.get(b);
                        int branchIndex = b + 1;
                        Vertex branchStart = addVertex(
                                "v_alt_" + altId + "_b" + branchIndex,
                                "v_alt_" + altId + "_b" + branchIndex);
                        String branchEdgeId = "e_alt_" + altId + "_b" + branchIndex;
                        String branchEdgeName = branchEdgeId + "_" + sanitize(branch.condition);
                        addEdge(branchEdgeId, branchEdgeName, cursor, branchStart, new EdgeMeta(
                                branchEdgeId, branchEdgeName, EdgeKind.ALT_BRANCH,
                                null, null, null, null, branch.condition.trim(), null));

                        Vertex branchEnd = buildFlow(branch.flow, branchStart);
                        String joinId = "e_alt_join_" + altId + "_b" + branchIndex;
                        addEdge(joinId, joinId, branchEnd, merge, new EdgeMeta(
                                joinId, joinId, EdgeKind.JOIN, null, null, null, null, null, null));
                    }
                    cursor = merge;
                }
                case "loop" -> { //按循环处理   
                    int loopId = nextId();
                    Vertex loopExit = addVertex("v_loop_end_" + loopId, "v_loop_end_" + loopId);

                    String skipId = "e_loop_skip_" + loopId;
                    String skipName = skipId + "_" + sanitize(node.condition);
                    addEdge(skipId, skipName, cursor, loopExit, new EdgeMeta(
                            skipId, skipName, EdgeKind.LOOP_SKIP,
                            null, null, null, null, node.condition.trim(), 0));

                    Vertex bodyStart = addVertex("v_loop_body_" + loopId, "v_loop_body_" + loopId);
                    String enterId = "e_loop_enter_" + loopId;
                    String enterName = enterId + "_" + sanitize(node.condition);
                    addEdge(enterId, enterName, cursor, bodyStart, new EdgeMeta(
                            enterId, enterName, EdgeKind.LOOP_ENTER,
                            null, null, null, null, node.condition.trim(), 1));

                    Vertex bodyEnd = buildFlow(node.flow, bodyStart);
                    String joinId = "e_loop_join_" + loopId;
                    addEdge(joinId, joinId, bodyEnd, loopExit, new EdgeMeta(
                            joinId, joinId, EdgeKind.JOIN, null, null, null, null, null, null));

                    cursor = loopExit;
                }
                default -> throw new IllegalStateException("Unexpected node type: " + node.type);
            }
        }
        return cursor;
    }

    private int nextId() {
        return ++counter;
    }

    private Vertex addVertex(String id, String name) {
        Vertex v = new Vertex().setId(id).setName(name);
        model.addVertex(v);
        return v;
    }

    private void addEdge(String id, String name, Vertex source, Vertex target, EdgeMeta meta) {
        Edge e = new Edge().setId(id).setName(name).setSourceVertex(source).setTargetVertex(target);
        model.addEdge(e);
        edgeMetaById.put(id, meta);
    }

    private static String trimOrNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static String sanitize(String raw) {
        if (raw == null) {
            return "item";
        }
        String cleaned = raw.toLowerCase().replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
        if (cleaned.isEmpty()) {
            return "item";
        }
        return cleaned.length() > 36 ? cleaned.substring(0, 36).replaceAll("_+$", "") : cleaned;
    }

    /**
     * Exports the built model into standard GraphWalker JSON format for inspection or CLI reuse.
     */
    public static void exportGraphWalkerJson(BuiltGraph built, Path outputPath) throws IOException {
        Files.createDirectories(outputPath.toAbsolutePath().getParent());

        List<Map<String, Object>> vertices = new ArrayList<>();
        for (Vertex v : built.model.getVertices()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", v.getId());
            item.put("name", v.getName());
            vertices.add(item);
        }

        List<Map<String, Object>> edges = new ArrayList<>();
        for (Edge e : built.model.getEdges()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", e.getId());
            item.put("name", e.getName());
            item.put("sourceVertexId", e.getSourceVertex().getId());
            item.put("targetVertexId", e.getTargetVertex().getId());
            edges.add(item);
        }

        Map<String, Object> modelObj = new LinkedHashMap<>();
        modelObj.put("name", built.model.getName());
        modelObj.put("id", built.model.getId());
        modelObj.put("startElementId", built.startVertex.getId());
        modelObj.put("vertices", vertices);
        modelObj.put("edges", edges);

        Map<String, Object> root = new LinkedHashMap<>();
        root.put("models", List.of(modelObj));

        ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        Files.writeString(outputPath, mapper.writeValueAsString(root) + System.lineSeparator(), StandardCharsets.UTF_8);
    }
}
