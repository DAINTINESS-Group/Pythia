package gr.uoi.cs.pythia.clustering;

import gr.uoi.cs.pythia.model.DatasetProfile;

public class ClusteringProfilerFactory {
	
	public ClusteringProfilerInterface createClusteringProfiler(ClusteringProfilerParameters clusteringParameters, DatasetProfile datasetProfile) {
		switch(clusteringParameters.getType()) {
			case KMEANS:
				return new KmeansClusteringProfiler(clusteringParameters.getNumOfClusters(), datasetProfile, clusteringParameters.getSelectedFeatures());
			case DIVISIVE:
				return new DivisiveClusteringProfiler(clusteringParameters.getNumOfClusters(), datasetProfile, clusteringParameters.getSelectedFeatures());
			case GRAPH_BASED:
				return new GraphBasedClusteringProfiler(clusteringParameters.getNumOfClusters(), datasetProfile, clusteringParameters.getSelectedFeatures());
		}		
		throw new IllegalArgumentException(
			String.format("%s clustering is not a supported clustering type.", clusteringParameters.getType()));
	}
}
