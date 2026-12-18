package gr.uoi.cs.pythia.regression;

import java.util.ArrayList;
import java.util.List;

public class RegressionRequest {
	
	private List<RegressionProfilerParameters> regressionParameters;

	public RegressionRequest() {
		super();
		this.regressionParameters = new ArrayList<RegressionProfilerParameters>();
	}
	
	public void addRegression(RegressionProfilerParameters parameters) {
		regressionParameters.add(parameters);
	}

	public List<RegressionProfilerParameters> getRegressionParameters() {
		return regressionParameters;
	}

	public void setRegressionParameters(List<RegressionProfilerParameters> regressionParameters) {
		this.regressionParameters = regressionParameters;
	}

}
