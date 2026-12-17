package gr.uoi.cs.pythia.model.operation.results;

import gr.uoi.cs.pythia.model.patterns.PatternsProfile;
import gr.uoi.cs.pythia.model.dominance.DominanceResult;
import org.apache.spark.sql.Row;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

//holds the complete result of dominance analysis
public class DominanceAnalysisResult {

    private final List<DominanceFinding> findings;

    public DominanceAnalysisResult(List<DominanceFinding> findings) {
        this.findings = findings;
    }

    public List<DominanceFinding> getFindings() {
        return findings;
    }

    //collects all high and low dominance findings
    public static DominanceAnalysisResult fromProfile(PatternsProfile patternsProfile){

        //create an empty list to store all findings
        List<DominanceFinding> findings = new ArrayList<>();

        //collect findings from high dominance results
        collectFindings(patternsProfile.getHighDominanceResults(),findings);

        //collect findings from low dominance results
        collectFindings(patternsProfile.getLowDominanceResults(),findings);

        return new DominanceAnalysisResult(findings);
    }

    //converts dominance result rows into structured findings
    //the row structure depends on the number of coordinates
    //field indexes follow the existing addIdentificationResult() from DominanceResult class
    @SuppressWarnings("unchecked")
    private static void collectFindings(List<DominanceResult> results, List<DominanceFinding> findings){

        //iterate over all dominance results
        for(DominanceResult result: results){

            //retrieve the identification results
            List<Row> rows = result.getIdentificationResults();

            //start from index 1 to skip the header row
            for(int i=1; i<rows.size(); i++) {
                Row row = rows.get(i);

                //handle one-coordinate dominance
                if (result.hasOneCoordinate()) {
                    findings.add(new DominanceFinding(
                            result,                     //original result and metadata
                            row.getString(0),        //X coordinate value
                            row.getDouble(2),        //dominance percentage
                            row.getBoolean(3),       //IS dominance??
                            row.getString(4),        //dominance type
                            row.getDouble(1),        // aggregate value
                            Collections.emptyList(),    //not applicable
                            Collections.emptyMap()      //not applicable
                    ));


                    //handle two-coordinate dominance
                } else if (result.hasTwoCoordinates()) {

                    findings.add(new DominanceFinding(
                            result,                     //original result and metadata
                            row.getString(0),        //x coordinate value
                            row.getDouble(3),        //dominance percentage
                            row.getBoolean(4),        //IS dominance??
                            row.getString(5),         //dominance type
                            row.getDouble(6),         // aggregate marginal sum
                            (List<String>) row.get(1),  // dominated X values
                            (Map<String, List<String>>) row.get(2)  //Y values per dominated X
                    ));
                }
            }
        }
    }
}
