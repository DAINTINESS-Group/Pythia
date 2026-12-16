package gr.uoi.cs.pythia.model.operation.results;

import java.util.List;

//holds the complete result of regression analysis
public class RegressionAnalysisResult {

    //all regression models produced during the analysis
    private final List<RegressionFinding> findings;

    public RegressionAnalysisResult(List<RegressionFinding> findings) {
        this.findings = findings;
    }

    public List<RegressionFinding> getFindings() {
        return findings;
    }
}
