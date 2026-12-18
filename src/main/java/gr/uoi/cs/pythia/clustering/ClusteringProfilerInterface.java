package gr.uoi.cs.pythia.clustering;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;

import gr.uoi.cs.pythia.model.clustering.ClusteringProfile;

public interface ClusteringProfilerInterface {

	ClusteringProfile computeProfile(Dataset<Row> dataset);
	
}
