package gr.uoi.cs.pythia.regression;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;

import gr.uoi.cs.pythia.model.regression.RegressionProfile;
import gr.uoi.cs.pythia.model.regression.RegressionType;

public interface RegressionProfilerInterface {
	//add comments 
	
	RegressionType getRegressionType();
	
	RegressionProfile computeProfile(Dataset<Row> dataset); //discuss return type

}
