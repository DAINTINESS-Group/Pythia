package gr.uoi.cs.pythia.model.operation.results;

import gr.uoi.cs.pythia.model.Column;
import gr.uoi.cs.pythia.model.LabeledColumn;
import gr.uoi.cs.pythia.model.decisiontree.DecisionTree;


import java.util.ArrayList;
import java.util.List;

//holds the complete result of decision tree analysis
public class DecisionTreeAnalysisResult {

    private final List<DecisionTreeFinding> findings;

    public DecisionTreeAnalysisResult(List<DecisionTreeFinding> findings) {
        this.findings = findings;
    }

    public List<DecisionTreeFinding> getFindings() {
        return findings;
    }

    //collects decision trees from labeled columns
    public static DecisionTreeAnalysisResult fromProfile(List<Column> columns){

        //create an empty list to store all findings
        List<DecisionTreeFinding> findings = new ArrayList<>();


        for(Column column: columns){
            //check if the column is a labeled column
            if(column instanceof LabeledColumn){
                //cast to LabeledColumn to access its decision trees
                LabeledColumn labeledColumn = (LabeledColumn) column;

                //iterate over all decision trees of this labeled column
                for(DecisionTree tree: labeledColumn.getDecisionTrees()){
                    //store the target column name and its decision tree
                    findings.add(new DecisionTreeFinding(
                            labeledColumn.getName(),
                            tree
                    ));
                }
            }
        }
        return new DecisionTreeAnalysisResult(findings);
    }
}
