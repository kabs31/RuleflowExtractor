package com.kabilan.RuleflowExtractor.extractor;

import com.kabilan.RuleflowExtractor.model.*;
import com.kabilan.RuleflowExtractor.model.Node;
import com.kabilan.RuleflowExtractor.model.SplitNode.Branch;
import com.kabilan.RuleflowExtractor.model.TaskNode.TaskParameter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.io.FileWriter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Main extractor class for parsing ruleflow XML files
 */
public class RuleflowExtractor {

    private static final Pattern IMPLEMENTATION_PATTERN = Pattern.compile("([^(]+)\\(([^)]*)\\)\\s*:\\s*(.+)");
    private Flow flow;
    private Map<String, String> nodeIdMapping; // Maps original IDs to generated node IDs
    private Node previousNode;
    private String lastNodeId;

    public RuleflowExtractor() {
        this.flow = new Flow();
        this.nodeIdMapping = new HashMap<>();
    }

    /**
     * Extract flow from XML file
     */
    public Flow extractFlow(String xmlFilePath) throws Exception {
        File file = new File(xmlFilePath);
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(file);
        doc.getDocumentElement().normalize();

        // Extract flow metadata
        extractFlowMetadata(doc);

        // Extract flow elements (tasks and splits)
        extractFlowElements(doc);

        // Build execution paths
        buildExecutionPaths();

        return flow;
    }

    /**
     * Extract flow metadata from document
     */
    private void extractFlowMetadata(Document doc) {
        // Get flow name
        Element root = doc.getDocumentElement();
        String flowName = root.getAttribute("name");
        flow.setFlowName(flowName);
        flow.setFlowId(flowName);

        // Get start event
        NodeList startEventList = doc.getElementsByTagName("FlowStartEventClassVH");
        if (startEventList.getLength() > 0) {
            Element startEventElement = (Element) startEventList.item(0);
            NodeList valueNodes = startEventElement.getElementsByTagName("value");
            if (valueNodes.getLength() > 0) {
                flow.setStartEvent(valueNodes.item(0).getTextContent().trim());
            }
        }
    }

    /**
     * Extract all flow elements (tasks and splits)
     */
    private void extractFlowElements(Document doc) {
        NodeList flowElementsList = doc.getElementsByTagName("FlowElementsVH");
        if (flowElementsList.getLength() > 0) {
            Element flowElementsElement = (Element) flowElementsList.item(0);
            NodeList items = flowElementsElement.getElementsByTagName("item");

            for (int i = 0; i < items.getLength(); i++) {
                Element item = (Element) items.item(i);
                String itemId = item.getAttribute("id");
                String template = item.getAttribute("template");

                if (isTaskNode(item)) {
                    TaskNode taskNode = extractTaskNode(item, itemId, 0, null);
                    if (taskNode != null) {
                        String nodeId = flow.generateNodeId();
                        taskNode.setId(nodeId);
                        nodeIdMapping.put(itemId, nodeId);
                        flow.addNode(taskNode);

                        // Link to previous node
                        if (previousNode != null) {
                            previousNode.addNextNode(nodeId);
                        }
                        previousNode = taskNode;
                        lastNodeId = nodeId;
                    }
                } else if (isSplitNode(item)) {
                    SplitNode splitNode = extractSplitNode(item, itemId, 0, null);
                    if (splitNode != null) {
                        String nodeId = flow.generateNodeId();
                        splitNode.setId(nodeId);
                        nodeIdMapping.put(itemId, nodeId);
                        flow.addNode(splitNode);

                        // Link to previous node
                        if (previousNode != null) {
                            previousNode.addNextNode(nodeId);
                        }
                        previousNode = splitNode;
                        lastNodeId = nodeId;
                    }
                }
            }
        }
    }

    /**
     * Check if element is a task node
     */
    private boolean isTaskNode(Element element) {
        NodeList taskNameList = element.getElementsByTagName("TaskNameVH");
        return taskNameList.getLength() > 0;
    }

