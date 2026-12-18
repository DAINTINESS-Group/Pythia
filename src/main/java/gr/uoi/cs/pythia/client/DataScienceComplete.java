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

public class DataScienceComplete {
    public static void main(String[] args) throws AnalysisException, IOException {
        IDatasetProfiler profiler = new IDatasetProfilerFactory().createDatasetProfiler();
        StructType schema = new StructType()
                .add("work_year", DataTypes.IntegerType)
                .add("experience_level", DataTypes.StringType)
                .add("employment_type", DataTypes.StringType)
                .add("job_title", DataTypes.StringType)
                .add("salary", DataTypes.DoubleType)
                .add("salary_currency", DataTypes.StringType)
                .add("salary_in_usd", DataTypes.DoubleType)
                .add("employee_residence", DataTypes.StringType)
                .add("remote_ratio", DataTypes.IntegerType)
                .add("company_location", DataTypes.StringType)
                .add("company_size", DataTypes.StringType);
        profiler.registerDataset("datascience", "src/test/resources/datasets/data_science_salaries.csv", schema);

        profiler.computeLabeledColumn(new RuleSet("salary_band", Arrays.asList(
                new Rule("salary_in_usd", LabelingSystemConstants.LEQ, 80000, "low"),
                new Rule("salary_in_usd", LabelingSystemConstants.LEQ, 150000, "mid"),
                new Rule("salary_in_usd", LabelingSystemConstants.GT, 150000, "high"))));

        ClientReports.complete(profiler, "salary_in_usd", Arrays.asList("remote_ratio", "work_year"),
                Arrays.asList("salary_in_usd", "remote_ratio"), "experience_level", "company_size");
    }
}
