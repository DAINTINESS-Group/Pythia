package gr.uoi.cs.pythia.client;

import gr.uoi.cs.pythia.engine.DatasetProfilerParameters;
import gr.uoi.cs.pythia.engine.IDatasetProfiler;
import gr.uoi.cs.pythia.engine.IDatasetProfilerFactory;
import gr.uoi.cs.pythia.model.DatasetProfile;
import gr.uoi.cs.pythia.util.HighlightParameters;
import org.apache.spark.sql.AnalysisException;
import org.apache.spark.sql.types.DataTypes;
import org.apache.spark.sql.types.StructType;

import java.io.IOException;

public class TweetsPartial {
    public static void main(String[] args) throws AnalysisException, IOException {
        IDatasetProfiler profiler = new IDatasetProfilerFactory().createDatasetProfiler();
        StructType schema = new StructType()
                .add("id", DataTypes.StringType)
                .add("user_name", DataTypes.StringType)
                .add("user_location", DataTypes.StringType)
                .add("user_description", DataTypes.StringType)
                .add("user_created", DataTypes.TimestampType)
                .add("user_followers", DataTypes.IntegerType)
                .add("user_friends", DataTypes.IntegerType)
                .add("user_favourites", DataTypes.IntegerType)
                .add("user_verified", DataTypes.BooleanType)
                .add("date", DataTypes.TimestampType)
                .add("text", DataTypes.StringType)
                .add("hashtags", DataTypes.StringType)
                .add("source", DataTypes.StringType)
                .add("retweets", DataTypes.IntegerType)
                .add("favorites", DataTypes.IntegerType)
                .add("is_retweet", DataTypes.BooleanType);
        profiler.registerDataset("tweets", "src/test/resources/datasets/tweets.csv", schema);

        // Descriptive statistics only for the largest input.
        DatasetProfile profile = profiler.computeProfileOfDataset(new DatasetProfilerParameters(
                "results", true, false, false, false, false, false, false, false,
                new HighlightParameters(HighlightParameters.HighlightExtractionMode.NONE, Double.MAX_VALUE)));
        System.out.println("Reports saved in " + ClientReports.generateReports(profiler, profile));
    }
}
