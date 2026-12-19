package gr.uoi.cs.pythia.model.operation.results;

import gr.uoi.cs.pythia.model.descriptivestatistics.DescriptiveStatisticsProfile;

//represents the descriptive statistics of a column
public class DescriptiveStatisticsFinding {

    private final String columnName;       //name of the analyzed column
    private final DescriptiveStatisticsProfile statistics;  //existing statistics profile

    public DescriptiveStatisticsFinding(String columnName, DescriptiveStatisticsProfile statistics) {
        this.columnName = columnName;
        this.statistics = statistics;
    }

    public String getColumnName() {
        return columnName;
    }

    public DescriptiveStatisticsProfile getStatistics() {
        return statistics;
    }
}
