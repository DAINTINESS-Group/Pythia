package gr.uoi.cs.pythia.engine;

import gr.uoi.cs.pythia.cardinalities.CardinalityProfilerFactory;
import gr.uoi.cs.pythia.cardinalities.CardinalityProfilerInterface;
import gr.uoi.cs.pythia.clustering.ClusteringProfilerParameters;
import gr.uoi.cs.pythia.clustering.ClusteringProfilerFactory;
import gr.uoi.cs.pythia.clustering.ClusteringProfilerInterface;
import gr.uoi.cs.pythia.config.SparkConfig;
import gr.uoi.cs.pythia.correlations.CorrelationProfilerFactory;
import gr.uoi.cs.pythia.correlations.CorrelationsMethod;
import gr.uoi.cs.pythia.correlations.CorrelationProfilerInterface;
import gr.uoi.cs.pythia.datatypeIdentifier.ScoreCalculatorManager;
import gr.uoi.cs.pythia.decisiontree.DecisionTreeProfiler;
import gr.uoi.cs.pythia.descriptivestatistics.DescriptiveStatisticsProfilerFactory;
import gr.uoi.cs.pythia.descriptivestatistics.DescriptiveStatisticsProfilerInterface;
import gr.uoi.cs.pythia.generalinfo.GeneralInfoProfilerInterface;
import gr.uoi.cs.pythia.generalinfo.GeneralInfoProfilerFactory;
import gr.uoi.cs.pythia.highlights.HighlightsManagerFactory;
import gr.uoi.cs.pythia.highlights.HighlightsManagerInterface;
import gr.uoi.cs.pythia.histogram.HistogramProfiler;
import gr.uoi.cs.pythia.histogram.generator.HistogramProfilerParameters;
import gr.uoi.cs.pythia.labeling.RuleSet;
import gr.uoi.cs.pythia.model.Column;
import gr.uoi.cs.pythia.model.DatasetProfile;
import gr.uoi.cs.pythia.model.LabeledColumn;
import gr.uoi.cs.pythia.model.regression.RegressionProfile;
import gr.uoi.cs.pythia.model.clustering.ClusteringType;
import gr.uoi.cs.pythia.model.clustering.Cluster;
import gr.uoi.cs.pythia.model.clustering.ClusteringProfile;
import gr.uoi.cs.pythia.model.highlights.HolisticHighlight;
import gr.uoi.cs.pythia.model.operation.OperationResult;
import gr.uoi.cs.pythia.model.operation.OperationType;
import gr.uoi.cs.pythia.model.operation.results.*;
import gr.uoi.cs.pythia.model.outlier.OutlierType;
import gr.uoi.cs.pythia.outliers.OutlierProfilerInterface;
import gr.uoi.cs.pythia.outliers.OutlierProfilerFactory;
import gr.uoi.cs.pythia.patterns.IPatternManager;
import gr.uoi.cs.pythia.patterns.IPatternManagerFactory;
import gr.uoi.cs.pythia.patterns.dominance.DominanceColumnSelectionMode;
import gr.uoi.cs.pythia.patterns.dominance.DominanceProfilerParameters;
import gr.uoi.cs.pythia.reader.IDatasetReaderFactory;
import gr.uoi.cs.pythia.regression.RegressionProfilerInterface;
import gr.uoi.cs.pythia.regression.RegressionProfilerParameters;
import gr.uoi.cs.pythia.regression.RegressionProfilerFactory;
import gr.uoi.cs.pythia.regression.RegressionRequest;
import gr.uoi.cs.pythia.report.IReportGenerator;
import gr.uoi.cs.pythia.report.ReportGeneratorFactory;
import gr.uoi.cs.pythia.util.HighlightParameters;
import gr.uoi.cs.pythia.writer.DatasetWriterFactory;
import gr.uoi.cs.pythia.writer.IDatasetWriter;
import org.apache.log4j.Logger;
import org.apache.spark.sql.AnalysisException;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.types.DataType;
import org.apache.spark.sql.types.StructField;
import org.apache.spark.sql.types.StructType;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static org.apache.spark.sql.functions.expr;

