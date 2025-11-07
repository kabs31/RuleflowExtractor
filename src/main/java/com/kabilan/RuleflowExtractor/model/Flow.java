package com.kabilan.RuleflowExtractor.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents the complete rule flow structure
 */
public class Flow {
    private String flowName;
    private String flowId;
    private String startEvent;
    private Map<String, Node> nodes;
    private List<FlowPath> executionPaths;
    private int nodeCounter = 0;

    public Flow() {
        this.nodes = new LinkedHashMap<>();
        this.executionPaths = new ArrayList<>();
    }

    public void addNode(Node node) {
        nodes.put(node.getId(), node);
    }

    public String generateNodeId() {
        return "node_" + (++nodeCounter);
    }

    // Getters and Setters
    public String getFlowName() {
        return flowName;
    }

    public void setFlowName(String flowName) {
        this.flowName = flowName;
    }

    public String getFlowId() {
        return flowId;
    }

    public void setFlowId(String flowId) {
        this.flowId = flowId;
    }

    public String getStartEvent() {
        return startEvent;
    }

    public void setStartEvent(String startEvent) {
        this.startEvent = startEvent;
    }

    public Map<String, Node> getNodes() {
        return nodes;
    }

    public void setNodes(Map<String, Node> nodes) {
        this.nodes = nodes;
    }

    public List<FlowPath> getExecutionPaths() {
        return executionPaths;
    }

    public void setExecutionPaths(List<FlowPath> executionPaths) {
        this.executionPaths = executionPaths;
    }
}package com.cems.ruleflow.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents the complete rule flow structure
 */
public class Flow {
    private String flowName;
    private String flowId;
    private String startEvent;
    private Map<String, Node> nodes;
    private List<FlowPath> executionPaths;
    private int nodeCounter = 0;

    public Flow() {
        this.nodes = new LinkedHashMap<>();
        this.executionPaths = new ArrayList<>();
    }

    public void addNode(Node node) {
        nodes.put(node.getId(), node);
    }

    public String generateNodeId() {
        return "node_" + (++nodeCounter);
    }

    // Getters and Setters
    public String getFlowName() {
        return flowName;
    }

    public void setFlowName(String flowName) {
        this.flowName = flowName;
    }

    public String getFlowId() {
        return flowId;
    }

    public void setFlowId(String flowId) {
        this.flowId = flowId;
    }

    public String getStartEvent() {
        return startEvent;
    }

    public void setStartEvent(String startEvent) {
        this.startEvent = startEvent;
    }

    public Map<String, Node> getNodes() {
        return nodes;
    }

    public void setNodes(Map<String, Node> nodes) {
        this.nodes = nodes;
    }

    public List<FlowPath> getExecutionPaths() {
        return executionPaths;
    }

    public void setExecutionPaths(List<FlowPath> executionPaths) {
        this.executionPaths = executionPaths;
    }
}