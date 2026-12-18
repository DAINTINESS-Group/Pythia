package gr.uoi.cs.pythia.correlations;

public class CorrelationProfilerFactory {

  public CorrelationProfilerInterface createCorrelationProfiler(CorrelationsMethod type) {
    switch (type) {
      case PEARSON:
        return new PearsonCorrelationProfiler();
    }
    throw new IllegalArgumentException(
        String.format("Correlations Calculator %s is not a valid calculator type.", type));
  }
}
