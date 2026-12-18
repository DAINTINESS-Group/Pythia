package gr.uoi.cs.pythia.decisiontree;

import gr.uoi.cs.pythia.decisiontree.generator.DecisionTreeGeneratorFactory;
import gr.uoi.cs.pythia.decisiontree.input.DecisionTreeProfilerParameters;
import gr.uoi.cs.pythia.decisiontree.visualization.DecisionTreeVisualizerFactory;
import gr.uoi.cs.pythia.decisiontree.visualization.DecisionTreeVisualizerType;
import gr.uoi.cs.pythia.decisiontree.visualization.IDecisionTreeVisualizer;
import gr.uoi.cs.pythia.labeling.Rule;
import gr.uoi.cs.pythia.labeling.RuleSet;
import gr.uoi.cs.pythia.model.Column;
import gr.uoi.cs.pythia.model.DatasetProfile;
import gr.uoi.cs.pythia.model.LabeledColumn;
import gr.uoi.cs.pythia.model.decisiontree.DecisionTree;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DecisionTreeProfiler {

    private final Dataset<Row> dataset;
    private final DatasetProfile datasetProfile;
    private final IDecisionTreeVisualizer decisionTreeVisualizer;
    private final Path outputDirectory;

    public DecisionTreeProfiler(Dataset<Row> dataset, DatasetProfile datasetProfile) {
        this.dataset = new DecisionTreeOptimizer(dataset).getOptimizedDataset();
        this.datasetProfile = datasetProfile;
        this.decisionTreeVisualizer = new DecisionTreeVisualizerFactory()
                .getVisualizer(DecisionTreeVisualizerType.GRAPH_VIZ);
        this.outputDirectory = Paths.get(datasetProfile.getAuxiliaryDataOutputDirectory(), "decision_trees");
    }

    public List<String> computeProfile() throws IOException {
        List<LabeledColumn> labeledColumns = getLabeledColumns();
        if (labeledColumns.isEmpty()) {
            return new ArrayList<>();
        }
        createDirectory(outputDirectory);
        for (LabeledColumn column : labeledColumns) {
            extractAllDecisionTreesForColumn(column, new ArrayList<>());
        }
        return labeledColumns.stream()
                .map(Column::getName)
                .collect(Collectors.toList());
    }

    /**
     * @param allDecisionTreeParams All the user given DecisionTreeProfilerParameters
     *                              (even multiple for each column).
     */
    public List<String> computeProfile(List<DecisionTreeProfilerParameters> allDecisionTreeParams) throws IOException {
        List<LabeledColumn> labeledColumns = getLabeledColumns();
        if (labeledColumns.isEmpty()) {
            return new ArrayList<>();
        }
        createDirectory(outputDirectory);
        for (LabeledColumn column : labeledColumns) {
            List<DecisionTreeProfilerParameters> columnParams = getColumnSpecificParams(column, allDecisionTreeParams);
            extractAllDecisionTreesForColumn(column, columnParams);
        }
        return labeledColumns.stream()
                .map(Column::getName)
                .collect(Collectors.toList());
    }

    private List<LabeledColumn> getLabeledColumns() {
        List<LabeledColumn> labeledColumns = new ArrayList<>();
        for (Column column : datasetProfile.getColumns()) {
            if (column instanceof LabeledColumn) {
                labeledColumns.add((LabeledColumn) column);
            }
        }
        return labeledColumns;
    }

    private List<DecisionTreeProfilerParameters> getColumnSpecificParams(Column column,
                                                             List<DecisionTreeProfilerParameters> allDecisionTreeParams) {
        List<DecisionTreeProfilerParameters> labeledColumnDecisionTreeParams = new ArrayList<>();
        for (DecisionTreeProfilerParameters params : allDecisionTreeParams) {
            if (params.getLabeledColumnName().equals(column.getName())) {
                labeledColumnDecisionTreeParams.add(params);
            }
        }
        return labeledColumnDecisionTreeParams;
    }

    private void extractAllDecisionTreesForColumn(LabeledColumn column,
                                                  List<DecisionTreeProfilerParameters> allColumnParams) throws IOException {
        if (allColumnParams.isEmpty()) {
            allColumnParams.add(getDefaultDtParams(column.getRuleSet()));
        }
        for (DecisionTreeProfilerParameters decisionTreeParams : allColumnParams) {
            DecisionTree dt = extractDecisionTree(decisionTreeParams);
            column.addDecisionTree(dt);
        }
        List<DecisionTree> decisionTrees = column.getDecisionTrees();
        for (int i=0; i < decisionTrees.size(); i++) {
            String outputPath = decisionTreeVisualizer.exportDecisionTreeToPNG(decisionTrees.get(i),
                                    outputDirectory.toString(),
                                    String.format("%s_%d", column.getName(), i+1)
            );
            decisionTrees.get(i).setOutputPath(outputPath);
        }
    }

    private DecisionTreeProfilerParameters getDefaultDtParams(RuleSet ruleSet) {
        List<String> targetColumns = new ArrayList<>();
        for (Rule rule : ruleSet.getRules()) {
            targetColumns.add(rule.getTargetColumnName());
        }
        return new DecisionTreeProfilerParameters
                .Builder(ruleSet.getNewColumnName(), targetColumns)
                .build();
    }

    private DecisionTree extractDecisionTree(DecisionTreeProfilerParameters decisionTreeParams) {
        return new DecisionTreeGeneratorFactory(decisionTreeParams, dataset)
                .getDefaultGenerator()
                .computeDecisionTree();
    }

    private void createDirectory(Path path) throws IOException {
        Files.createDirectories(path);
    }
}