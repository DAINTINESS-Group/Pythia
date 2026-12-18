package gr.uoi.cs.pythia.engine;

import gr.uoi.cs.pythia.model.Column;
import gr.uoi.cs.pythia.testshelpers.TestsDatasetSchemas;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.types.DataTypes;
import org.junit.Test;

import static org.junit.Assert.*;

public class DatasetRegistrationTest {
    @Test
    public void registerWithoutDialogAndRefreshAfterSchemaChanges() throws Exception {
        IDatasetProfiler profiler = new IDatasetProfilerFactory().createDatasetProfiler();
        String path = "src/test/resources/datasets/cars_10.csv";
        profiler.registerDataset("cars", path);
        assertTrue(profiler.getScoreCalculatorManager().getScoresPerColumnMap().containsKey("model"));

        Dataset<Row> cars = profiler.getDataset();
        // Non-numeric model names become null after this cast.
        profiler.setDataset(cars.withColumn("model", cars.col("model").cast(DataTypes.IntegerType)));
        Column model = profiler.getDatasetProfile().getColumn("model");
        assertEquals(DataTypes.IntegerType.toString(), model.getDatatype());
        assertEquals(cars.count(), model.getCardinalitiesProfile().getNumberOfNullValues());

        profiler.registerDataset("typed", path, TestsDatasetSchemas.getCarsCsvSchema());
        assertNull(profiler.getScoreCalculatorManager());
        assertEquals(DataTypes.DoubleType.toString(), profiler.getDatasetProfile().getColumn("price").getDatatype());
    }
}
