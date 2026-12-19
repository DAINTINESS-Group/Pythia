package gr.uoi.cs.pythia.model.operation.results;

import gr.uoi.cs.pythia.model.Column;
import gr.uoi.cs.pythia.model.outlier.OutlierProfile;
import gr.uoi.cs.pythia.model.outlier.OutlierResult;
import gr.uoi.cs.pythia.model.outlier.OutlierType;

import java.util.ArrayList;
import java.util.List;

//represents the complete result of an outlier analysis
public class OutlierAnalysisResult {

    private final OutlierType method;       //outlier detection method
    private final double threshold;         //detection threshold
    private final List<OutlierFinding> findings;    //all detected outliers

    public OutlierAnalysisResult(OutlierType method, double threshold, List<OutlierFinding> findings) {
        this.method = method;
        this.threshold = threshold;
        this.findings = findings;
    }

    public OutlierType getMethod() {
        return method;
    }

    public double getThreshold() {
        return threshold;
    }

    public List<OutlierFinding> getFindings() {
        return findings;
    }

    //creates an analytical result from existing outlier profiles
    public static OutlierAnalysisResult fromProfile(List<Column> columns, OutlierType method, double threshold) {

        List<OutlierFinding> findings = new ArrayList<>();
        //visit every column in the dataset
        for (Column column : columns) {
            OutlierProfile profile = column.getOutlierProfile();

            if (profile == null) {
                continue;
            }

            for (OutlierResult outlier : profile.getOutlierResultList()) {
                findings.add(new OutlierFinding(
                        column.getName(),
                        outlier
                ));
            }
        }
        return new OutlierAnalysisResult(method, threshold, findings);

    }

}
