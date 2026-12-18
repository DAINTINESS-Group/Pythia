package gr.uoi.cs.pythia.outliers;

import gr.uoi.cs.pythia.model.outlier.OutlierType;

public class OutlierProfilerParameters{
    public final OutlierType type;
    public final double threshold;

    public OutlierProfilerParameters(OutlierType type, double threshold) {
        this.type = type;
        this.threshold = threshold;
    }

    @Override
    public String toString() {
        return "Type: " + type + "\nThreshold: " + threshold;
    }
}