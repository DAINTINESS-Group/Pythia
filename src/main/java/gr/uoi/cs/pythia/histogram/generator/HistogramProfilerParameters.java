package gr.uoi.cs.pythia.histogram.generator;

public class HistogramProfilerParameters{
    private final HistogramGeneratorType type;
    private final int numberOfBins;

    public HistogramProfilerParameters(HistogramGeneratorType type, int numberOfBins) {
        this.type = type;
        this.numberOfBins = numberOfBins;
    }

    public int getNumberOfBins() {
        return numberOfBins;
    }
    public HistogramGeneratorType getType() {
        return type;
    }


}
