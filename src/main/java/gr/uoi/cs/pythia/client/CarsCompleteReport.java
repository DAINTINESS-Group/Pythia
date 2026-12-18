package gr.uoi.cs.pythia.client;

import gr.uoi.cs.pythia.correlations.CorrelationsMethod;
import gr.uoi.cs.pythia.engine.DatasetProfilerParameters;
import gr.uoi.cs.pythia.engine.IDatasetProfiler;
import gr.uoi.cs.pythia.engine.IDatasetProfilerFactory;
import gr.uoi.cs.pythia.histogram.generator.HistogramGeneratorType;
import gr.uoi.cs.pythia.histogram.generator.HistogramProfilerParameters;
import gr.uoi.cs.pythia.labeling.LabelingSystemConstants;
import gr.uoi.cs.pythia.labeling.Rule;
import gr.uoi.cs.pythia.labeling.RuleSet;
import gr.uoi.cs.pythia.model.Column;
import gr.uoi.cs.pythia.model.DatasetProfile;
import gr.uoi.cs.pythia.model.LabeledColumn;
import gr.uoi.cs.pythia.model.clustering.ClusteringType;
import gr.uoi.cs.pythia.model.decisiontree.DecisionTree;
import gr.uoi.cs.pythia.model.outlier.OutlierType;
import gr.uoi.cs.pythia.model.regression.RegressionType;
import gr.uoi.cs.pythia.patterns.dominance.DominanceColumnSelectionMode;
import gr.uoi.cs.pythia.regression.RegressionProfilerParameters;
import gr.uoi.cs.pythia.regression.RegressionRequest;
import gr.uoi.cs.pythia.report.ReportGeneratorConstants;
import gr.uoi.cs.pythia.util.HighlightParameters;
import org.apache.spark.sql.AnalysisException;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;

/** Run from the project root and open complete_report.md in the printed directory. */
public class CarsCompleteReport {
    public static void main(String[] args) throws AnalysisException, IOException {
        IDatasetProfiler profiler = new IDatasetProfilerFactory().createDatasetProfiler();
        profiler.registerDataset("cars_100", "src/test/resources/datasets/cars_100.csv",
                CarsFull.getCarsCsvSchema());

        // The decision tree needs a labeled target. Pythia excludes its source (price) from predictors.
        profiler.computeLabeledColumn(new RuleSet("price_band", Arrays.asList(
                new Rule("price", LabelingSystemConstants.LEQ, 15000, "low"),
                new Rule("price", LabelingSystemConstants.LEQ, 25000, "mid"),
                new Rule("price", LabelingSystemConstants.GT, 25000, "high"))));

        profiler.declareHistogramParameters(new HistogramProfilerParameters(HistogramGeneratorType.KEEP_NANS, 10));
        profiler.declareCorrelationsParameters(CorrelationsMethod.PEARSON);
        profiler.declareOutlierParameters(OutlierType.Z_SCORE, 2.0);
        profiler.declareDominanceParameters(DominanceColumnSelectionMode.USER_SPECIFIED_ONLY,
                new String[]{"price"}, new String[]{"transmission", "fuelType"});

        RegressionRequest regressions = new RegressionRequest();
        regressions.addRegression(new RegressionProfilerParameters(
                Arrays.asList("mileage"), "price", RegressionType.LINEAR, null));
        regressions.addRegression(new RegressionProfilerParameters(
                Arrays.asList("mileage", "engineSize"), "price", RegressionType.MULTIPLE_LINEAR, null));
        profiler.declareRegressionRequest(regressions);
        profiler.declareClusteringParameters(ClusteringType.KMEANS, 3,
                Arrays.asList("mileage", "price", "engineSize"));

        DatasetProfile profile = profiler.computeProfileOfDataset(new DatasetProfilerParameters(
                "results",
                true, // descriptive statistics
                true, // histograms
                true, // all pairwise correlations
                true, // decision trees
                true, // dominance
                true, // outliers
                true, // regression
                true, // clustering
                new HighlightParameters(HighlightParameters.HighlightExtractionMode.NONE, Double.MAX_VALUE)));

        Path directory = Paths.get(profile.getAuxiliaryDataOutputDirectory()).toAbsolutePath();
        profiler.generateReport(ReportGeneratorConstants.MD_REPORT, directory.toString());
        profiler.generateReport(ReportGeneratorConstants.TXT_REPORT, directory.toString());
        Path report = writeCompleteReport(profile, directory);
        System.out.println("Open the full report at " + report);
    }

    private static Path writeCompleteReport(DatasetProfile profile, Path directory) throws IOException {
        // The Markdown generator writes separate reports using FileWriter's default encoding.
        StringBuilder report = new StringBuilder();
        for (String file : Arrays.asList("statistical_report.md", "regression_report.md",
                "clustering_report.md", "high_dominance_report.md", "low_dominance_report.md")) {
            report.append(new String(Files.readAllBytes(directory.resolve(file)), Charset.defaultCharset()))
                    .append("\n\n");
        }
        String content = report.toString();
        StringBuilder details = new StringBuilder();
        for (Column column : profile.getColumns()) {
            if (!(column instanceof LabeledColumn)) continue;
            for (DecisionTree tree : ((LabeledColumn) column).getDecisionTrees()) {
                Path image = Paths.get(tree.getOutputPath()).toAbsolutePath();
                String relative = directory.relativize(image).toString().replace('\\', '/');
                content = content.replace(tree.getOutputPath(), relative);
                details.append("\n```text\n").append(tree).append("\n```\n");
            }
        }
        if (details.length() == 0) throw new IOException("No tree was produced for price_band");
        content += "\n## Price band decision paths\n\nLow up to 15,000, mid above 15,000 through 25,000, high above 25,000.\n" + details;
        return Files.write(directory.resolve("complete_report.md"), content.getBytes(StandardCharsets.UTF_8));
    }
}
