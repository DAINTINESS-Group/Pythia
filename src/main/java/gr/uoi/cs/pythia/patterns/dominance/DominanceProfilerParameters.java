package gr.uoi.cs.pythia.patterns.dominance;

public class DominanceProfilerParameters {

  private DominanceColumnSelectionMode dominanceColumnSelectionMode;
  private String[] measurementColumns;
  private String[] coordinateColumns;

  public DominanceProfilerParameters(
          DominanceColumnSelectionMode dominanceColumnSelectionMode,
          String[] measurementColumns,
          String[] coordinateColumns) {
    this.dominanceColumnSelectionMode = dominanceColumnSelectionMode;
    this.measurementColumns = measurementColumns;
    this.coordinateColumns = coordinateColumns;
  }

  public DominanceColumnSelectionMode getColumnSelectionMode() {
    return dominanceColumnSelectionMode;
  }

  public String[] getMeasurementColumns() {
    return measurementColumns;
  }

  public void setMeasurementColumns(String[] measurementColumns) {
    this.measurementColumns = measurementColumns;
  }

  public String[] getCoordinateColumns() {
    return coordinateColumns;
  }

  public void setCoordinateColumns(String[] coordinateColumns) {
    this.coordinateColumns = coordinateColumns;
  }

}
