package gr.uoi.cs.pythia.report;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonNull;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import gr.uoi.cs.pythia.model.DatasetProfile;
import org.apache.spark.mllib.tree.model.Node;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;

public class JsonReportGenerator implements IReportGenerator {

    @Override
    public void produceReport(DatasetProfile profile, String directory) throws IOException {
        Path output = Paths.get(directory).toAbsolutePath().normalize();
        // Keep the profile and decision paths, without traversing Spark's execution plan.
        JsonSerializer<Double> number = (value, type, context) ->
                Double.isFinite(value) ? new JsonPrimitive(value) : JsonNull.INSTANCE;
        Gson gson = new GsonBuilder()
                .registerTypeAdapter(Double.class, number)
                .registerTypeAdapter(double.class, number)
                .registerTypeAdapter(DecimalFormat.class, (JsonSerializer<DecimalFormat>)
                        (format, type, context) -> JsonNull.INSTANCE)
                .registerTypeHierarchyAdapter(Dataset.class, (JsonSerializer<Dataset<?>>)
                        (data, type, context) -> {
                            Path csv = Paths.get(profile.getAuxiliaryDataOutputDirectory(), "clustering_results.csv")
                                    .toAbsolutePath().normalize();
                            return new JsonPrimitive(output.equals(csv.getParent())
                                    ? csv.getFileName().toString() : csv.toString());
                        })
                .registerTypeHierarchyAdapter(Node.class, (JsonSerializer<Node>)
                        (node, type, context) -> new JsonPrimitive(node.id()))
                .registerTypeHierarchyAdapter(Row.class, (JsonSerializer<Row>) (row, type, context) -> {
                    JsonArray values = new JsonArray();
                    for (int i = 0; i < row.size(); i++) {
                        values.add(context.serialize(row.get(i)));
                    }
                    return values;
                })
                .setPrettyPrinting()
                .create();
        try (Writer writer = Files.newBufferedWriter(output.resolve("statistical_report.json"),
                StandardCharsets.UTF_8)) {
            gson.toJson(profile, writer);
        }
    }
}
