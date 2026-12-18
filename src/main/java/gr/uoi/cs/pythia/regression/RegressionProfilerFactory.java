package gr.uoi.cs.pythia.regression;

import gr.uoi.cs.pythia.model.DatasetProfile;

public class RegressionProfilerFactory {
	
	public RegressionProfilerInterface createRegressionProfiler(RegressionProfilerParameters regressionParameters, DatasetProfile datasetProfile) {
		switch (regressionParameters.getType()) {
	      case LINEAR:
				return new LinearRegressionProfiler(regressionParameters.getDependentVariable(),
						regressionParameters.getIndependentVariables().get(0), datasetProfile);
	      case MULTIPLE_LINEAR:
	    	  	return new MultipleLinearRegressionProfiler(regressionParameters.getDependentVariable(),
	    	  			regressionParameters.getIndependentVariables(), datasetProfile);
	      case POLYNOMIAL:
	    	  	return new PolynomialRegressionProfiler(regressionParameters.getDependentVariable(),
	    	  			regressionParameters.getIndependentVariables().get(0), regressionParameters.getPrecision().intValue(), datasetProfile);
	      case AUTOMATED: 
	    	  	return new AutomatedRegressionProfiler(regressionParameters.getDependentVariable(),
	    	  			regressionParameters.getPrecision(), datasetProfile);
		}
		throw new IllegalArgumentException(
		        String.format("Regression %s is not a supported regression type.", regressionParameters.getType()));
	}

}
