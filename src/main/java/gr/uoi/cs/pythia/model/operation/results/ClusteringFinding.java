package gr.uoi.cs.pythia.model.operation.results;

import gr.uoi.cs.pythia.model.clustering.Cluster;

//represents an individual clustering analysis finding
public class ClusteringFinding {

    //original cluster and its statistical info
    private final Cluster cluster;

    public ClusteringFinding(Cluster cluster) {
        this.cluster = cluster;
    }

    public Cluster getCluster() {
        return cluster;
    }
}
