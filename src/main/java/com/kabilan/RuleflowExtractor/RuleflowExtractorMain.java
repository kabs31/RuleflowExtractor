package com.kabilan.RuleflowExtractor;

import com.kabilan.RuleflowExtractor.extractor.RuleflowExtractor;
import com.kabilan.RuleflowExtractor.model.Flow;
import java.io.File;

/**
 * Main application class for Ruleflow Extractor
 */
public class RuleflowExtractorMain {

    public static void main(String[] args) {
        try {
            String inputFile = null;
            String outputFile = null;

            // Parse command line arguments
            if (args.length >= 1) {
                inputFile = args[0];
            } else {
                System.out.println("Usage: java -jar ruleflow-extractor.jar <input-xml-file> [output-json-file]");
                System.out.println("Example: java -jar ruleflow-extractor.jar RF_CSPRuleFlow.xml output.json");
                System.exit(1);
            }

            if (args.length >= 2) {
                outputFile = args[1];
            } else {
                // Generate output file name based on input file
                String baseName = new File(inputFile).getName();
                if (baseName.contains(".")) {
                    baseName = baseName.substring(0, baseName.lastIndexOf('.'));
                }
                outputFile = baseName + "_extracted.json";
            }

            // Check if input file exists
            File file = new File(inputFile);
            if (!file.exists()) {
                System.err.println("Error: Input file not found: " + inputFile);
                System.exit(1);
            }

            System.out.println("============================================");
            System.out.println("CEMS Ruleflow Extractor");
            System.out.println("============================================");
            System.out.println("Input file: " + inputFile);
            System.out.println("Output file: " + outputFile);
            System.out.println("Processing...");

            // Create extractor and process the file
            RuleflowExtractor extractor = new RuleflowExtractor();
            Flow flow = extractor.extractFlow(inputFile);

            // Display statistics
            System.out.println("\nExtraction Complete:");
            System.out.println("- Flow Name: " + flow.getFlowName());
            System.out.println("- Total Nodes: " + flow.getNodes().size());

            int taskCount = 0;
            int splitCount = 0;
            for (var node : flow.getNodes().values()) {
                if (node.getType().equals("TASK")) {
                    taskCount++;
                } else if (node.getType().equals("SPLIT")) {
                    splitCount++;
                }
            }

            System.out.println("  - Tasks: " + taskCount);
            System.out.println("  - Splits: " + splitCount);
            System.out.println("- Execution Paths: " + flow.getExecutionPaths().size());

            // Export to JSON
            extractor.exportToJson(flow, outputFile);

            System.out.println("\n✓ Successfully exported flow to: " + outputFile);
            System.out.println("============================================");

        } catch (Exception e) {
            System.err.println("Error processing ruleflow: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}