public class DatasetProfiler implements IDatasetProfiler {

	private final Logger logger = Logger.getLogger(DatasetProfiler.class);
	private final IDatasetReaderFactory dataFrameReaderFactory;
	private final GeneralInfoProfilerFactory generalInfoProfilerFactory;
	private final CardinalityProfilerFactory cardinalityProfilerFactory;
	private DatasetProfile datasetProfile;
	private Dataset<Row> dataset;
	private DominanceProfilerParameters dominanceParameters;
	private boolean hasComputedDescriptiveStats;
	private boolean hasComputedAllPairsCorrelations;
	private OutlierType outlierType;
	private double outlierThreshold;
	private RegressionRequest regressionRequest;
	private ClusteringProfilerParameters clusteringParameters;
	private HighlightsManagerInterface highlightsManager;
	
	//package-private for the moment
	List<HolisticHighlight> holisticHighlights;
	private final SparkSession sparkSession;

	private HistogramProfilerParameters histogramParameters;
	private CorrelationsMethod correlationsMethod;
	private ScoreCalculatorManager scoreCalculatorManager;


	public DatasetProfiler() {
		SparkConfig sparkConfig = new SparkConfig();
		sparkSession = SparkSession.builder().appName(sparkConfig.getAppName()).master(sparkConfig.getMaster()).config("spark.sql.warehouse.dir", sparkConfig.getSparkWarehouse()).getOrCreate();
		this.dataFrameReaderFactory = new IDatasetReaderFactory(sparkSession);
		this.generalInfoProfilerFactory = new GeneralInfoProfilerFactory();
		this.cardinalityProfilerFactory = new CardinalityProfilerFactory();
		this.hasComputedDescriptiveStats = false;
		this.hasComputedAllPairsCorrelations = false;
	}

	@Override
	public void registerDataset(String alias, String path, StructType schema) throws AnalysisException {

		Timestamp executionDateTime = new Timestamp(sparkSession.sparkContext().startTime());
		Instant start = Instant.now();
		File file = new File(path);
		String absolutePath = file.getAbsolutePath();
		dataset = dataFrameReaderFactory.createDataframeReader(absolutePath, schema).read();
		scoreCalculatorManager = null;

		List<Column> columns = new ArrayList<>();
		StructField[] fields = dataset.schema().fields();
		for (int i = 0; i < fields.length; ++i) {
			String columnName = fields[i].name();
			String dataType = fields[i].dataType().toString();
			Column column = new Column(i, columnName, dataType);
			CardinalityProfilerInterface cardinalityProfiler = cardinalityProfilerFactory.createCardinalityProfiler(dataset,columnName);
			column.setCardinalitiesProfile(cardinalityProfiler.computeProfile());
			columns.add(column);
		}
		GeneralInfoProfilerInterface calculator = generalInfoProfilerFactory.createGeneralInfoProfiler(dataset,absolutePath);
		long numberOfLines = calculator.getNumberOfLines();
		Double fileSize = calculator.getFileSize();
		datasetProfile = new DatasetProfile(alias, absolutePath, columns,executionDateTime,numberOfLines,fileSize);
		logger.info(String.format("Registered Dataset file with alias '%s' at %s", alias, absolutePath));

		Instant end = Instant.now();
		Duration duration = Duration.between(start, end);
		logger.info(String.format("Duration of registerDataset: %s / %sms", duration, duration.toMillis()));

		//TODO PRINT add-ons- Trial!!
		logger.info(String.format("DateTime of Profiling %s",datasetProfile.getTimestamp())); //Preview: 24/04/18 19:31:50 INFO DatasetProfiler: DateTime of Profiling 2024-04-18 19:31:45.52
		logger.info(String.format("numOfLines: %d",datasetProfile.getNumberOfLines() ));
		logger.info(String.format("fileSize in MB: %s", datasetProfile.getFileSize()));

	}

