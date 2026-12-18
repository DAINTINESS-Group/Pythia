package gr.uoi.cs.pythia.correlations;

public class CorrelationProfilerParameters{
    public final CorrelationsMethod method;

    public CorrelationProfilerParameters(CorrelationsMethod method) {
        this.method = method;
    }

    @Override
    public String toString() {
        return "Method: " + method;
    }
}