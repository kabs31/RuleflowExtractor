package com.kabilan.RuleflowExtractor.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a Split (decision) node in the rule flow
 */
public class SplitNode extends Node {
    private List<Branch> branches;

    public SplitNode() {
        super();
        this.type = "SPLIT";
        this.branches = new ArrayList<>();
    }

    public void addBranch(Branch branch) {
        branches.add(branch);
    }

    // Getters and Setters
    public List<Branch> getBranches() {
        return branches;
    }

    public void setBranches(List<Branch> branches) {
        this.branches = branches;
    }

    /**
     * Inner class to represent a branch in a split
     */
    public static class Branch {
        private String branchId;
        private String condition;
        private List<String> next;

        public Branch() {
            this.next = new ArrayList<>();
        }

        public Branch(String branchId, String condition) {
            this();
            this.branchId = branchId;
            this.condition = condition;
        }

        public void addNextNode(String nodeId) {
            if (!next.contains(nodeId)) {
                next.add(nodeId);
            }
        }

        // Getters and Setters
        public String getBranchId() {
            return branchId;
        }

        public void setBranchId(String branchId) {
            this.branchId = branchId;
        }

        public String getCondition() {
            return condition;
        }

        public void setCondition(String condition) {
            this.condition = condition;
        }

        public List<String> getNext() {
            return next;
        }

        public void setNext(List<String> next) {
            this.next = next;
        }
    }
}