package gr.uoi.cs.pythia.model.operation.results;

import gr.uoi.cs.pythia.model.Column;
import gr.uoi.cs.pythia.model.descriptivestatistics.DescriptiveStatisticsProfile;

import java.util.ArrayList;
import java.util.List;

//holds the complete result of descr.stats. analysis
public class DescriptiveStatisticsAnalysisResult {

    private final List<DescriptiveStatisticsFinding> findings;

    public DescriptiveStatisticsAnalysisResult(List<DescriptiveStatisticsFinding> findings) {
        this.findings = findings;
    }

    public List<DescriptiveStatisticsFinding> getFindings() {
        return findings;
    }


    public static DescriptiveStatisticsAnalysisResult fromProfile(List<Column> columns){
        List<DescriptiveStatisticsFinding> findings = new ArrayList<>();

        for(Column column: columns){
            DescriptiveStatisticsProfile profile = column.getDescriptiveStatisticsProfile();
             if(profile==null){
                 continue;
             }

             findings.add(new DescriptiveStatisticsFinding(
                     column.getName(),
                     profile
             ));
        }
        return new DescriptiveStatisticsAnalysisResult(findings);
    }
}
