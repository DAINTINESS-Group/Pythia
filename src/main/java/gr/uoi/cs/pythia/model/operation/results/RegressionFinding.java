package gr.uoi.cs.pythia.model.operation.results;

import gr.uoi.cs.pythia.model.regression.RegressionProfile;

//represents an individual regression analysis finding
public class RegressionFinding {

    //original regression model and its analytical results
    private final RegressionProfile regressionProfile;

    public RegressionFinding(RegressionProfile regressionProfile) {
        this.regressionProfile = regressionProfile;
    }

    public RegressionProfile getRegressionProfile() {
        return regressionProfile;
    }
}
