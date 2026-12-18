package gr.uoi.cs.pythia.descriptivestatistics;

public class DescriptiveStatisticsProfilerFactory {

    public DescriptiveStatisticsProfilerInterface getDefaultProfiler() {
        return new DescriptiveStatisticsProfiler();
    }
}