    /**
     * Check if element is a split node
     */
    private boolean isSplitNode(Element element) {
        NodeList splitNameList = element.getElementsByTagName("SplitNameVH");
        return splitNameList.getLength() > 0;
    }

    /**
     * Extract task node from element
     */
    private TaskNode extractTaskNode(Element element, String originalId, int depth, String parent) {
        TaskNode task = new TaskNode();
        task.setOriginalId(originalId);
        task.setDepth(depth);
        task.setParent(parent);

        // Extract task name
        String taskName = getElementValue(element, "TaskNameVH");
        task.setName(taskName);

        // Extract task comments/description
        String taskComments = getElementValue(element, "TaskCommentsVH");
        if (taskComments != null && !taskComments.isEmpty()) {
            task.setDescription(taskComments);
        }

        // Extract implementation
        String implementation = getElementValue(element, "TaskImplementationVH");
        if (implementation != null && !implementation.isEmpty()) {
            task.setImplementation(implementation);

            // Parse implementation to extract parameters
            Matcher matcher = IMPLEMENTATION_PATTERN.matcher(implementation);
            if (matcher.matches()) {
                String ruleset = matcher.group(1);
                String params = matcher.group(2);
                String returnType = matcher.group(3);

                // Parse input parameters
                if (params != null && !params.isEmpty()) {
                    String[] paramArray = params.split(",");
                    for (String param : paramArray) {
                        param = param.trim();
                        task.addInput(new TaskParameter(null, param, param.toLowerCase()));
                    }
                }

                // Set output
                task.setOutput(new TaskParameter(null, returnType, returnType.toLowerCase()));
            }
        }

        // Extract actual argument values
        NodeList argumentsList = element.getElementsByTagName("TaskArgumentsVH");
        if (argumentsList.getLength() > 0) {
            Element argumentsElement = (Element) argumentsList.item(0);
            NodeList argumentItems = argumentsElement.getElementsByTagName("item");

            for (int i = 0; i < argumentItems.getLength() && i < task.getInputs().size(); i++) {
                Element argItem = (Element) argumentItems.item(i);
                String argValue = getNestedValue(argItem, "ArgumentValueVH", "value");
                if (argValue != null && i < task.getInputs().size()) {
                    task.getInputs().get(i).setValue(argValue);
                }
            }
        }

        // Extract return value
        String returnValue = getNestedValue(element, "TaskReturnValueVH", "value");
        if (returnValue != null && task.getOutput() != null) {
            task.getOutput().setValue(returnValue);
        }

        return task;
    }

    /**
     * Extract split node from element
     */
    private SplitNode extractSplitNode(Element element, String originalId, int depth, String parent) {
        SplitNode split = new SplitNode();
        split.setOriginalId(originalId);
        split.setDepth(depth);
        split.setParent(parent);

        // Extract split name
        String splitName = getElementValue(element, "SplitNameVH");
        split.setName(splitName);

        // Extract split comments/description
        String splitComments = getElementValue(element, "SplitCommentsVH");
        if (splitComments != null && !splitComments.isEmpty()) {
            split.setDescription(splitComments);
        }

        // Extract branches
        NodeList branchesList = element.getElementsByTagName("BranchesVH");
        if (branchesList.getLength() > 0) {
            Element branchesElement = (Element) branchesList.item(0);
            NodeList branchItems = branchesElement.getElementsByTagName("item");

            for (int i = 0; i < branchItems.getLength(); i++) {
                Element branchItem = (Element) branchItems.item(i);
                String branchId = branchItem.getAttribute("id");

                Branch branch = new Branch();
                branch.setBranchId("branch_" + (i + 1));

                // Extract condition
                String condition = extractCondition(branchItem);
                branch.setCondition(condition);

                // Process nested elements in branch
                processBranchElements(branchItem, branch, split.getId(), depth + 1);

                split.addBranch(branch);
            }
        }

        return split;
    }