	@Override
	public void registerDataset(String alias, String path ) throws AnalysisException {
		Timestamp executionDateTime = new Timestamp(sparkSession.sparkContext().startTime());
		Instant start = Instant.now();
		File file = new File(path);
		String absolutePath = file.getAbsolutePath();
		dataset = dataFrameReaderFactory.createDataframeReader(absolutePath, null).read();
		scoreCalculatorManager = new ScoreCalculatorManager(dataset);
		scoreCalculatorManager.calculateScores();

		List<Column> columns = new ArrayList<>();

		StructField[] fields = dataset.schema().fields();
		for(int i = 0; i < fields.length; ++i){
			String columnName = fields[i].name();
			String dataType = fields[i].dataType().toString();
			Column column = new Column(i, columnName, dataType);
			CardinalityProfilerFactory cardinalityProfilerFactory = new CardinalityProfilerFactory();
			CardinalityProfilerInterface cardinalityProfiler = cardinalityProfilerFactory.createCardinalityProfiler(dataset, columnName);
			column.setCardinalitiesProfile(cardinalityProfiler.computeProfile());
			columns.add(column);
		}
		GeneralInfoProfilerFactory generalInfoProfilerFactory =  new GeneralInfoProfilerFactory();
		GeneralInfoProfilerInterface calculator = generalInfoProfilerFactory.createGeneralInfoProfiler(dataset, absolutePath);
		long numberOfLines = calculator.getNumberOfLines();
		Double fileSize = calculator.getFileSize();
		datasetProfile = new DatasetProfile(alias, absolutePath, columns, executionDateTime, numberOfLines, fileSize);
		logger.info(String.format("Registered Dataset file with alias '%s' at %s", alias, absolutePath));

		Instant end = Instant.now();
		Duration duration = Duration.between(start, end);
		logger.info(String.format("Duration of registerDataset: %s / %sms", duration, duration.toMillis()));

		//TODO PRINT add-ons- Trial!!
		logger.info(String.format("DateTime of Profiling %s", datasetProfile.getTimestamp())); //Preview: 24/04/18 19:31:50 INFO DatasetProfiler: DateTime of Profiling 2024-04-18 19:31:45.52
		logger.info(String.format("numOfLines: %d", datasetProfile.getNumberOfLines()));
		logger.info(String.format("fileSize in MB: %s", datasetProfile.getFileSize()));


	}

	@Override
	public void computeLabeledColumn(RuleSet ruleSet) {
		// Add new column to the dataset
		String columnName = ruleSet.getNewColumnName();
		String labelingRulesAsExpression = ruleSet.generateSparkSqlExpression();
		dataset = dataset.withColumn(columnName, expr(labelingRulesAsExpression));

		// Create new LabeledColumn
		int index = (int) dataset.schema().getFieldIndex(columnName).get();
		DataType dataType = dataset.schema().fields()[index].dataType();
		datasetProfile.getColumns()
				.add(new LabeledColumn(datasetProfile.getColumns().size(), columnName, dataType.toString(), ruleSet));
		logger.info(String.format("Added labeled column: %s", columnName));
	}

	@Override
	public void declareDominanceParameters(
			DominanceColumnSelectionMode dominanceColumnSelectionMode,
			String[] measurementColumns, String[] coordinateColumns) {
		this.dominanceParameters = new DominanceProfilerParameters(
				dominanceColumnSelectionMode,
				measurementColumns, coordinateColumns);
		logger.info(String.format("Declared dominance parameters with \"%s\" column selection mode", 
				dominanceColumnSelectionMode.toString()));
	}
	
	
	@Override
	public DatasetProfile getDatasetProfile() {
		//TODO why is this needed? Apparently, only at tests?
		//TODO if needed:
		//TODO add copy constructor at DataSetProfile and return a copy?
		return datasetProfile;
	}
	
	@Override
	public void declareOutlierParameters(OutlierType outlierType, double outlierThreshold) {
		if(outlierType == null) {
			this.outlierType = OutlierType.Z_SCORE;
		}
		else
			this.outlierType = outlierType;
		
		if(outlierThreshold < 0) {
			this.outlierThreshold = 3.0;
		}
		else
			this.outlierThreshold = outlierThreshold;	
	}
	
	@Override
	public void declareRegressionRequest(RegressionRequest regressionRequest) {
		this.regressionRequest = regressionRequest;
	}
	
