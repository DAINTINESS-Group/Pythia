package gr.uoi.cs.pythia.model.operation.results;

import gr.uoi.cs.pythia.correlations.CorrelationsMethod;
import gr.uoi.cs.pythia.model.Column;
import gr.uoi.cs.pythia.model.correlations.CorrelationsProfile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

//represents the complete result of a correlation analysis
public class CorrelationAnalysisResult {

    private final CorrelationsMethod method;            //correlation method used
    private final List<CorrelationFinding> findings;    //all computed correlations

    public CorrelationAnalysisResult(CorrelationsMethod method, List<CorrelationFinding> findings) {
        this.method = method;
        this.findings = findings;
    }

    public CorrelationsMethod getMethod() {
        return method;
    }

    public List<CorrelationFinding> getFindings() {
        return findings;
    }

    //creates an analytical result from existing correlation profiles
    public static CorrelationAnalysisResult fromProfile(List<Column> columns, CorrelationsMethod method){

        List<CorrelationFinding> findings = new ArrayList<>();

        //visit every column in the dataset
        for(Column column: columns){
            CorrelationsProfile profile = column.getCorrelationsProfile();

            //skip columns without correlation profile
            if(profile==null){
                continue;
            }

            //convert each stored correlation into a finding
            for(Map.Entry<String, Double> entry: profile.getAllCorrelations().entrySet()){
                findings.add(new CorrelationFinding(
                        column.getName(),
                        entry.getKey(),
                        entry.getValue()
                ));
            }
        }
        return new CorrelationAnalysisResult(method, findings);
    }
}
