package gr.uoi.cs.pythia.model.operation.results;
import gr.uoi.cs.pythia.model.outlier.OutlierResult;

//represents an outlier finding associated with a column
public class OutlierFinding {

    private final String columnName;        //name of the analyzed column
    private final OutlierResult outlier;    //existing outlier result

    public OutlierFinding(String columnName, OutlierResult outlier) {
        this.columnName = columnName;
        this.outlier = outlier;
    }

    public String getColumnName() {
        return columnName;
    }

    public OutlierResult getOutlier() {
        return outlier;
    }
}
