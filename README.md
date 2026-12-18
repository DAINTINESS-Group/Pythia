<p align="center"> 
    <img height=170 src="https://github.com/DAINTINESS-Group/Pythia/blob/master/logo.png"/> 
</p>

## <div align="center">Pythia</div>

#### <div align="center">Java library that produces an automated statistical profile of an input dataset.</div>

A standard dataset is just a text file, with lines, where each line is a record, the fields of which are separated by a
separator (eg. tabs, comma, pipe, etc). After registering a dataset and declaring the desired data analysis methods that should get executed, the system produces a 100% automatic statistical profile of the dataset and generates reports of the findings.

### <div align="center">Setup</div>

---

#### Intellij IDEA Installation Requirements

- Install [**Intellij IDEA**](https://www.jetbrains.com/idea/download/#section=windows) (Community edition is free)
- Import the project as a Maven project, and it runs out of the box.

#### Eclipse Installation Requirements

- Install [**Eclipse**](https://www.eclipse.org/downloads/)
- Import the project as a Maven project.

#### Maven

The project uses a Maven wrapper so there is no need to install it to your system as long as you have the JAVA_HOME
environmental variable pointing to your [**Java 8**](https://www.oracle.com/java/technologies/downloads/archive/) installation
folder.

### <div align="center">🛠️ Build with Maven</div>

---

Navigate to the root folder of the repo and run,

~~~~
./mvnw clean install
~~~~

and wait for the procedure to finish

After that, there should be a folder called `target` that includes two jar files:

~~~~
Pythia-x.y.z-all-deps.jar and Pythia-x.y.z.jar
~~~~

The difference is that the all deps jar file is an uber jar so you can import Pythia to a project and run it out of the
box. (All dependecies are embedded into the all deps jar)

* Otherwise you will need to provide the Pythia dependencies to your pom.xml file.

To run the People client from the repository root, replace `x.y.z` with the version in `pom.xml`.

~~~~
java -cp target/Pythia-x.y.z-all-deps.jar gr.uoi.cs.pythia.client.PeopleComplete
~~~~

### <div align="center">🧪 Run tests</div>

---

Navigate to the root folder of the repo and run,

~~~~
./mvnw test
~~~~

### <div align="center">Code Formatter</div>

---

This project complies with Google's Java coding style and is formatted using the official [**Google java
formatter**](https://github.com/google/google-java-format). You can follow the installation guide in the official GitHub
repo to install it to your Editor.

_Note:  Consider installing it and run it so that the project follows a coding style_

In case you want to format all java files from the command line, run in the root folder of the project:

~~~~shell
java -jar google-java-format-x.y.z-all-deps.jar -i $(find . -type f -name "*.java")
~~~~

_Note: The formatter needs a [**Java 11**](https://www.oracle.com/java/technologies/downloads/#java11) installation to
run in the command line_

### <div align="center">Usage</div>

#### Run an example

Use a Java 8 JDK and run from the project root so the relative dataset paths resolve. In Eclipse or IntelliJ, open a class in [the client package](src/main/java/gr/uoi/cs/pythia/client) and run its `main` method. Start with **PeopleComplete** and open the printed path to `complete_report.md` in a Markdown preview.

| Client | Input | What to look for |
| --- | --- | --- |
| [PeopleComplete](src/main/java/gr/uoi/cs/pythia/client/PeopleComplete.java) | `people_complete.json` | Predict a money band, regress money on age, and compare regions. The 60 synthetic records leave room for a train/test split. The original three-row `people.json` remains a test fixture. |
| [DataScienceComplete](src/main/java/gr/uoi/cs/pythia/client/DataScienceComplete.java) | `data_science_salaries.csv` | Compare salary in USD across experience levels and company sizes. Fit regressions using remote work percentage and year. |
| [Cars10KComplete](src/main/java/gr/uoi/cs/pythia/client/Cars10KComplete.java) | `cars_10k.csv` | Predict price bands and compare a mileage-only regression with one that includes engine size. |
| [BottlesComplete](src/main/java/gr/uoi/cs/pythia/client/BottlesComplete.java) | `bottles2_clustering.csv` | Cluster scalar values and predict presence. The client writes a numeric copy under `results/inputs/` with false encoded as 0 and true as 1. |
| [AdultPartial](src/main/java/gr/uoi/cs/pythia/client/AdultPartial.java) | `Adult100K.csv` | Descriptive statistics, histograms, correlations and dominance. |
| [TweetsPartial](src/main/java/gr/uoi/cs/pythia/client/TweetsPartial.java) | `tweets.csv` | Descriptive statistics on a larger input. |

Each complete client runs descriptive statistics, histograms, Pearson correlations, decision trees, dominance checks, Z-score outlier detection, regression and K-means clustering. Each defines its own schema and classification target. [ClientReports](src/main/java/gr/uoi/cs/pythia/client/ClientReports.java) contains the shared analysis and reporting steps. A decision tree needs a labeled column, so the clients call `computeLabeledColumn` before profiling. Pythia excludes the source of the label from the tree's predictors.

#### Read the results

Each run creates a timestamped folder under `results/`. Keep its subdirectories with the report when copying it.

- **`complete_report.md`** combines the five Markdown reports for a complete client and adds the label definition, decision paths and accuracy. The tree PNG is in `decision_trees/`.
- **`statistical_report.md` and `.txt`** contain cardinalities, descriptive statistics and the enabled analyses, including histograms, outliers, correlations and decision trees. A valid outlier search can return no matches.
- **`regression_report`, `clustering_report`, `high_dominance_report` and `low_dominance_report`** contain the corresponding findings in Markdown and plain text. Cluster assignments are in `clustering_results.csv`.
- **`statistical_report.json`** contains the machine-readable profile. The clustering result refers to the CSV. The profile includes all selected highlights and omits Spark execution details and display formatters.

The partial clients request all three output formats for their selected tasks. They do not assemble a combined Markdown report.

#### Use the profiling API directly

This standalone example expands the People workflow so you can change the analysis settings without editing the shared helper. Save it as `PeopleExample.java` in a Java project with Pythia on its classpath. Run it from the Pythia project root.

```java
import gr.uoi.cs.pythia.correlations.CorrelationsMethod;
import gr.uoi.cs.pythia.engine.DatasetProfilerParameters;
import gr.uoi.cs.pythia.engine.IDatasetProfiler;
import gr.uoi.cs.pythia.engine.IDatasetProfilerFactory;
import gr.uoi.cs.pythia.histogram.generator.HistogramGeneratorType;
import gr.uoi.cs.pythia.histogram.generator.HistogramProfilerParameters;
import gr.uoi.cs.pythia.labeling.LabelingSystemConstants;
import gr.uoi.cs.pythia.labeling.Rule;
import gr.uoi.cs.pythia.labeling.RuleSet;
import gr.uoi.cs.pythia.model.DatasetProfile;
import gr.uoi.cs.pythia.model.clustering.ClusteringType;
import gr.uoi.cs.pythia.model.outlier.OutlierType;
import gr.uoi.cs.pythia.model.regression.RegressionType;
import gr.uoi.cs.pythia.patterns.dominance.DominanceColumnSelectionMode;
import gr.uoi.cs.pythia.regression.RegressionProfilerParameters;
import gr.uoi.cs.pythia.regression.RegressionRequest;
import gr.uoi.cs.pythia.report.ReportGeneratorConstants;
import gr.uoi.cs.pythia.util.HighlightParameters;
import org.apache.spark.sql.types.DataTypes;
import org.apache.spark.sql.types.StructType;
import java.util.Arrays;

public class PeopleExample {
    public static void main(String[] args) throws Exception {
        IDatasetProfiler profiler = new IDatasetProfilerFactory().createDatasetProfiler();
        StructType schema = new StructType()
                .add("name", DataTypes.StringType)
                .add("age", DataTypes.IntegerType)
                .add("money", DataTypes.IntegerType)
                .add("region", DataTypes.StringType);
        profiler.registerDataset("people", "src/test/resources/datasets/people_complete.json", schema);

        // Rules are evaluated in order. The first matching rule supplies the class.
        profiler.computeLabeledColumn(new RuleSet("money_band", Arrays.asList(
                new Rule("money", LabelingSystemConstants.LEQ, 500, "low"),
                new Rule("money", LabelingSystemConstants.LEQ, 1200, "mid"),
                new Rule("money", LabelingSystemConstants.GT, 1200, "high"))));

        profiler.declareHistogramParameters(
                new HistogramProfilerParameters(HistogramGeneratorType.KEEP_NANS, 10));
        profiler.declareCorrelationsParameters(CorrelationsMethod.PEARSON);
        profiler.declareOutlierParameters(OutlierType.Z_SCORE, 2.0);
        profiler.declareDominanceParameters(DominanceColumnSelectionMode.USER_SPECIFIED_ONLY,
                new String[]{"money"}, new String[]{"region"});

        RegressionRequest regressions = new RegressionRequest();
        regressions.addRegression(new RegressionProfilerParameters(
                Arrays.asList("age"), "money", RegressionType.LINEAR, null));
        profiler.declareRegressionRequest(regressions);
        profiler.declareClusteringParameters(ClusteringType.KMEANS, 3, Arrays.asList("age", "money"));

        DatasetProfile profile = profiler.computeProfileOfDataset(new DatasetProfilerParameters(
                "results",
                true, // descriptive statistics
                true, // histograms
                true, // pairwise correlations
                true, // decision trees
                true, // dominance
                true, // outliers
                true, // regression
                true, // clustering
                new HighlightParameters(HighlightParameters.HighlightExtractionMode.ALL, Double.NaN)));

        String directory = profile.getAuxiliaryDataOutputDirectory();
        for (String format : Arrays.asList(ReportGeneratorConstants.MD_REPORT,
                ReportGeneratorConstants.TXT_REPORT, ReportGeneratorConstants.JSON_REPORT)) {
            profiler.generateReport(format, directory);
        }
        System.out.println("Reports saved in " + directory);
    }
}
```

The example writes the individual reports. Run `PeopleComplete` for the additional combined report. Tree accuracy and cluster assignments can vary across runs.

### <div align="center"> Contributors </div>
- Alexiou Alexandros
- Charisis Alexandros ([Youtube](https://youtu.be/QhAO9OIl6Cg))
- Christodoulos Antoniou
- Dimos Gkitsakis
- George Karathanos
- Lampros Vlachopoulos
- Panos Vassiliadis