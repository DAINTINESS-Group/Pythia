package gr.uoi.cs.pythia.model.operation.results;

import gr.uoi.cs.pythia.model.decisiontree.DecisionTree;

//represents a decision tree finding for a target column
public class DecisionTreeFinding {

    private final String targetColumnName;
    private final DecisionTree decisionTree;

    public DecisionTreeFinding(String targetColumnName, DecisionTree decisionTree) {
        this.targetColumnName = targetColumnName;
        this.decisionTree = decisionTree;
    }

    public String getTargetColumnName() {
        return targetColumnName;
    }

    public DecisionTree getDecisionTree() {
        return decisionTree;
    }
}
