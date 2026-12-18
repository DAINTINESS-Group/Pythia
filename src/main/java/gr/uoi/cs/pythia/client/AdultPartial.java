package gr.uoi.cs.pythia.client;

import gr.uoi.cs.pythia.correlations.CorrelationsMethod;
import gr.uoi.cs.pythia.engine.DatasetProfilerParameters;
import gr.uoi.cs.pythia.engine.IDatasetProfiler;
import gr.uoi.cs.pythia.engine.IDatasetProfilerFactory;
import gr.uoi.cs.pythia.histogram.generator.HistogramGeneratorType;
import gr.uoi.cs.pythia.histogram.generator.HistogramProfilerParameters;
import gr.uoi.cs.pythia.model.DatasetProfile;
import gr.uoi.cs.pythia.patterns.dominance.DominanceColumnSelectionMode;
import gr.uoi.cs.pythia.util.HighlightParameters;
import org.apache.spark.sql.AnalysisException;
import org.apache.spark.sql.types.DataTypes;
import org.apache.spark.sql.types.StructType;

import java.io.IOException;

public class AdultPartial {
    public static void main(String[] args) throws AnalysisException, IOException {
        IDatasetProfiler profiler = new IDatasetProfilerFactory().createDatasetProfiler();
        StructType schema = new StructType()
                .add("id", DataTypes.IntegerType)
                .add("age", DataTypes.IntegerType)
                .add("work_class", DataTypes.StringType)
                .add("education", DataTypes.StringType)
                .add("marital_status", DataTypes.StringType)
                .add("occupation", DataTypes.StringType)
                .add("race", DataTypes.StringType)
                .add("gender", DataTypes.StringType)
                .add("hours_per_week", DataTypes.IntegerType)
                .add("native_country", DataTypes.StringType)
                .add("salary", DataTypes.StringType);
        profiler.registerDataset("adult", "src/test/resources/datasets/Adult100K.csv", schema);
        profiler.declareHistogramParameters(new HistogramProfilerParameters(HistogramGeneratorType.KEEP_NANS, 10));
        profiler.declareCorrelationsParameters(CorrelationsMethod.PEARSON);
        profiler.declareDominanceParameters(DominanceColumnSelectionMode.USER_SPECIFIED_ONLY,
                new String[]{"hours_per_week"}, new String[]{"native_country", "occupation", "gender"});

        // Statistics, histograms, correlations and dominance. No classification or model fitting.
        DatasetProfile profile = profiler.computeProfileOfDataset(new DatasetProfilerParameters(
                "results", true, true, true, false, true, false, false, false,
                new HighlightParameters(HighlightParameters.HighlightExtractionMode.NONE, Double.MAX_VALUE)));
        System.out.println("Reports saved in " + ClientReports.generateReports(profiler, profile));
    }
}
