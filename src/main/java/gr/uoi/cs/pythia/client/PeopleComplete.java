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

public class PeopleComplete {
    public static void main(String[] args) throws AnalysisException, IOException {
        IDatasetProfiler profiler = new IDatasetProfilerFactory().createDatasetProfiler();
        StructType schema = new StructType()
                .add("name", DataTypes.StringType)
                .add("age", DataTypes.IntegerType)
                .add("money", DataTypes.IntegerType)
                .add("region", DataTypes.StringType);
        profiler.registerDataset("people", "src/test/resources/datasets/people_complete.json", schema);

        profiler.computeLabeledColumn(new RuleSet("money_band", Arrays.asList(
                new Rule("money", LabelingSystemConstants.LEQ, 500, "low"),
                new Rule("money", LabelingSystemConstants.LEQ, 1200, "mid"),
                new Rule("money", LabelingSystemConstants.GT, 1200, "high"))));

        ClientReports.complete(profiler, "money", Arrays.asList("age"),
                Arrays.asList("age", "money"), "region");
    }
}
