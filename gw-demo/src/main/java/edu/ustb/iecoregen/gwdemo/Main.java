package edu.ustb.iecoregen.gwdemo;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * CLI entry point:
 *   Main <input-json-file-or-dir> <output-dir> [--gw-models-dir <dir>] [--seed <long>]
 *
 * Each input .json file may contain either a single sequence diagram JSON object
 * or a JSON array of sequence diagram objects.
 */
public class Main {

    private static final long DEFAULT_SEED = 42L;

    private record ParsedDiagram(String sourceLabel, SequenceDiagramJson diagram) {
    }

    public static void main(String[] args) {
        try {
            int exitCode = run(args);
            if (exitCode != 0) {
                System.exit(exitCode);
            }
        } catch (Exception e) {
            System.out.println("Status: error");
            System.out.println("Message: " + e.getMessage());
            System.exit(1);
        }
    }

    private static int run(String[] args) throws IOException {
        if (args.length < 2) {
            System.err.println("Usage: Main <input-json-file-or-dir> <output-dir> [--gw-models-dir <dir>] [--seed <long>]");
            return 2;
        }

        Path inputPath = Path.of(args[0]).toAbsolutePath().normalize();
        Path outputDir = Path.of(args[1]).toAbsolutePath().normalize();
        Path gwModelsDir = null;
        long seed = DEFAULT_SEED;

        for (int i = 2; i < args.length; i++) {
            if ("--seed".equals(args[i]) && i + 1 < args.length) {
                seed = Long.parseLong(args[++i]);
            } else if ("--gw-models-dir".equals(args[i]) && i + 1 < args.length) {
                gwModelsDir = Path.of(args[++i]).toAbsolutePath().normalize();
            } else {
                System.err.println("Unknown argument: " + args[i]);
                return 2;
            }
        }
        if (gwModelsDir == null) {
            gwModelsDir = outputDir.resolve("gw_models");
        }

        if (!Files.exists(inputPath)) {
            System.out.println("Status: validation_failed");
            System.out.println("Errors (1):");
            System.out.println("- Input path does not exist: " + args[0]);
            return 1;
        }

        List<Path> jsonFiles = collectInputFiles(inputPath);
        if (jsonFiles.isEmpty()) {
            System.out.println("Status: validation_failed");
            System.out.println("Errors (1):");
            System.out.println("- No .json files found under " + args[0] + ". Write at least one sequence diagram JSON file first.");
            return 1;
        }

        ObjectMapper mapper = new ObjectMapper();
        List<ParsedDiagram> parsedDiagrams = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        Map<String, String> seenScenarios = new HashMap<>();

        // Pass 1: parse and validate every file before writing any outputs.
        for (Path file : jsonFiles) {
            String filename = file.getFileName().toString();
            List<SequenceDiagramJson> diagrams;
            try {
                diagrams = readDiagrams(mapper, file);
            } catch (JsonProcessingException e) {
                errors.add(filename + ": invalid JSON or unsupported field: " + e.getOriginalMessage());
                continue;
            } catch (IllegalArgumentException e) {
                errors.add(e.getMessage());
                continue;
            }

            if (diagrams.isEmpty()) {
                errors.add(filename + ": JSON array contains no scenarios");
                continue;
            }

            for (int i = 0; i < diagrams.size(); i++) {
                SequenceDiagramJson diagram = diagrams.get(i);
                String label = diagrams.size() == 1 ? filename : filename + "[" + i + "]";
                if (diagram == null) {
                    errors.add(label + ": null scenario object");
                    continue;
                }
                try {
                    diagram.validate(label);
                } catch (IllegalArgumentException e) {
                    errors.add(e.getMessage());
                    continue;
                }

                String scenarioKey = diagram.scenario.trim();
                String previous = seenScenarios.putIfAbsent(scenarioKey, label);
                if (previous != null) {
                    errors.add(label + ": duplicate scenario name '" + scenarioKey + "' (already defined in " + previous + ")");
                    continue;
                }
                parsedDiagrams.add(new ParsedDiagram(label, diagram));
            }
        }

        if (!errors.isEmpty()) {
            System.out.println("Status: validation_failed");
            System.out.println("Errors (" + errors.size() + "):");
            for (String err : errors) {
                System.out.println("- " + err);
            }
            System.out.println("Fix the JSON files under " + args[0] + " and run the tool again.");
            return 1;
        }

        // Pass 2: clean stale .gw.json files, build GraphWalker models, and generate test plan.
        Files.createDirectories(outputDir);
        Files.createDirectories(gwModelsDir);
        clearStaleGwModels(gwModelsDir);

        TestPlanModel.TestPlanBundle bundle = new TestPlanModel.TestPlanBundle();
        bundle.generator = TestPlanGenerator.GENERATOR_DESCRIPTION;
        bundle.seed = seed;

        int totalCases = 0;
        List<String> summaryLines = new ArrayList<>();

        for (ParsedDiagram item : parsedDiagrams) {
            SequenceDiagramJson diagram = item.diagram();
            GraphWalkerBuilder.BuiltGraph built = GraphWalkerBuilder.build(diagram);
            GraphWalkerBuilder.exportGraphWalkerJson(built, gwModelsDir.resolve(diagram.scenario.trim() + ".gw.json"));

            TestPlanModel.DiagramTestPlan plan = TestPlanGenerator.generate(
                    diagram, item.sourceLabel(), built, seed);
            bundle.diagrams.add(plan);
            totalCases += plan.testCases.size();

            summaryLines.add(String.format("- %s: %d test case(s) (%d/%d edges, %d ms)",
                    plan.scenario,
                    plan.testCases.size(),
                    plan.graph.visitedEdges,
                    plan.graph.edgeCount,
                    plan.elapsedMs));
        }

        Path planJson = outputDir.resolve("test_plan.json");
        Path planMd = outputDir.resolve("test_plan.md");
        TestPlanWriter.writeJson(bundle, planJson);
        TestPlanWriter.writeMarkdown(bundle, planMd);

        System.out.println("Status: ok");
        System.out.printf("Diagrams: %d, Total test cases: %d (100%% edge coverage, seed=%d)%n",
                bundle.diagrams.size(), totalCases, seed);
        for (String line : summaryLines) {
            System.out.println(line);
        }
        System.out.println("Outputs:");
        System.out.println("- " + Path.of(args[1]).resolve("test_plan.json").toString().replace('\\', '/'));
        System.out.println("- " + Path.of(args[1]).resolve("test_plan.md").toString().replace('\\', '/'));
        System.out.println("- " + displayGwModelsDir(args, gwModelsDir) + " (" + bundle.diagrams.size() + " model file(s))");
        return 0;
    }

