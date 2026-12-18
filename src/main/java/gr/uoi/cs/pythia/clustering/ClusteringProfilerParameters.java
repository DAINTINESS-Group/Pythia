package gr.uoi.cs.pythia.clustering;

import java.util.List;

import gr.uoi.cs.pythia.model.clustering.ClusteringType;

public class ClusteringProfilerParameters {
	
	private ClusteringType type;
	private final int numOfClusters;
	private List<String> selectedFeatures;
	

	public ClusteringProfilerParameters(ClusteringType type, int numOfClusters, List<String> selectedFeatures) {
		super();
		this.type = type;
		this.numOfClusters = numOfClusters;
		this.selectedFeatures = selectedFeatures;
	}
	
		
	public List<String> getSelectedFeatures() {
		return selectedFeatures;
	}
	
	public void setSelectedFeatures(List<String> selectedFeatures) {
		this.selectedFeatures = selectedFeatures;
	}

	public ClusteringType getType() {
		return type;
	}

	public int getNumOfClusters() {
		return numOfClusters;
	}

	public void setType(ClusteringType type) {
		this.type = type;
	}

}
