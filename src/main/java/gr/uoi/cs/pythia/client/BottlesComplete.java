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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

public class BottlesComplete {
    public static void main(String[] args) throws AnalysisException, IOException {
        IDatasetProfiler profiler = new IDatasetProfilerFactory().createDatasetProfiler();
        StructType schema = new StructType()
                .add("present", DataTypes.IntegerType)
                .add("scalar", DataTypes.DoubleType);
        // Encode the binary predictor numerically and keep the original file intact.
        Path input = Paths.get("results", "inputs", "bottles.csv");
        Files.createDirectories(input.getParent());
        List<String> rows = Files.readAllLines(Paths.get("src/test/resources/datasets/bottles2_clustering.csv"));
        rows.set(0, "present,scalar");
        for (int i = 1; i < rows.size(); i++) {
            rows.set(i, rows.get(i).replaceFirst("^False,", "0,").replaceFirst("^True,", "1,"));
        }
        Files.write(input, rows);
        profiler.registerDataset("bottles", input.toString(), schema);

        profiler.computeLabeledColumn(new RuleSet("presence", Arrays.asList(
                new Rule("present", LabelingSystemConstants.LEQ, 0, "absent"),
                new Rule("present", LabelingSystemConstants.GT, 0, "present"))));

        ClientReports.complete(profiler, "scalar", Arrays.asList("present"),
                Arrays.asList("scalar"), "presence");
    }
}
