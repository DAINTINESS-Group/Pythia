package gr.uoi.cs.pythia.outliers;

import gr.uoi.cs.pythia.model.outlier.OutlierType;

public class OutlierProfilerFactory {

	  public OutlierProfilerInterface createOutlierProfiler(OutlierType type, double outlierThreshold) {
		    switch (type) {
		      case Z_SCORE:
		        return new ZScoreOutlierProfiler(outlierThreshold);
		      case NORMALIZED_SCORE:
		      	return new NormalizedScoreOutlierProfiler(outlierThreshold);

		    }
			//TODO return not null OutlierProfiler

		    throw new IllegalArgumentException(
		        String.format("Outlier %s is not a supported outlier type.", type));
		  }
}
