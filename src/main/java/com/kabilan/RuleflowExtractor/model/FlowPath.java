package com.kabilan.RuleflowExtractor.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents an execution path through the rule flow
 */
public class FlowPath {
    private String name;
    private List<String> nodes;
    private List<String> conditions;

    public FlowPath() {
        this.nodes = new ArrayList<>();
        this.conditions = new ArrayList<>();
    }

    public FlowPath(String name) {
        this();
        this.name = name;
    }

    public void addNode(String nodeId) {
        nodes.add(nodeId);
    }

    public void addCondition(String condition) {
        conditions.add(condition);
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getNodes() {
        return nodes;
    }

    public void setNodes(List<String> nodes) {
        this.nodes = nodes;
    }

    public List<String> getConditions() {
        return conditions;
    }

    public void setConditions(List<String> conditions) {
        this.conditions = conditions;
    }
}