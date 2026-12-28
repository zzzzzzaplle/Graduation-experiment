package edu.ustb.iecoregen.gwdemo;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Writes the structured JSON test plan and a concise Markdown preview.
 */
public class TestPlanWriter {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    public static void writeJson(TestPlanModel.TestPlanBundle bundle, Path outputPath) throws IOException {
        Files.createDirectories(outputPath.toAbsolutePath().getParent());
        String json = MAPPER.writeValueAsString(bundle) + System.lineSeparator();
        Files.writeString(outputPath, json, StandardCharsets.UTF_8);
    }

    public static void writeMarkdown(TestPlanModel.TestPlanBundle bundle, Path outputPath) throws IOException {
        Files.createDirectories(outputPath.toAbsolutePath().getParent());
        StringBuilder md = new StringBuilder();
        md.append("# GraphWalker Test Plan\n\n");
        md.append("- Engine: `").append(bundle.engine).append("`\n");
        md.append("- Generator: `").append(bundle.generator).append("`\n");
        md.append("- Seed: `").append(bundle.seed).append("`\n\n");

        md.append("## Summary\n\n");
        md.append("| Scenario | Vertices | Edges | Edge Coverage | Test Cases | Time (ms) |\n");
        md.append("| --- | ---: | ---: | ---: | ---: | ---: |\n");
        int totalCases = 0;
        for (TestPlanModel.DiagramTestPlan diagram : bundle.diagrams) {
            totalCases += diagram.testCases.size();
            int pct = diagram.graph.edgeCount == 0
                    ? 100
                    : (int) Math.round(diagram.graph.visitedEdges * 100.0 / diagram.graph.edgeCount);
            md.append("| `").append(diagram.scenario).append("` | ")
                    .append(diagram.graph.vertexCount).append(" | ")
                    .append(diagram.graph.edgeCount).append(" | ")
                    .append(pct).append("% (").append(diagram.graph.visitedEdges)
                    .append("/").append(diagram.graph.edgeCount).append(") | ")
                    .append(diagram.testCases.size()).append(" | ")
                    .append(diagram.elapsedMs).append(" |\n");
        }
        md.append("| **Total** | | | | **").append(totalCases).append("** | |\n\n");

        for (TestPlanModel.DiagramTestPlan diagram : bundle.diagrams) {
            md.append("## ").append(diagram.scenario);
            if (diagram.title != null && !diagram.title.isBlank()) {
                md.append(" — ").append(diagram.title);
            }
            md.append("\n\n");
            md.append("- Actor: `").append(diagram.actor).append("`\n");
            if (!diagram.participants.isEmpty()) {
                md.append("- Participants: `").append(String.join("`, `", diagram.participants)).append("`\n");
            }
            md.append("\n");

            for (TestPlanModel.TestCase tc : diagram.testCases) {
                md.append("### `").append(tc.id).append("`\n\n");
                if (!tc.choices.isEmpty()) {
                    md.append("**Branch / Loop Choices:**\n");
                    for (TestPlanModel.Choice choice : tc.choices) {
                        md.append("- `").append(choice.kind).append("`");
                        if (choice.iterations != null) {
                            md.append(" (iterations=").append(choice.iterations).append(")");
                        }
                        md.append(": ").append(choice.condition).append("\n");
                    }
                    md.append("\n");
                }

                if (tc.steps.isEmpty()) {
                    md.append("_No external operations executed on this path._\n\n");
                } else {
                    md.append("**Test Steps:**\n");
                    for (TestPlanModel.TestStep step : tc.steps) {
                        md.append(step.index).append(". `")
                                .append(step.target).append(".").append(step.call).append("`");
                        if (step.expectedReturn != null) {
                            md.append(" -> expect return `").append(step.expectedReturn).append("`");
                        }
                        md.append("\n");
                        List<String> checks = step.checks;
                        if (checks != null) {
                            for (String check : checks) {
                                md.append("   - check: ").append(check).append("\n");
                            }
                        }
                    }
                    md.append("\n");
                }

                if (!tc.notes.isEmpty()) {
                    md.append("**Notes:**\n");
                    for (String note : tc.notes) {
                        md.append("- ").append(note).append("\n");
                    }
                    md.append("\n");
                }
            }
        }

        Files.writeString(outputPath, md.toString(), StandardCharsets.UTF_8);
    }
}