	@Override
	public void declareClusteringParameters(ClusteringType clusteringType, int K, List<String> selectedFeatures) {
		this.clusteringParameters = new ClusteringProfilerParameters(clusteringType, K, selectedFeatures);
	}
	
	@Override
	public DatasetProfile computeProfileOfDataset(DatasetProfilerParameters parameters) 
			throws IOException {
		String path = parameters.getAuxiliaryDataOutputDirectory();
		createOutputFolder(path);

		//collects the results of executed profiling operations
		List<OperationResult<?>> operationResults = new ArrayList<>();

		if (parameters.shouldRunDescriptiveStats()) {
			//store the result of the desc.stats analysis
			OperationResult<DescriptiveStatisticsAnalysisResult> descriptiveStatsResult = computeDescriptiveStats();

			operationResults.add(descriptiveStatsResult);
		}
		if (parameters.shouldRunHistograms()) {
			//store the result of the histogram analysis
			OperationResult<HistogramAnalysisResult> histogramResult = computeAllHistograms();
			operationResults.add(histogramResult);
		}
		if (parameters.shouldRunAllPairsCorrelations()) {
			//store the result of the correlation analysis
			OperationResult<CorrelationAnalysisResult> correlationResult = computeAllPairsCorrelations();
			operationResults.add(correlationResult);
		}
		if (parameters.shouldRunDecisionTrees()) {
			//store the result of the decision tree analysis
			OperationResult<DecisionTreeAnalysisResult> decisionTreeResult = extractAllDecisionTrees();
			operationResults.add(decisionTreeResult);
		}
		if (parameters.shouldRunDominancePatterns()) {
			//store the result of the dominance analysis
			OperationResult<DominanceAnalysisResult> dominanceResult = identifyDominancePatterns();

			operationResults.add(dominanceResult);
		}
		if (parameters.shouldRunOutlierDetection()) {
			//store the result of the outlier analysis
			OperationResult<OutlierAnalysisResult> outlierResult = identifyOutliers();
			operationResults.add(outlierResult);

		}
		if (parameters.shouldRunRegression()){
			//store the result of the regression analysis
			OperationResult<RegressionAnalysisResult> regressionResult = performRegression();
			operationResults.add(regressionResult);
		}
		if (parameters.shouldRunClustering()) {
			//store result of the clustering analysis
			OperationResult<ClusteringAnalysisResult> clusteringResult = performClustering();
			operationResults.add(clusteringResult);
		}
		
		this.extractHighlightsForStorytelling(parameters.getHighLightsParameters(), parameters.shouldRunDescriptiveStats(),
				parameters.shouldRunHistograms(),
				parameters.shouldRunAllPairsCorrelations(),
				parameters.shouldRunDecisionTrees(),
				parameters.shouldRunDominancePatterns(),
				parameters.shouldRunOutlierDetection());
		
		return datasetProfile;
	}

	private void createOutputFolder(String path) throws IOException {
		if (isInvalidPath(path)) {
			path = new File(datasetProfile.getPath()).getParent();
		} else {
			// TODO: Maybe try and catch, and if exception -> set to default
			Files.createDirectories(Paths.get(path));
		}

		String currentDateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy_HH-mm-ss"));
		String outputDirectory = path + File.separator + datasetProfile.getAlias() + "_results_" + currentDateTime;
		Files.createDirectories(Paths.get(outputDirectory));
		datasetProfile.setAuxiliaryDataOutputDirectory(outputDirectory);
	}

	private OperationResult<DescriptiveStatisticsAnalysisResult> computeDescriptiveStats() {
		Instant start = Instant.now();
		
		DescriptiveStatisticsProfilerFactory factory = new DescriptiveStatisticsProfilerFactory();
		DescriptiveStatisticsProfilerInterface calculator = factory.getDefaultProfiler();
		calculator.computeProfile(dataset, datasetProfile);
		logger.info(
				String.format("Computed Descriptive Statistics Profile for dataset: '%s'", datasetProfile.getAlias()));
		hasComputedDescriptiveStats = true;
		
		Instant end = Instant.now();
		Duration duration = Duration.between(start, end);
		logger.info(String.format("Duration of computeDescriptiveStats: %s / %sms", duration, duration.toMillis()));


		//collect the descriptive statistics into an analytical result
		DescriptiveStatisticsAnalysisResult analysisResult = DescriptiveStatisticsAnalysisResult.fromProfile(datasetProfile.getColumns());

		//wrap the analytical result with the operation metadata
		return new OperationResult<>(
				OperationType.DESCRIPTIVE_STATISTICS,
				true,
				null,
				analysisResult
		);
	}

