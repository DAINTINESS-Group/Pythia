package gr.uoi.cs.pythia.model.operation.results;

import gr.uoi.cs.pythia.model.clustering.ClusteringProfile;
import java.util.List;

//holds the complete result of clustering analysis
public class ClusteringAnalysisResult {

    //original clustering profile and overall analysis info
    private final ClusteringProfile clusteringProfile;

    //all individual clusters produced during the analysis
    private final List<ClusteringFinding> findings;

    public ClusteringAnalysisResult(ClusteringProfile clusteringProfile, List<ClusteringFinding> findings) {
        this.clusteringProfile = clusteringProfile;
        this.findings = findings;
    }

    public ClusteringProfile getClusteringProfile() {
        return clusteringProfile;
    }

    public List<ClusteringFinding> getFindings() {
        return findings;
    }
}
