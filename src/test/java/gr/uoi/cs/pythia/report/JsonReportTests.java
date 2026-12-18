package gr.uoi.cs.pythia.report;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

public class JsonReportTests {
    @Rule
    public TemporaryFolder output = new TemporaryFolder();

    @Test
    public void writesCompleteProfileWithoutSparkInternals() throws Exception {
        Path directory = output.getRoot().toPath();
        AllReportTests.reportResource.getDatasetProfiler()
                .generateReport(ReportGeneratorConstants.JSON_REPORT, directory.toString());

        try (Reader reader = Files.newBufferedReader(directory.resolve("statistical_report.json"),
                StandardCharsets.UTF_8)) {
            JsonObject profile = JsonParser.parseReader(reader).getAsJsonObject();
            assertEquals("people", profile.get("alias").getAsString());
            assertEquals(3, profile.getAsJsonArray("columns").size());
            assertTrue(profile.getAsJsonArray("regressionProfiles").size() > 0);
            JsonObject clustering = profile.getAsJsonObject("clusteringProfile");
            assertEquals(3, clustering.getAsJsonArray("clusters").size());
            Path csv = directory.resolve(clustering.get("result").getAsString());
            assertEquals("clustering_results.csv", csv.getFileName().toString());
            assertTrue(Files.isRegularFile(csv));
        }
    }
}