	private OperationResult<HistogramAnalysisResult> computeAllHistograms() throws IOException {
		Instant start = Instant.now();
		
		HistogramProfiler histogramProfiler = new HistogramProfiler(datasetProfile, dataset,histogramParameters);
		histogramProfiler.computeProfile();
		logger.info(String.format("Computed Histogram(s) for dataset: '%s'", datasetProfile.getAlias()));
		
		Instant end = Instant.now();
		Duration duration = Duration.between(start, end);
		logger.info(String.format("Duration of computeAllHistograms: %s / %sms", duration, duration.toMillis()));


		//collect the histograms into an analytical result
		HistogramAnalysisResult analysisResult = HistogramAnalysisResult.fromProfile(datasetProfile.getColumns());

		//wrap the analytical result with the operation metadata
		return new OperationResult<>(
				OperationType.HISTOGRAM,
				true,
				null,
				analysisResult

		);
	}


	private OperationResult<CorrelationAnalysisResult> computeAllPairsCorrelations() {
		Instant start = Instant.now();

		CorrelationProfilerFactory factory = new CorrelationProfilerFactory();
		CorrelationProfilerInterface calculator = factory.createCorrelationProfiler(correlationsMethod);
		calculator.computeProfile(dataset, datasetProfile);
		logger.info(String.format("Computed Correlations Profile for dataset: '%s'", datasetProfile.getAlias()));
		hasComputedAllPairsCorrelations = true;

		Instant end = Instant.now();
		Duration duration = Duration.between(start, end);
		logger.info(String.format("Duration of computeAllPairsCorrelations: %s / %sms", duration, duration.toMillis()));

		//collect the computed correlations into an analytical result
		CorrelationAnalysisResult analysisResult = CorrelationAnalysisResult.fromProfile(datasetProfile.getColumns(), correlationsMethod);

		//wrap the analytical result with the operation metadata
		return new OperationResult<>(OperationType.CORRELATIONS, true,null,analysisResult);
	}


	private OperationResult<DecisionTreeAnalysisResult> extractAllDecisionTrees() throws IOException {
		Instant start = Instant.now();
		
		DecisionTreeProfiler decisionTreeProfiler = new DecisionTreeProfiler(dataset, datasetProfile);
		List<String> labeledColumnNames = decisionTreeProfiler.computeProfile();
		for (String labeledColumnName : labeledColumnNames) {
			logger.info(String.format("Computed Decision Tree(s) for labeled column: %s", labeledColumnName));
		}
		
		Instant end = Instant.now();
		Duration duration = Duration.between(start, end);
		logger.info(String.format("Duration of extractAllDecisionTrees: %s / %sms", duration, duration.toMillis()));

		//collect decision trees in analytical result
		DecisionTreeAnalysisResult analysisResult = DecisionTreeAnalysisResult.fromProfile(datasetProfile.getColumns());

		return new OperationResult<>(
				OperationType.DECISION_TREE,
				true,
				null,
				analysisResult
		);
	}

