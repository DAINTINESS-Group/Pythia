package gr.uoi.cs.pythia.model.operation.results;

import gr.uoi.cs.pythia.model.Column;
import gr.uoi.cs.pythia.model.histogram.Histogram;

import java.util.ArrayList;
import java.util.List;

//holds the complete result of histogram analysis
public class HistogramAnalysisResult {

    private final List<HistogramFinding> findings;

    public HistogramAnalysisResult(List<HistogramFinding> findings) {
        this.findings = findings;
    }

    public List<HistogramFinding> getFindings() {
        return findings;
    }

    //collects both types of histograms from the column profiles
    public static HistogramAnalysisResult fromProfile(List<Column> columns){
        List<HistogramFinding> findings = new ArrayList<>();

        for(Column column: columns){
            Histogram histogram = column.getHistogram();

            if(histogram!=null){
                findings.add(new HistogramFinding(
                        histogram,
                        HistogramType.REGULAR
                ));
            }

            Histogram quartileHistogram = column.getQuartilesHistogram();

            if(quartileHistogram!=null){
                findings.add(new HistogramFinding(
                        quartileHistogram,
                        HistogramType.QUARTILES
                ));
            }
        }

        return new HistogramAnalysisResult(findings);
    }
}
