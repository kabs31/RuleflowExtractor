# Ruleflow Extractor

A Java application for extracting and converting Blaze Advisor ruleflow XML files into a simplified JSON format suitable for AI agent navigation and reasoning.

## Features

- **Extracts Key Flow Elements:**
    - Tasks with rulesets, parameters, and return values
    - Split nodes with branching conditions
    - Hierarchical flow structure with parent-child relationships
    - Execution paths through the flow

- **Simplifies Complex Conditions:**
    - Converts JSON condition strings to readable format
    - Extracts field names, operators, and values
    - Preserves logical operators (AND, OR)

- **Clean JSON Output:**
    - Organized node structure with unique IDs
    - Clear navigation paths between nodes
    - No unnecessary metadata or empty values

## Project Structure

```
RuleflowExtractor/
├── pom.xml                          # Maven configuration
├── .project                          # Eclipse project file
├── .classpath                        # Eclipse classpath
├── README.md                         # This file
└── src/
    └── main/
        └── java/
            └── com/
                └── cems/
                    └── ruleflow/
                        ├── RuleflowExtractorMain.java    # Main class
                        ├── model/
                        │   ├── Flow.java                  # Flow model
                        │   ├── Node.java                  # Base node
                        │   ├── TaskNode.java              # Task node
                        │   ├── SplitNode.java             # Split node
                        │   └── FlowPath.java              # Execution path
                        └── extractor/
                            └── RuleflowExtractor.java    # Parser logic
```

## Prerequisites

- Java 11 or higher
- Maven 3.6 or higher
- Eclipse IDE (optional, for development)

## Building the Project

### Using Maven Command Line:
```bash
# Navigate to project directory
cd RuleflowExtractor

# Clean and build
mvn clean package

# The JAR file will be created in target/ruleflow-extractor-1.0.0.jar
```

### Using Eclipse:
1. Import the project: File → Import → Existing Maven Projects
2. Right-click on project → Run As → Maven build
3. Goals: `clean package`
4. Run

## Usage

### Command Line:
```bash
# Basic usage (output file will be auto-generated)
java -jar target/ruleflow-extractor-1.0.0.jar RF_CSPRuleFlow.xml

# Specify output file
java -jar target/ruleflow-extractor-1.0.0.jar RF_CSPRuleFlow.xml output.json
```

### Programmatic Usage:
```java
import com.cems.ruleflow.extractor.RuleflowExtractor;
import com.cems.ruleflow.model.Flow;

// Create extractor
RuleflowExtractor extractor = new RuleflowExtractor();

// Extract flow from XML
Flow flow = extractor.extractFlow("path/to/ruleflow.xml");

// Export to JSON
extractor.exportToJson(flow, "output.json");
```

## Output Format

The extracted JSON has the following structure:

```json
{
  "flowName": "RF_CSPRuleFlow",
  "flowId": "RF_CSPRuleFlow",
  "startEvent": "start",
  "nodes": {
    "node_1": {
      "id": "node_1",
      "originalId": "2vblzj",
      "type": "TASK",
      "name": "Prod File Check",
      "description": "if will check weather file Prod file or not",
      "implementation": "RS_ProductionFileCheck(...)",
      "ruleset": "RS_ProductionFileCheck",
      "inputs": [...],
      "output": {...},
      "next": ["node_2"],
      "depth": 0
    },
    "node_2": {
      "id": "node_2",
      "type": "SPLIT",
      "name": "CheckFileType",
      "branches": [
        {
          "branchId": "branch_1",
          "condition": "buildOutputResponseType.fileResponse.prodFileFlag == true",
          "next": ["node_3"]
        }
      ],
      "next": [],
      "depth": 0
    }
  },
  "executionPaths": [...]
}
```

## AI Agent Integration

The JSON output is optimized for AI agent navigation:

1. **Node Traversal:** Each node has a `next` array for easy navigation
2. **Condition Evaluation:** Simplified conditions in readable format
3. **Context Awareness:** Depth and parent references maintain hierarchy
4. **Path Analysis:** Pre-computed execution paths for scenario analysis

### Example AI Agent Usage:
```python
import json

# Load extracted flow
with open('output.json', 'r') as f:
    flow = json.load(f)

# Navigate through nodes
current_node = flow['nodes']['node_1']
print(f"Current: {current_node['name']}")
print(f"Type: {current_node['type']}")

# Get next nodes
for next_id in current_node['next']:
    next_node = flow['nodes'][next_id]
    print(f"Next: {next_node['name']}")
    
# Evaluate split conditions
if next_node['type'] == 'SPLIT':
    for branch in next_node['branches']:
        print(f"Branch condition: {branch['condition']}")
```

## Customization

To customize the extraction:

1. **Modify Condition Parsing:** Edit `simplifyCondition()` method in RuleflowExtractor.java
2. **Add Node Types:** Extend the Node class hierarchy in the model package
3. **Change Output Format:** Modify the model classes' structure

## Troubleshooting

- **OutOfMemoryError:** For large XML files, increase heap size:
  ```bash
  java -Xmx2g -jar ruleflow-extractor.jar large-file.xml
  ```

- **XML Parsing Errors:** Ensure the input file is well-formed XML

- **Missing Dependencies:** Run `mvn dependency:resolve` to download dependencies

## License

Internal use for CEMS Team at Optum/UnitedHealth Group

## Contact

For questions or issues, contact the CEMS development team.