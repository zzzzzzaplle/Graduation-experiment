package edu.ustb.iecoregen.gwdemo;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.ArrayList;
import java.util.List;

/**
 * Structured test plan emitted from GraphWalker traversal.
 */
public class TestPlanModel {

    public static class TestPlanBundle {
        public String engine = "GraphWalker 4.3.3";
        public String generator;
        public long seed;
        public List<DiagramTestPlan> diagrams = new ArrayList<>();
    }

    public static class DiagramTestPlan {
        public String sourceFile;
        public String scenario;
        public String title;
        public String actor;
        public List<String> participants = new ArrayList<>();
        public GraphStats graph;
        public long elapsedMs;
        public List<TestCase> testCases = new ArrayList<>();
    }

    public static class GraphStats {
        public int vertexCount;
        public int edgeCount;
        public int visitedEdges;
        public int rawTraversals;
        public int uniqueTestCases;
    }

    public static class TestCase {
        public String id;
        public List<Choice> choices = new ArrayList<>();
        public List<TestStep> steps = new ArrayList<>();
        public List<String> notes = new ArrayList<>();
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Choice {
        public String kind;
        public String condition;
        public Integer iterations;
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class TestStep {
        public int index;
        public String target;
        public String call;
        public String expectedReturn;
        public List<String> checks = new ArrayList<>();
    }
}
