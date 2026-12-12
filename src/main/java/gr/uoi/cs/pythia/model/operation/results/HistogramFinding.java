package gr.uoi.cs.pythia.model.operation.results;

import gr.uoi.cs.pythia.model.histogram.Histogram;

//represents a histogram finding for a column
public class HistogramFinding {

    private final Histogram histogram;
    private final HistogramType type;

    public HistogramFinding(Histogram histogram, HistogramType type) {
        this.histogram = histogram;
        this.type = type;
    }

    public Histogram getHistogram() {
        return histogram;
    }

    public HistogramType getType() {
        return type;
    }
}
