package edu.ustb.iecoregen.gwdemo;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;

/**
 * Minimal v1 schema for an LLM-generated JSON sequence diagram.
 * Supported flow node types: "step", "expect", "alt", "loop".
 */
public class SequenceDiagramJson {

    public String scenario;
    public String title;
    public String actor;
    public List<String> participants = new ArrayList<>();
    public List<FlowNode> flow = new ArrayList<>();

    public static class FlowNode {
        public String type;
        public String target;
        public String call;

        @JsonProperty("return")
        public String expectedReturn;

        public List<String> checks = new ArrayList<>();
        public List<Branch> branches = new ArrayList<>();
        public String condition;
        public List<FlowNode> flow = new ArrayList<>();
    }

    public static class Branch {
        public String condition;
        public List<FlowNode> flow = new ArrayList<>();
    }

    public void validate(String sourceName) {
        if (isBlank(scenario)) {
            throw new IllegalArgumentException(sourceName + ": missing required field 'scenario'");
        }
        if (isBlank(actor)) {
            throw new IllegalArgumentException(sourceName + ": missing required field 'actor'");
        }
        if (flow == null || flow.isEmpty()) {
            throw new IllegalArgumentException(sourceName + ": 'flow' must be a non-empty array");
        }
        validateFlow(flow, sourceName, "flow");
    }

    private static void validateFlow(List<FlowNode> nodes, String sourceName, String path) {
        for (int i = 0; i < nodes.size(); i++) {
            FlowNode node = nodes.get(i);
            String loc = sourceName + " (" + path + "[" + i + "])";
            if (node == null || isBlank(node.type)) {
                throw new IllegalArgumentException(loc + ": missing required field 'type'");
            }
            switch (node.type) {
                case "step" -> {
                    if (isBlank(node.target)) {
                        throw new IllegalArgumentException(loc + ": 'step' requires 'target'");
                    }
                    if (isBlank(node.call)) {
                        throw new IllegalArgumentException(loc + ": 'step' requires 'call'");
                    }
                }
                case "expect" -> {
                    boolean hasReturn = !isBlank(node.expectedReturn);
                    boolean hasChecks = node.checks != null && !node.checks.isEmpty();
                    if (!hasReturn && !hasChecks) {
                        throw new IllegalArgumentException(loc + ": 'expect' requires 'return' or non-empty 'checks'");
                    }
                }
                case "alt" -> {
                    if (node.branches == null || node.branches.size() < 2) {
                        throw new IllegalArgumentException(loc + ": 'alt' requires at least 2 branches");
                    }
                    for (int b = 0; b < node.branches.size(); b++) {
                        Branch branch = node.branches.get(b);
                        String bLoc = loc + ".branches[" + b + "]";
                        if (branch == null || isBlank(branch.condition)) {
                            throw new IllegalArgumentException(bLoc + ": branch requires 'condition'");
                        }
                        if (branch.flow == null || branch.flow.isEmpty()) {
                            throw new IllegalArgumentException(bLoc + ": branch requires non-empty 'flow'");
                        }
                        validateFlow(branch.flow, sourceName, path + "[" + i + "].branches[" + b + "].flow");
                    }
                }
                case "loop" -> {
                    if (isBlank(node.condition)) {
                        throw new IllegalArgumentException(loc + ": 'loop' requires 'condition'");
                    }
                    if (node.flow == null || node.flow.isEmpty()) {
                        throw new IllegalArgumentException(loc + ": 'loop' requires non-empty 'flow'");
                    }
                    validateFlow(node.flow, sourceName, path + "[" + i + "].flow");
                }
                default -> throw new IllegalArgumentException(
                        loc + ": unsupported node type '" + node.type + "' (expected step, expect, alt, or loop)");
            }
        }
    }

    static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
