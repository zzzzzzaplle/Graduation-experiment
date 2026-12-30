package edu.ustb.iecoregen.gwdemo;

import org.graphwalker.core.condition.EdgeCoverage;
import org.graphwalker.core.condition.ReachedVertex;
import org.graphwalker.core.generator.AStarPath;
import org.graphwalker.core.generator.CombinedPath;
import org.graphwalker.core.generator.QuickRandomPath;
import org.graphwalker.core.generator.SingletonRandomGenerator;
import org.graphwalker.core.machine.ExecutionContext;
import org.graphwalker.core.machine.Machine;
import org.graphwalker.core.machine.SimpleMachine;
import org.graphwalker.core.model.Edge;
import org.graphwalker.core.model.Element;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Runs GraphWalker deterministically on a built sequence-diagram model
 * and reconstructs independent, structured test cases.
 */
public class TestPlanGenerator {

    public static final String GENERATOR_DESCRIPTION =
            "quick_random(edge_coverage(100)) + a_star(reached_vertex(v_start))";

    private static class SequenceExecutionContext extends ExecutionContext {
    }

    public static TestPlanModel.DiagramTestPlan generate(
            SequenceDiagramJson diagram,
            String sourceFile,
            GraphWalkerBuilder.BuiltGraph built,
            long seed) {

        long startNanos = System.nanoTime();

        // Reset global random seed before every diagram for 100% reproducible results.
        SingletonRandomGenerator.setSeed(seed);

        CombinedPath generator = new CombinedPath();
        generator.addPathGenerator(new QuickRandomPath(new EdgeCoverage(100)));
        generator.addPathGenerator(new AStarPath(new ReachedVertex(GraphWalkerBuilder.START_VERTEX_ID)));

        SequenceExecutionContext context = new SequenceExecutionContext();
        context.setModel(built.model.build());
        context.setPathGenerator(generator);
        context.setNextElement(built.startVertex);

        Machine machine = new SimpleMachine(context);

        List<List<String>> rawTraversals = new ArrayList<>(); //存储原始路径
        List<String> currentEdges = new ArrayList<>(); //存储当前路径
        Set<String> visitedEdgeIds = new LinkedHashSet<>(); //存储已访问边

        while (machine.hasNextStep()) {
            machine.getNextStep();
            Element current = context.getCurrentElement();
            if (current instanceof Edge.RuntimeEdge runtimeEdge) {
                String edgeId = runtimeEdge.getId();
                visitedEdgeIds.add(edgeId);
                if (GraphWalkerBuilder.RESET_EDGE_ID.equals(edgeId)) {
                    rawTraversals.add(currentEdges);
                    currentEdges = new ArrayList<>();
                } else {
                    currentEdges.add(edgeId);
                }
            }
        }
        if (!currentEdges.isEmpty()) {
            rawTraversals.add(currentEdges);
        }

        // Deduplicate identical edge paths while preserving deterministic traversal order.
        Map<String, List<String>> uniquePaths = new LinkedHashMap<>();
        for (List<String> traversal : rawTraversals) {
            String key = String.join(">", traversal);
            uniquePaths.putIfAbsent(key, traversal);
        }

        TestPlanModel.DiagramTestPlan plan = new TestPlanModel.DiagramTestPlan();
        plan.sourceFile = sourceFile;
        plan.scenario = diagram.scenario;
        plan.title = diagram.title;
        plan.actor = diagram.actor;
        if (diagram.participants != null) {
            plan.participants.addAll(diagram.participants);
        }

        int tcIndex = 1;
        for (List<String> edgePath : uniquePaths.values()) {
            TestPlanModel.TestCase tc = materializeTestCase(
                    String.format("%s-%02d", diagram.scenario, tcIndex++),
                    edgePath,
                    built.edgeMetaById);
            plan.testCases.add(tc);
        }

        TestPlanModel.GraphStats stats = new TestPlanModel.GraphStats();
        stats.vertexCount = built.model.getVertices().size();
        stats.edgeCount = built.model.getEdges().size();
        stats.visitedEdges = visitedEdgeIds.size();
        stats.rawTraversals = rawTraversals.size();
        stats.uniqueTestCases = plan.testCases.size();
        plan.graph = stats;
        plan.elapsedMs = (System.nanoTime() - startNanos) / 1_000_000L;

        return plan;
    }

    private static TestPlanModel.TestCase materializeTestCase(
            String id,
            List<String> edgeIds,
            Map<String, GraphWalkerBuilder.EdgeMeta> edgeMetaById) {

        TestPlanModel.TestCase tc = new TestPlanModel.TestCase();
        tc.id = id;
        TestPlanModel.TestStep lastStep = null;

        for (String edgeId : edgeIds) {
            GraphWalkerBuilder.EdgeMeta meta = edgeMetaById.get(edgeId);
            if (meta == null) {
                continue;
            }
            switch (meta.kind) {
                case STEP -> {
                    TestPlanModel.TestStep step = new TestPlanModel.TestStep();
                    step.index = tc.steps.size() + 1;
                    step.target = meta.target;
                    step.call = meta.call;
                    step.expectedReturn = meta.expectedReturn;
                    step.checks.addAll(meta.checks);
                    tc.steps.add(step);
                    lastStep = step;
                }
                case EXPECT -> {
                    if (lastStep != null) {
                        if (meta.expectedReturn != null) {
                            if (lastStep.expectedReturn == null) {
                                lastStep.expectedReturn = meta.expectedReturn;
                            } else {
                                lastStep.checks.add("expect return: " + meta.expectedReturn);
                            }
                        }
                        lastStep.checks.addAll(meta.checks);
                    } else {
                        if (meta.expectedReturn != null) {
                            tc.notes.add("expect return: " + meta.expectedReturn);
                        }
                        tc.notes.addAll(meta.checks);
                    }
                }
                case ALT_BRANCH -> {
                    TestPlanModel.Choice choice = new TestPlanModel.Choice();
                    choice.kind = "alt";
                    choice.condition = meta.condition;
                    tc.choices.add(choice);
                }
                case LOOP_SKIP, LOOP_ENTER -> {
                    TestPlanModel.Choice choice = new TestPlanModel.Choice();
                    choice.kind = "loop";
                    choice.condition = meta.condition;
                    choice.iterations = meta.iterations;
                    tc.choices.add(choice);
                }
                case JOIN, RESET -> {
                    // Structural graph edges; nothing to emit in test steps.
                }
            }
        }

        if (tc.steps.isEmpty()) {
            tc.notes.add("No external operations executed on this path (e.g., outer loop skipped); verify initial state if applicable.");
        }
        return tc;
    }
}
