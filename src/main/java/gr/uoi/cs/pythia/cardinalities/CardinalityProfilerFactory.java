package gr.uoi.cs.pythia.cardinalities;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;

public class CardinalityProfilerFactory {


    private CardinalityProfilerInterface cardinalityProfiler;

    public CardinalityProfilerInterface createCardinalityProfiler(Dataset<Row> dataset,String columnName){
        cardinalityProfiler= new SparkCardinalityProfiler(dataset,columnName);
        return cardinalityProfiler;
    }

}
