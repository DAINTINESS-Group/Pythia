package gr.uoi.cs.pythia.regression;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;

import gr.uoi.cs.pythia.model.DatasetProfile;
import gr.uoi.cs.pythia.model.regression.RegressionProfile;
import gr.uoi.cs.pythia.model.regression.RegressionType;

public class AutomatedRegressionProfiler extends GeneralRegressionProfiler  {
	
	private final String dependentVariable;
	private final List<String> independentVariables;
	private final double dependenceDegree;
	
	public AutomatedRegressionProfiler(String dependentVariable, double dependenceDegree, DatasetProfile datasetProfile) {
		super(datasetProfile);
		this.dependentVariable = dependentVariable;
		this.dependenceDegree = dependenceDegree;
		this.independentVariables = new ArrayList<>();
	}
	
	@Override
	public RegressionType getRegressionType() {
		return RegressionType.AUTOMATED;
	}
	
	@Override
	public RegressionProfile computeProfile(Dataset<Row> dataset) {
		//setup all independent candidates and their correlations
		List<String> independentCandidatesNames = new ArrayList<>();
		List<Double> independentCandidatesCorValues = new ArrayList<>();
		for(Map.Entry<String, Double> entry : datasetProfile.getColumn(dependentVariable)
				.getCorrelationsProfile().getAllCorrelations().entrySet()) {
			independentCandidatesNames.add(entry.getKey());
			independentCandidatesCorValues.add(entry.getValue());
		}
		
		//calculate pValue for each candidate
		List<Double> dependentVariableValues = getColumnValues(dataset, dependentVariable);
		List<Double> independentCandidatesPvalues = calculatePValues(independentCandidatesCorValues, dependentVariableValues.size());
		
		for(int i=0; i<independentCandidatesNames.size(); i++) {
			if(independentCandidatesPvalues.get(i) < dependenceDegree) {
				independentVariables.add(independentCandidatesNames.get(i));
			}
		}
		RegressionProfile result = new MultipleLinearRegressionProfiler(dependentVariable, independentVariables, datasetProfile)
			.computeProfile(dataset);
		
		result.setType(RegressionType.AUTOMATED);
		return result;
	}
	
}