	private OperationResult<DominanceAnalysisResult> identifyDominancePatterns() throws IOException {
		Instant start = Instant.now();
		
		if (!hasDeclaredDominanceParameters()) {
			logger.info(String.format(
					"Dominance parameters not declared. " +
					"Skipped dominance identification for dataset %s", datasetProfile.getAlias()));
			return new OperationResult<>(
					OperationType.DOMINANCE,
					false,
					"DOMINANCE_PARAMETERS_NOT_DECLARED",
					null
			);
		}
		if (!hasComputedDescriptiveStats) computeDescriptiveStats();
		if (!hasComputedAllPairsCorrelations) computeAllPairsCorrelations();
		IPatternManagerFactory factory = new IPatternManagerFactory();
		IPatternManager patternManager = factory.createPatternManager(
				dataset, datasetProfile, dominanceParameters/*, outlierType, outlierThreshold*/);
		patternManager.identifyDominance();
		logger.info(String.format("Identified dominance for dataset %s", datasetProfile.getAlias()));
		
		Duration duration = Duration.between(start, Instant.now());
		logger.info(String.format("Duration of identifyDominancePatterns: %s / %sms", duration, duration.toMillis()));

		//collect dominance findings from the patterns profile
		DominanceAnalysisResult analysisResult = DominanceAnalysisResult.fromProfile(datasetProfile.getPatternsProfile());

		//wrap the analytical result with the operation metadata
		return new OperationResult<>(
				OperationType.DOMINANCE,
				true,
				null,
				analysisResult
		);
	}

	private OperationResult<OutlierAnalysisResult> identifyOutliers(){
		Instant start = Instant.now();
		if (!hasComputedDescriptiveStats) computeDescriptiveStats();
		OutlierProfilerFactory factory = new OutlierProfilerFactory();

		//Todo check this call.
		// in case who have forgot call  declareOutlierParameters in clients , we take nulls. e.g not initialize threshold ,outlierType
		//declareOutlierParameters(outlierType,outlierThreshold);

		OutlierProfilerInterface outlierProfiler = factory.createOutlierProfiler(this.outlierType,this.outlierThreshold);
		outlierProfiler.computeProfile(this.dataset, this.datasetProfile);
		logger.info(String.format("Identified outliers for dataset %s", datasetProfile.getAlias()));
		Instant end = Instant.now();
		Duration duration = Duration.between(start, end);
		logger.info(String.format("Duration of identifyOutliers: %s / %sms", duration, duration.toMillis()));

		//collect the detected outliers into an analytical result
		OutlierAnalysisResult analysisResult = OutlierAnalysisResult.fromProfile(
				datasetProfile.getColumns(),
				outlierType,
				outlierThreshold
		);

		//wrap the analytical result with the operation metadata
		return new OperationResult<>(
				OperationType.OUTLIER_DETECTION,
				true,
				null,
				analysisResult
		);
	}

	
	private OperationResult<RegressionAnalysisResult> performRegression() {
		Instant start = Instant.now();
		if (!hasComputedAllPairsCorrelations) computeAllPairsCorrelations();

        //create a list to collect all regression findings
        List<RegressionFinding> findings = new ArrayList<>();

		for(RegressionProfilerParameters regressionParameters : regressionRequest.getRegressionParameters()) {
			RegressionProfilerFactory factory = new RegressionProfilerFactory();
			RegressionProfilerInterface regressionProfiler = factory.createRegressionProfiler(regressionParameters, datasetProfile);

			//execute regression and retrieve its analytical result
            RegressionProfile regressionProfile = regressionProfiler.computeProfile(dataset);

			//store the returned regression model as a finding
			findings.add(new RegressionFinding(regressionProfile));
		}

		Instant end = Instant.now();
		Duration duration = Duration.between(start, end);
		logger.info(String.format("Performed regression for dataset %s", datasetProfile.getAlias()));
		logger.info(String.format("Duration of performRegression: %s / %sms", duration, duration.toMillis()));

		//create the complete analytical result
		RegressionAnalysisResult analysisResult = new RegressionAnalysisResult(findings);

		//wrap the analytical result with the operation metadata
		return new OperationResult<>(
				OperationType.REGRESSION,
				true,
				null,
				analysisResult
		);
	}
	
