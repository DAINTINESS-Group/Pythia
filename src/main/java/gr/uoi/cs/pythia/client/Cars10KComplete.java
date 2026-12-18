package gr.uoi.cs.pythia.client;

import gr.uoi.cs.pythia.engine.IDatasetProfiler;
import gr.uoi.cs.pythia.engine.IDatasetProfilerFactory;
import gr.uoi.cs.pythia.labeling.LabelingSystemConstants;
import gr.uoi.cs.pythia.labeling.Rule;
import gr.uoi.cs.pythia.labeling.RuleSet;
import org.apache.spark.sql.AnalysisException;
import org.apache.spark.sql.types.DataTypes;
import org.apache.spark.sql.types.StructType;

import java.io.IOException;
import java.util.Arrays;

public class Cars10KComplete {
    public static void main(String[] args) throws AnalysisException, IOException {
        IDatasetProfiler profiler = new IDatasetProfilerFactory().createDatasetProfiler();
        StructType schema = new StructType()
                .add("manufacturer", DataTypes.StringType)
                .add("model", DataTypes.StringType)
                .add("year", DataTypes.StringType)
                .add("price", DataTypes.DoubleType)
                .add("transmission", DataTypes.StringType)
                .add("mileage", DataTypes.DoubleType)
                .add("fuelType", DataTypes.StringType)
                .add("tax", DataTypes.IntegerType)
                .add("mpg", DataTypes.DoubleType)
                .add("engineSize", DataTypes.DoubleType);
        profiler.registerDataset("cars10k", "src/test/resources/datasets/cars_10k.csv", schema);

        profiler.computeLabeledColumn(new RuleSet("price_band", Arrays.asList(
                new Rule("price", LabelingSystemConstants.LEQ, 15000, "low"),
                new Rule("price", LabelingSystemConstants.LEQ, 25000, "mid"),
                new Rule("price", LabelingSystemConstants.GT, 25000, "high"))));

        ClientReports.complete(profiler, "price", Arrays.asList("mileage", "engineSize"),
                Arrays.asList("mileage", "price", "engineSize"), "transmission", "fuelType");
    }
}
