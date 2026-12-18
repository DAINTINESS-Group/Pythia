package gr.uoi.cs.pythia.clustering;

import gr.uoi.cs.pythia.model.clustering.Cluster;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.ml.clustering.KMeansModel;
import java.util.List;

import org.apache.spark.ml.clustering.KMeans;
import gr.uoi.cs.pythia.model.clustering.ClusteringProfile;
import gr.uoi.cs.pythia.model.DatasetProfile;
import gr.uoi.cs.pythia.model.clustering.ClusteringType;


public class KmeansClusteringProfiler extends GeneralClusteringProfiler{
	
	private final int numOfClusters;
	private final List<String> selectedFeatures;
	
	public KmeansClusteringProfiler(int numOfClusters, DatasetProfile datasetProfile, List<String> selectedFeatures) {
		super(datasetProfile);
		this.numOfClusters = numOfClusters;
		this.selectedFeatures = selectedFeatures;
	}
	
	@Override
	public ClusteringProfile computeProfile(Dataset<Row> dataset) {
		Dataset<Row> categoricalDataset = getCategoricalDataset(dataset, selectedFeatures);
		String[] featureColumns = getFeatureColumns(categoricalDataset);
		Dataset<Row> assembledData = getAssembledData(categoricalDataset, featureColumns);

	    // Perform K-means clustering
	    KMeans kmeans = new KMeans()
	            .setK(numOfClusters)
	            .setFeaturesCol("features")
	            .setPredictionCol("cluster");

	    KMeansModel model = kmeans.fit(assembledData);
	    Dataset<Row> predictions = model.transform(assembledData);
	    
	    double meanSilhuette = calculateMeanSilhouetteScore(predictions, "cluster", "features");
	    
	    List<Cluster> clusters = retrieveClusters(predictions, numOfClusters, featureColumns);

	    double error = calculateError(clusters);
	    
	    ClusteringProfile result = setupClusteringProfile(ClusteringType.KMEANS, error, predictions.drop("features"), clusters, meanSilhuette);
	    datasetProfile.setClusteringProfile(result);
	    createResultCsv(predictions.drop("features"));
	    return result;
	}

}
