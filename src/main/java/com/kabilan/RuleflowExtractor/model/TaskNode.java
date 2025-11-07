package com.kabilan.RuleflowExtractor.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a Task node in the rule flow
 */
public class TaskNode extends Node {
    private String implementation;
    private String ruleset;
    private List<TaskParameter> inputs;
    private TaskParameter output;

    public TaskNode() {
        super();
        this.type = "TASK";
        this.inputs = new ArrayList<>();
    }

    public void addInput(TaskParameter input) {
        inputs.add(input);
    }

    // Parse implementation string to extract ruleset name
    public void parseImplementation(String impl) {
        this.implementation = impl;
        if (impl != null && impl.contains("(")) {
            this.ruleset = impl.substring(0, impl.indexOf("("));
        }
    }

    // Getters and Setters
    public String getImplementation() {
        return implementation;
    }

    public void setImplementation(String implementation) {
        this.implementation = implementation;
        parseImplementation(implementation);
    }

    public String getRuleset() {
        return ruleset;
    }

    public void setRuleset(String ruleset) {
        this.ruleset = ruleset;
    }

    public List<TaskParameter> getInputs() {
        return inputs;
    }

    public void setInputs(List<TaskParameter> inputs) {
        this.inputs = inputs;
    }

    public TaskParameter getOutput() {
        return output;
    }

    public void setOutput(TaskParameter output) {
        this.output = output;
    }

    /**
     * Inner class to represent task parameters
     */
    public static class TaskParameter {
        private String name;
        private String type;
        private String value;

        public TaskParameter(String name, String type, String value) {
            this.name = name;
            this.type = type;
            this.value = value;
        }

        // Getters and Setters
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }
}