package gr.uoi.cs.pythia.regression;

import org.junit.ClassRule;
import org.junit.runner.RunWith;
import org.junit.runners.Suite;
import org.junit.runners.Suite.SuiteClasses;


@RunWith(Suite.class)
@SuiteClasses({ 
	LinearRegressionProfilerTests.class,
	MultipleLinearRegressionProfilerTests.class,
	AutomatedRegressionProfilerTests.class,
	PolynomialRegressionProfilerTests.class
})
public class AllRegressionTests {
	
	@ClassRule
    public static RegressionResource regressionResource = new RegressionResource();
	
}
