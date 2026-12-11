package gr.uoi.cs.pythia.model.operation.results;

//represents a correlation between two columns
public class CorrelationFinding {

    private final String columnA;
    private final String columnB;
    private final double correlation;

    public CorrelationFinding(String columnA, String columnB, double correlation) {
        this.columnA = columnA;
        this.columnB = columnB;
        this.correlation = correlation; //correlation coefficient
    }

    public String getColumnA() {
        return columnA;
    }

    public String getColumnB() {
        return columnB;
    }

    public double getCorrelation() {
        return correlation;
    }
}
