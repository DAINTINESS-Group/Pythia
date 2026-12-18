package gr.uoi.cs.pythia.client;

import gr.uoi.cs.pythia.correlations.CorrelationsMethod;
import gr.uoi.cs.pythia.engine.DatasetProfilerParameters;
import gr.uoi.cs.pythia.engine.IDatasetProfiler;
import gr.uoi.cs.pythia.histogram.generator.HistogramGeneratorType;
import gr.uoi.cs.pythia.histogram.generator.HistogramProfilerParameters;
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

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;


/** Shared task configuration and output for the runnable examples. */
final class ClientReports {
    private ClientReports() {}

    static void complete(IDatasetProfiler profiler, String response, List<String> predictors,
                         List<String> features, String... coordinates) throws IOException {
        profiler.declareHistogramParameters(new HistogramProfilerParameters(HistogramGeneratorType.KEEP_NANS, 10));
        profiler.declareCorrelationsParameters(CorrelationsMethod.PEARSON);
        profiler.declareOutlierParameters(OutlierType.Z_SCORE, 2.0);
        profiler.declareDominanceParameters(DominanceColumnSelectionMode.USER_SPECIFIED_ONLY,
                new String[]{response}, coordinates);

        RegressionRequest regressions = new RegressionRequest();
        regressions.addRegression(new RegressionProfilerParameters(
                Arrays.asList(predictors.get(0)), response, RegressionType.LINEAR, null));
        if (predictors.size() > 1) {
            regressions.addRegression(new RegressionProfilerParameters(
                    predictors, response, RegressionType.MULTIPLE_LINEAR, null));
        }
        profiler.declareRegressionRequest(regressions);
        profiler.declareClusteringParameters(ClusteringType.KMEANS, 3, features);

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
                new HighlightParameters(HighlightParameters.HighlightExtractionMode.ALL, Double.NaN)));

        Path directory = generateReports(profiler, profile);
        System.out.println("Open the full report at " + writeCompleteReport(profile, directory));
    }

    static Path generateReports(IDatasetProfiler profiler, DatasetProfile profile) throws IOException {
        Path directory = Paths.get(profile.getAuxiliaryDataOutputDirectory()).toAbsolutePath();
        profiler.generateReport(ReportGeneratorConstants.MD_REPORT, directory.toString());
        profiler.generateReport(ReportGeneratorConstants.TXT_REPORT, directory.toString());
        profiler.generateReport(ReportGeneratorConstants.JSON_REPORT, directory.toString());
        return directory;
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
                details.append("\n## Decision paths for ").append(column.getName())
                        .append("\n\nLabel definition\n\n```sql\n")
                        .append(((LabeledColumn) column).getRuleSet().generateSparkSqlExpression())
                        .append("\n```\n\n```text\n").append(tree).append("\n```\n");
            }
        }
        if (details.length() == 0) throw new IOException("No decision tree was produced");
        content += details;
        return Files.write(directory.resolve("complete_report.md"), content.getBytes(StandardCharsets.UTF_8));
    }
}