    private static String displayGwModelsDir(String[] args, Path gwModelsDir) {
        for (int i = 2; i < args.length - 1; i++) {
            if ("--gw-models-dir".equals(args[i])) {
                return args[i + 1].replace('\\', '/');
            }
        }
        return gwModelsDir.getFileName().toString();
    }

    private static void clearStaleGwModels(Path gwModelsDir) throws IOException {
        try (Stream<Path> stream = Files.list(gwModelsDir)) {
            List<Path> oldFiles = stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().toLowerCase().endsWith(".gw.json"))
                    .toList();
            for (Path old : oldFiles) {
                Files.deleteIfExists(old);
            }
        }
    }

    private static List<SequenceDiagramJson> readDiagrams(ObjectMapper mapper, Path file) throws IOException {
        String raw = Files.readString(file, StandardCharsets.UTF_8).trim();
        if (raw.startsWith("```")) {
            raw = raw.replaceFirst("^```[a-zA-Z]*\\R", "").replaceFirst("\\R```\\s*$", "").trim();
        }
        JsonNode root = mapper.readTree(raw);
        if (root == null) {
            throw new IllegalArgumentException(file.getFileName() + ": empty JSON content");
        }
        if (root.isArray()) {
            return mapper.convertValue(root, new TypeReference<List<SequenceDiagramJson>>() {});
        }
        if (root.isObject()) {
            return List.of(mapper.treeToValue(root, SequenceDiagramJson.class));
        }
        throw new IllegalArgumentException(file.getFileName() + ": expected JSON object or array of diagram objects");
    }

    private static List<Path> collectInputFiles(Path inputPath) throws IOException {
        if (Files.isRegularFile(inputPath)) {
            return List.of(inputPath);
        }
        if (!Files.isDirectory(inputPath)) {
            throw new IllegalArgumentException("Input path does not exist: " + inputPath);
        }
        List<Path> result = new ArrayList<>();
        try (Stream<Path> stream = Files.list(inputPath)) {
            stream.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().toLowerCase().endsWith(".json"))
                    .sorted(Comparator.comparing(p -> p.getFileName().toString()))
                    .forEach(result::add);
        }
        return result;
    }
}
