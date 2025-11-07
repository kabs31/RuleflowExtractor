package com.kabilan.RuleflowExtractor.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Base class for all flow nodes (Task, Split, etc.)
 */
public abstract class Node {
    protected String id;
    protected String originalId;
    protected String type;
    protected String name;
    protected String description;
    protected List<String> next;
    protected String parent;
    protected int depth;

    public Node() {
        this.next = new ArrayList<>();
    }

    public void addNextNode(String nodeId) {
        if (!next.contains(nodeId)) {
            next.add(nodeId);
        }
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOriginalId() {
        return originalId;
    }

    public void setOriginalId(String originalId) {
        this.originalId = originalId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getNext() {
        return next;
    }

    public void setNext(List<String> next) {
        this.next = next;
    }

    public String getParent() {
        return parent;
    }

    public void setParent(String parent) {
        this.parent = parent;
    }

    public int getDepth() {
        return depth;
    }

    public void setDepth(int depth) {
        this.depth = depth;
    }
}