	private OperationResult<ClusteringAnalysisResult> performClustering()  {
		Instant start = Instant.now();

        ClusteringProfilerFactory clusteringFactory = new ClusteringProfilerFactory();
        ClusteringProfilerInterface clusteringProfiler =
                clusteringFactory.createClusteringProfiler(clusteringParameters, datasetProfile);

		//execute clustering and retrieve its analytical result
        ClusteringProfile clusteringProfile = clusteringProfiler.computeProfile(dataset);

		//create list to collect clustering findings
		List<ClusteringFinding> findings = new ArrayList<>();

		//store each cluster as an individual finding
		for(Cluster cluster: clusteringProfile.getClusters()){
			findings.add(new ClusteringFinding(cluster));
		}
		
		Instant end = Instant.now();
		Duration duration = Duration.between(start, end);
		logger.info(String.format("Performed clustering for dataset %s", datasetProfile.getAlias()));
		logger.info(String.format("Duration of performClustering: %s / %sms", duration, duration.toMillis()));

		//create complete analytical result
		ClusteringAnalysisResult analysisResult = new ClusteringAnalysisResult(clusteringProfile, findings);

		//wrap analytical result with operation metadata
		return new OperationResult<>(
				OperationType.CLUSTERING,
				true,
				null,
				analysisResult
		);
	}

	@Override
	public void generateReport(String reportGeneratorType, String outputDirectoryPath) 
			throws IOException {
		Instant start = Instant.now();
		
		if (isInvalidPath(outputDirectoryPath)) {
			outputDirectoryPath = datasetProfile.getAuxiliaryDataOutputDirectory();
		}
		ReportGeneratorFactory factory = new ReportGeneratorFactory();
		IReportGenerator generator = factory.createReportGenerator(reportGeneratorType);
		generator.produceReport(datasetProfile, outputDirectoryPath);
		logger.info(String.format("Generated %s report for dataset '%s' under the directory: %s.", 
				reportGeneratorType, datasetProfile.getAlias(), outputDirectoryPath));
		
		Instant end = Instant.now();
		Duration duration = Duration.between(start, end);
		logger.info(String.format("Duration of generateReport (%s): %s / %sms", reportGeneratorType, duration, duration.toMillis()));
	}

	@Override
	public void writeDataset(String datasetWriterType, String path) throws IOException {
		DatasetWriterFactory factory = new DatasetWriterFactory();
		IDatasetWriter datasetWriter = factory.createDatasetWriter(datasetWriterType);
		datasetWriter.write(dataset, path);
		logger.info(String.format("Exported dataset to %s using the %s writer.", path, datasetWriterType));
	}
	
	
	private void extractHighlightsForStorytelling(HighlightParameters highlightParameters, boolean descriptiveStats, boolean histograms, 
									boolean allPairsCorrelations, boolean decisionTrees, boolean highlightPatterns, boolean outlierDetection) {
		highlightsManager = new HighlightsManagerFactory().generateHighlightsManager(HighlightsManagerFactory.HighlightManagerVersion.V01, datasetProfile);
		this.holisticHighlights = highlightsManager.extractHighlightsForStorytelling(highlightParameters, descriptiveStats, histograms, allPairsCorrelations, decisionTrees,
														highlightPatterns, outlierDetection);
	}

	private boolean isInvalidPath(String path) {
		return path == null || path.isEmpty();
	}
	
	private boolean hasDeclaredDominanceParameters() {
		return dominanceParameters != null;
	}

	@Override
	public Dataset<Row> getDataset(){
		return dataset;
	}

	@Override
	public void setDataset(Dataset<Row> dataset){
		// A cast can merge distinct values or turn invalid values into nulls.
		if (datasetProfile != null && dataset != null) {
			for (StructField field : dataset.schema().fields()) {
				Column column = datasetProfile.getColumn(field.name());
				String type = field.dataType().toString();
				if (column != null && !type.equals(column.getDatatype())) {
					CardinalityProfilerInterface profiler =
							cardinalityProfilerFactory.createCardinalityProfiler(dataset, field.name());
					column.setCardinalitiesProfile(profiler.computeProfile());
					column.setDatatype(type);
				}
			}
		}
		this.dataset = dataset;
	}

	@Override
	public void declareHistogramParameters(HistogramProfilerParameters histogramParameters){
		this.histogramParameters = histogramParameters;
	}

	@Override
	public void declareCorrelationsParameters(CorrelationsMethod method){
		this.correlationsMethod = method;
	}

	@Override
	public ScoreCalculatorManager getScoreCalculatorManager(){
		return scoreCalculatorManager;
	}

}
