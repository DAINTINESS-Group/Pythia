package gr.uoi.cs.pythia.generalinfo;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;

public class GeneralInfoProfilerFactory {

    private GeneralInfoProfilerInterface calculator;

    public GeneralInfoProfilerInterface createGeneralInfoProfiler(Dataset<Row> dataset, String pathFile){
        calculator = new SparkGeneralInfoProfiler(dataset,pathFile);
        computeProfile();
        return calculator;
    }

    private void computeProfile(){
        calculator.calculateFileSize();
        calculator.calculateNumberOfLinesInDataset();
    }
}
