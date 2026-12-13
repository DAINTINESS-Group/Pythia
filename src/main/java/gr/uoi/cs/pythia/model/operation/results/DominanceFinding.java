package gr.uoi.cs.pythia.model.operation.results;

import gr.uoi.cs.pythia.model.dominance.DominanceResult;

import java.util.List;
import java.util.Map;

//represents an individual dominance analysis finding
public class DominanceFinding {

    //original dominance result containing the analysis metadata
    private final DominanceResult dominanceResult;

    private final String xCoordinateValue;
    private final double dominancePercentage;
    private final boolean dominance;
    private final String dominanceType;

    //aggregate value or aggregate marginal sum
    private final double aggregateValue;

    //additional information for two-coordinate dominance
    private final List<String> dominatedXValues;
    private final Map<String, List<String>> dominatedOnYValues;

    public DominanceFinding(DominanceResult dominanceResult, String xCoordinateValue, double dominancePercentage, boolean dominance, String dominanceType, double aggregateValue, List<String> dominatedXValues, Map<String, List<String>> dominatedOnYValues) {
        this.dominanceResult = dominanceResult;
        this.xCoordinateValue = xCoordinateValue;
        this.dominancePercentage = dominancePercentage;
        this.dominance = dominance;
        this.dominanceType = dominanceType;
        this.aggregateValue = aggregateValue;
        this.dominatedXValues = dominatedXValues;
        this.dominatedOnYValues = dominatedOnYValues;
    }

    public DominanceResult getDominanceResult() {
        return dominanceResult;
    }

    public String getXCoordinateValue() {
        return xCoordinateValue;
    }

    public double getDominancePercentage() {
        return dominancePercentage;
    }

    public boolean isDominance() {
        return dominance;
    }

    public String getDominanceType() {
        return dominanceType;
    }

    public double getAggregateValue() {
        return aggregateValue;
    }

    public List<String> getDominatedXValues() {
        return dominatedXValues;
    }

    public Map<String, List<String>> getDominatedOnYValues() {
        return dominatedOnYValues;
    }
}