    /**
     * Process elements within a branch
     */
    private void processBranchElements(Element branchElement, Branch branch, String parentId, int depth) {
        NodeList flowElementsList = branchElement.getElementsByTagName("BranchFlowElementsVH");
        if (flowElementsList.getLength() > 0) {
            Element flowElementsElement = (Element) flowElementsList.item(0);
            NodeList items = flowElementsElement.getElementsByTagName("item");

            Node lastBranchNode = null;
            for (int i = 0; i < items.getLength(); i++) {
                Element item = (Element) items.item(i);
                String itemId = item.getAttribute("id");

                if (isTaskNode(item)) {
                    TaskNode taskNode = extractTaskNode(item, itemId, depth, parentId);
                    if (taskNode != null) {
                        String nodeId = flow.generateNodeId();
                        taskNode.setId(nodeId);
                        nodeIdMapping.put(itemId, nodeId);
                        flow.addNode(taskNode);

                        if (i == 0) {
                            branch.addNextNode(nodeId);
                        }

                        if (lastBranchNode != null) {
                            lastBranchNode.addNextNode(nodeId);
                        }
                        lastBranchNode = taskNode;
                    }
                } else if (isSplitNode(item)) {
                    SplitNode splitNode = extractSplitNode(item, itemId, depth, parentId);
                    if (splitNode != null) {
                        String nodeId = flow.generateNodeId();
                        splitNode.setId(nodeId);
                        nodeIdMapping.put(itemId, nodeId);
                        flow.addNode(splitNode);

                        if (i == 0) {
                            branch.addNextNode(nodeId);
                        }

                        if (lastBranchNode != null) {
                            lastBranchNode.addNextNode(nodeId);
                        }
                        lastBranchNode = splitNode;
                    }
                }
            }
        }
    }

    /**
     * Extract condition from branch element
     */
    private String extractCondition(Element branchElement) {
        NodeList conditionList = branchElement.getElementsByTagName("BranchConditionVH");
        if (conditionList.getLength() > 0) {
            Element conditionElement = (Element) conditionList.item(0);
            NodeList valueNodes = conditionElement.getElementsByTagName("value");
            if (valueNodes.getLength() > 0) {
                String conditionJson = valueNodes.item(0).getTextContent().trim();
                return simplifyCondition(conditionJson);
            }
        }
        return "";
    }

    /**
     * Simplify condition JSON to readable format
     */
    private String simplifyCondition(String conditionJson) {
        if (conditionJson == null || conditionJson.isEmpty()) {
            return "";
        }

        try {
            // Parse JSON and extract key information
            if (conditionJson.contains("fqName")) {
                Pattern fqNamePattern = Pattern.compile("\"fqName\":\"([^\"]+)\"");
                Pattern opPattern = Pattern.compile("\"opValue\":\"([^\"]+)\"");
                Pattern valuePattern = Pattern.compile("\"value\":\"([^\"]+)\"");
                Pattern operatorPattern = Pattern.compile("\"operator\":\"([^\"]+)\"");

                Matcher fqNameMatcher = fqNamePattern.matcher(conditionJson);
                Matcher opMatcher = opPattern.matcher(conditionJson);
                Matcher valueMatcher = valuePattern.matcher(conditionJson);
                Matcher operatorMatcher = operatorPattern.matcher(conditionJson);

                StringBuilder result = new StringBuilder();

                if (fqNameMatcher.find()) {
                    result.append(fqNameMatcher.group(1));
                }

                if (opMatcher.find()) {
                    String operator = opMatcher.group(1);
                    operator = operator.replace("is equal to", "==")
                            .replace("is not equal to", "!=")
                            .replace("is larger than or equal to", ">=")
                            .replace("is smaller than or equal to", "<=")
                            .replace("is larger than", ">")
                            .replace("is smaller than", "<");
                    result.append(" ").append(operator);
                }

                if (valueMatcher.find()) {
                    result.append(" ").append(valueMatcher.group(1));
                }

                // Handle logical operators
                if (operatorMatcher.find() && conditionJson.contains("subGroups")) {
                    String logicalOp = operatorMatcher.group(1);
                    if (!logicalOp.equals("and")) {
                        result.append(" [").append(logicalOp.toUpperCase()).append("]");
                    }
                }

                return result.toString();
            }
        } catch (Exception e) {
            // If parsing fails, return a simplified version
            return "Complex condition";
        }

        return "Condition present";
    }

    /**
     * Build execution paths through the flow
     */
    private void buildExecutionPaths() {
        // Build common execution paths
        buildPathFromNode("node_1", "Main Flow", new ArrayList<>(), new ArrayList<>());
    }

    /**
     * Recursively build path from a node
     */
    private void buildPathFromNode(String nodeId, String pathName, List<String> visitedNodes, List<String> conditions) {
        if (nodeId == null || visitedNodes.contains(nodeId)) {
            return;
        }

        Node node = flow.getNodes().get(nodeId);
        if (node == null) {
            return;
        }

        visitedNodes.add(nodeId);

        if (node instanceof SplitNode) {
            SplitNode splitNode = (SplitNode) node;
            for (Branch branch : splitNode.getBranches()) {
                if (branch.getCondition() != null && !branch.getCondition().isEmpty()) {
                    conditions.add(branch.getCondition());
                }

                for (String nextNode : branch.getNext()) {
                    buildPathFromNode(nextNode, pathName + " - " + branch.getBranchId(),
                            new ArrayList<>(visitedNodes), new ArrayList<>(conditions));
                }
            }
        } else {
            for (String nextNode : node.getNext()) {
                buildPathFromNode(nextNode, pathName, visitedNodes, conditions);
            }
        }

        // Create path if we've reached an end node
        if (node.getNext().isEmpty() || (node instanceof SplitNode &&
                ((SplitNode) node).getBranches().stream().allMatch(b -> b.getNext().isEmpty()))) {
            FlowPath path = new FlowPath(pathName);
            path.setNodes(new ArrayList<>(visitedNodes));
            path.setConditions(new ArrayList<>(conditions));
            flow.getExecutionPaths().add(path);
        }
    }

    /**
     * Get element value by tag name
     */
    private String getElementValue(Element parent, String tagName) {
        NodeList nodeList = parent.getElementsByTagName(tagName);
        if (nodeList.getLength() > 0) {
            Element element = (Element) nodeList.item(0);
            NodeList valueNodes = element.getElementsByTagName("value");
            if (valueNodes.getLength() > 0) {
                return valueNodes.item(0).getTextContent().trim();
            }
        }
        return null;
    }

    /**
     * Get nested element value
     */
    private String getNestedValue(Element parent, String parentTag, String childTag) {
        NodeList parentList = parent.getElementsByTagName(parentTag);
        if (parentList.getLength() > 0) {
            Element parentElement = (Element) parentList.item(0);
            NodeList itemList = parentElement.getElementsByTagName("item");
            if (itemList.getLength() > 0) {
                Element itemElement = (Element) itemList.item(0);
                NodeList childList = itemElement.getElementsByTagName(childTag);
                if (childList.getLength() > 0) {
                    Element childElement = (Element) childList.item(0);
                    NodeList valueNodes = childElement.getElementsByTagName("value");
                    if (valueNodes.getLength() > 0) {
                        return valueNodes.item(0).getTextContent().trim();
                    }
                }
            }
        }
        return null;
    }

    /**
     * Export flow to JSON file
     */
    public void exportToJson(Flow flow, String outputPath) throws Exception {
        Gson gson = new GsonBuilder()
                .setPrettyPrinting()
                .disableHtmlEscaping()
                .create();

        String json = gson.toJson(flow);

        try (FileWriter writer = new FileWriter(outputPath)) {
            writer.write(json);
            System.out.println("Flow exported to: " + outputPath);
        }
    }
}