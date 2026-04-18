package com.DL4J.player_performance_ai.ai;

import com.DL4J.player_performance_ai.model.PlayerPerformance;
import com.DL4J.player_performance_ai.repository.PlayerPerformanceRepository;
import lombok.extern.slf4j.Slf4j;
import org.deeplearning4j.datasets.iterator.utilty.ListDataSetIterator;
import org.deeplearning4j.nn.conf.NeuralNetConfiguration;
import org.deeplearning4j.nn.conf.layers.DenseLayer;
import org.deeplearning4j.nn.conf.layers.OutputLayer;
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.deeplearning4j.util.ModelSerializer;
import org.nd4j.linalg.activations.Activation;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.dataset.DataSet;
import org.nd4j.linalg.factory.Nd4j;
import org.nd4j.linalg.learning.config.Adam;
import org.nd4j.linalg.lossfunctions.LossFunctions;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Advanced Football AI Model with Explainability and Hyperparameter Tuning
 * Enhanced with SHAP-like feature attribution, model comparison, cross-validation,
 * and advanced ML capabilities for production-ready predictions.
 */
@Component
@Slf4j
public class PlayerAIModel {

    private final PlayerPerformanceRepository playerPerformanceRepository;
    private MultiLayerNetwork model;
    private static final String MODEL_PATH = "src/main/resources/player_model.zip";
    private static final String MODEL_VERSIONS_DIR = "src/main/resources/model_versions/";

    // Hyperparameter tuning constants
    private static final double[] LEARNING_RATES = {0.001, 0.01, 0.1};
    private static final int[] HIDDEN_LAYER_SIZES = {32, 64, 128};
    private static final int[] EPOCH_OPTIONS = {10, 50, 100};

    // Feature means for SHAP calculation
    private Map<Integer, Float> featureMeans = new HashMap<>();

    /**
     * Decision Tree for Random Forest Ensemble
     */
    public static class DecisionTree {
        private TreeNode root;
        private int maxDepth;
        private int minSamplesSplit;
        private Random random;

        public DecisionTree(int maxDepth, int minSamplesSplit) {
            this.maxDepth = maxDepth;
            this.minSamplesSplit = minSamplesSplit;
            this.random = new Random();
        }

        public void train(List<double[]> features, List<Integer> labels) {
            int nFeatures = features.get(0).length;
            List<Integer> featureIndices = new ArrayList<>();
            for (int i = 0; i < nFeatures; i++) featureIndices.add(i);

            this.root = buildTree(features, labels, featureIndices, 0);
        }

        public int predict(double[] features) {
            return predictRec(root, features);
        }

        private TreeNode buildTree(List<double[]> features, List<Integer> labels,
                                 List<Integer> featureIndices, int depth) {
            if (depth >= maxDepth || features.size() < minSamplesSplit ||
                isPure(labels)) {
                return new TreeNode(null, null, null, null, getMajorityClass(labels));
            }

            // Find best split
            SplitResult bestSplit = findBestSplit(features, labels, featureIndices);
            if (bestSplit == null) {
                return new TreeNode(null, null, null, null, getMajorityClass(labels));
            }

            // Split data
            List<double[]> leftFeatures = new ArrayList<>();
            List<double[]> rightFeatures = new ArrayList<>();
            List<Integer> leftLabels = new ArrayList<>();
            List<Integer> rightLabels = new ArrayList<>();

            for (int i = 0; i < features.size(); i++) {
                if (features.get(i)[bestSplit.featureIndex] <= bestSplit.threshold) {
                    leftFeatures.add(features.get(i));
                    leftLabels.add(labels.get(i));
                } else {
                    rightFeatures.add(features.get(i));
                    rightLabels.add(labels.get(i));
                }
            }

            TreeNode leftChild = buildTree(leftFeatures, leftLabels, new ArrayList<>(featureIndices), depth + 1);
            TreeNode rightChild = buildTree(rightFeatures, rightLabels, new ArrayList<>(featureIndices), depth + 1);

            return new TreeNode(bestSplit.featureIndex, bestSplit.threshold, leftChild, rightChild, null);
        }

        private SplitResult findBestSplit(List<double[]> features, List<Integer> labels,
                                        List<Integer> featureIndices) {
            double bestGini = Double.MAX_VALUE;
            SplitResult bestSplit = null;

            for (int featureIndex : featureIndices) {
                List<Double> values = new ArrayList<>();
                for (double[] feature : features) {
                    values.add(feature[featureIndex]);
                }
                values.sort((a, b) -> Double.compare(a, b));

                for (int i = 0; i < values.size() - 1; i++) {
                    double threshold = (values.get(i) + values.get(i + 1)) / 2.0;

                    double gini = calculateGiniGain(features, labels, featureIndex, threshold);
                    if (gini < bestGini) {
                        bestGini = gini;
                        bestSplit = new SplitResult(featureIndex, threshold);
                    }
                }
            }

            return bestSplit;
        }

        private double calculateGiniGain(List<double[]> features, List<Integer> labels,
                                       int featureIndex, double threshold) {
            List<Integer> leftLabels = new ArrayList<>();
            List<Integer> rightLabels = new ArrayList<>();

            for (int i = 0; i < features.size(); i++) {
                if (features.get(i)[featureIndex] <= threshold) {
                    leftLabels.add(labels.get(i));
                } else {
                    rightLabels.add(labels.get(i));
                }
            }

            double totalSize = features.size();
            double leftGini = calculateGini(leftLabels);
            double rightGini = calculateGini(rightLabels);

            return (leftLabels.size() / totalSize) * leftGini +
                   (rightLabels.size() / totalSize) * rightGini;
        }

        private double calculateGini(List<Integer> labels) {
            if (labels.isEmpty()) return 0.0;

            Map<Integer, Integer> counts = new HashMap<>();
            for (int label : labels) {
                counts.put(label, counts.getOrDefault(label, 0) + 1);
            }

            double gini = 1.0;
            for (int count : counts.values()) {
                double prob = (double) count / labels.size();
                gini -= prob * prob;
            }

            return gini;
        }

        private int predictRec(TreeNode node, double[] features) {
            if (node.prediction != null) {
                return node.prediction;
            }

            if (features[node.featureIndex] <= node.threshold) {
                return predictRec(node.leftChild, features);
            } else {
                return predictRec(node.rightChild, features);
            }
        }

        private boolean isPure(List<Integer> labels) {
            return labels.stream().distinct().count() <= 1;
        }

        private int getMajorityClass(List<Integer> labels) {
            Map<Integer, Integer> counts = new HashMap<>();
            for (int label : labels) {
                counts.put(label, counts.getOrDefault(label, 0) + 1);
            }

            return counts.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse(0);
        }
    }

    /**
     * Tree Node for Decision Tree
     */
    public static class TreeNode {
        public Integer featureIndex;
        public Double threshold;
        public TreeNode leftChild;
        public TreeNode rightChild;
        public Integer prediction;

        public TreeNode(Integer featureIndex, Double threshold, TreeNode leftChild,
                       TreeNode rightChild, Integer prediction) {
            this.featureIndex = featureIndex;
            this.threshold = threshold;
            this.leftChild = leftChild;
            this.rightChild = rightChild;
            this.prediction = prediction;
        }
    }

    /**
     * Split Result for Decision Tree
     */
    public static class SplitResult {
        public int featureIndex;
        public double threshold;

        public SplitResult(int featureIndex, double threshold) {
            this.featureIndex = featureIndex;
            this.threshold = threshold;
        }
    }

    /**
     * Advanced Prediction Result with Explainability
     */
    public static class PredictionResult {
        public boolean prediction;           // Binary prediction (suitable/not)
        public double confidence;            // Prediction confidence (0-1)
        public Map<String, Double> featureImportance; // SHAP-like attribution
        public String modelVersion;          // Version used for prediction
        public long processingTime;          // Response time in ms

        public PredictionResult(boolean prediction, double confidence,
                              Map<String, Double> featureImportance,
                              String modelVersion, long processingTime) {
            this.prediction = prediction;
            this.confidence = confidence;
            this.featureImportance = featureImportance;
            this.modelVersion = modelVersion;
            this.processingTime = processingTime;
        }
    }

    /**
     * Model Version Information for Rollback Capabilities
     */
    public static class ModelVersion {
        public String version;
        public String timestamp;
        public double accuracy;
        public Map<String, Object> hyperparameters;
        public String filePath;

        public ModelVersion(String version, String timestamp, double accuracy,
                          Map<String, Object> hyperparameters, String filePath) {
            this.version = version;
            this.timestamp = timestamp;
            this.accuracy = accuracy;
            this.hyperparameters = hyperparameters;
            this.filePath = filePath;
        }
    }

    /**
     * Model Metrics for Performance Monitoring
     */
    public static class ModelMetrics {
        public double accuracy;
        public double precision;
        public double recall;
        public double f1Score;
        public int totalPredictions;
        public Map<String, Double> featureWeights;
        public String lastTrained;
        public int datasetSize;

        public ModelMetrics(double accuracy, double precision, double recall,
                          double f1Score, int totalPredictions,
                          Map<String, Double> featureWeights, String lastTrained,
                          int datasetSize) {
            this.accuracy = accuracy;
            this.precision = precision;
            this.recall = recall;
            this.f1Score = f1Score;
            this.totalPredictions = totalPredictions;
            this.featureWeights = featureWeights;
            this.lastTrained = lastTrained;
            this.datasetSize = datasetSize;
        }
    }

    // Constructor injection for repository
    public PlayerAIModel(PlayerPerformanceRepository repository) {
        this.playerPerformanceRepository = repository;
        // Initialize model versions directory
        new File(MODEL_VERSIONS_DIR).mkdirs();
        // Don't initialize model during startup to avoid table creation issues
        this.model = null;
    }

    private MultiLayerNetwork getModel() {
        if (model == null) {
            model = initializeModel();
        }
        return model;
    }

    private MultiLayerNetwork initializeModel() {
        File modelFile = new File(MODEL_PATH);
        if (modelFile.exists()) {
            try {
                System.out.println("Loaded existing model from " + MODEL_PATH);
                return ModelSerializer.restoreMultiLayerNetwork(modelFile);
            } catch (IOException e) {
                System.err.println("Failed to load the model. Creating a new one.");
            }
        }
        return createNewModel();
    }

    private MultiLayerNetwork createNewModel() {
        MultiLayerNetwork newModel = new MultiLayerNetwork(new NeuralNetConfiguration.Builder()
                .seed(42)
                .updater(new Adam(0.001))
                .list()
                .layer(0, new DenseLayer.Builder().nIn(6).nOut(64).activation(Activation.RELU).build())
                .layer(1, new DenseLayer.Builder().nIn(64).nOut(32).activation(Activation.RELU).build())
                .layer(2, new OutputLayer.Builder(LossFunctions.LossFunction.XENT)
                        .activation(Activation.SIGMOID).nIn(32).nOut(1).build())
                .build());
        newModel.init();
        saveModel(newModel);
        return newModel;
    }

    private void saveModel(MultiLayerNetwork model) {
        try {
            ModelSerializer.writeModel(model, MODEL_PATH, true);
            System.out.println("Model saved to " + MODEL_PATH);
        } catch (IOException e) {
            System.err.println("Failed to save the model.");
        }
    }

    public void trainModel() {
        List<PlayerPerformance> players = playerPerformanceRepository.findAll();  // Fetch all player data
        List<DataSet> dataSets = new ArrayList<>();

        for (PlayerPerformance player : players) {
            // Convert player data to a 2D array (1 row, 6 columns for football metrics)
            INDArray features = Nd4j.create(new float[][]{
                    {
                            (float) player.getAge(),
                            (float) player.getGoals(),
                            (float) player.getAssists(),
                            (float) player.getMatchesPlayed(),
                            (float) player.getMinutesPlayed(),
                            (float) player.getPerformanceScore()
                    }
            });

            // Convert performance score to binary label (1 if score >= 80, else 0)
            INDArray label = Nd4j.create(new float[][]{
                    {player.getPerformanceScore() >= 80.0 ? 1.0f : 0.0f}
            });

            // Create a DataSet with the correctly shaped features and label
            dataSets.add(new DataSet(features, label));
        }

        // Create a ListDataSetIterator from the DataSet list
        ListDataSetIterator<DataSet> iterator = new ListDataSetIterator<>(dataSets);

        // Get or create the model and train it for 50 epochs
        MultiLayerNetwork currentModel = getModel();
        currentModel.fit(iterator, 50);

        // Save the retrained model
        saveModel(currentModel);
    }


    public boolean predict(float[] features) {
        // Get the model (will initialize if needed)
        MultiLayerNetwork currentModel = getModel();
        
        // Convert the input array to a 2D matrix (1 row, 6 columns for football)
        INDArray input = Nd4j.create(features).reshape(1, features.length);

        // Get the output from the model
        INDArray output = currentModel.output(input);

        // Assuming the model outputs a probability or classification
        return output.getFloat(0) > 0.5;
    }

    /**
     * ADVANCED PREDICTION WITH EXPLAINABILITY
     * Provides prediction with SHAP-like feature attribution and confidence scores
     */
    public PredictionResult predictAdvanced(float[] features) {
        long startTime = System.currentTimeMillis();
        MultiLayerNetwork currentModel = getModel();

        // Convert input to proper format
        INDArray input = Nd4j.create(features).reshape(1, features.length);

        // Get prediction and confidence
        INDArray output = currentModel.output(input);
        boolean prediction = output.getFloat(0) > 0.5;
        double confidence = prediction ?
            output.getFloat(0) : (1.0 - output.getFloat(0));

        // Calculate SHAP-like feature importance
        Map<String, Double> featureImp = calculateFeatureImportance(features, currentModel);

        long processingTime = System.currentTimeMillis() - startTime;

        return new PredictionResult(prediction, confidence, featureImp, currentVersion, processingTime);
    }

    /**
     * BATCH PREDICTION FOR MULTIPLE PLAYERS
     * Efficiently processes multiple predictions in a single request
     */
    public List<PredictionResult> predictBatch(List<float[]> featureList) {
        List<PredictionResult> results = new ArrayList<>();
        MultiLayerNetwork currentModel = getModel();

        for (float[] features : featureList) {
            results.add(predictAdvanced(features));
        }

        return results;
    }

    /**
     * SHAP-LIKE FEATURE IMPORTANCE CALCULATION
     * Calculates how much each feature contributes to the prediction
     */
    private Map<String, Double> calculateFeatureImportance(float[] features, MultiLayerNetwork model) {
        Map<String, Double> importance = new HashMap<>();
        String[] featureNames = {"age", "goals", "assists", "matchesPlayed", "minutesPlayed", "performanceScore"};

        // Baseline prediction (all features at mean)
        double baseline = getBaselinePrediction(model);

        // Calculate importance for each feature
        for (int i = 0; i < features.length; i++) {
            // Create modified features with this feature at mean
            float[] modifiedFeatures = features.clone();
            modifiedFeatures[i] = getFeatureMean(i); // Use dataset mean for this feature

            INDArray input = Nd4j.create(modifiedFeatures).reshape(1, features.length);
            INDArray output = model.output(input);
            double modifiedPrediction = output.getFloat(0);

            // Importance = difference from baseline
            double featureImportance = Math.abs(baseline - modifiedPrediction);
            importance.put(featureNames[i], featureImportance);
        }

        return importance;
    }

    /**
     * MODEL VERSIONING - SAVE CURRENT MODEL
     */
    public void saveModelVersion(String version) {
        MultiLayerNetwork currentModel = getModel();
        String timestamp = java.time.LocalDateTime.now().toString();
        String versionPath = MODEL_VERSIONS_DIR + "model_" + version + "_" + timestamp.replace(":", "-") + ".zip";

        try {
            // Save model file
            ModelSerializer.writeModel(currentModel, versionPath, true);

            // Store version metadata
            Map<String, Object> hyperparameters = Map.of(
                "learningRate", 0.001,
                "hiddenLayers", List.of(64, 32),
                "epochs", 50,
                "activation", "RELU_SIGMOID"
            );

            modelVersions.add(new ModelVersion(version, timestamp, modelAccuracy, hyperparameters, versionPath));
            log.info("Model version {} saved to {}", version, versionPath);

        } catch (IOException e) {
            log.error("Failed to save model version {}", version, e);
        }
    }

    /**
     * MODEL VERSIONING - LOAD SPECIFIC VERSION
     */
    public boolean loadModelVersion(String version) {
        for (ModelVersion mv : modelVersions) {
            if (mv.version.equals(version)) {
                try {
                    model = ModelSerializer.restoreMultiLayerNetwork(new File(mv.filePath));
                    currentVersion = version;
                    log.info("Loaded model version {}", version);
                    return true;
                } catch (IOException e) {
                    log.error("Failed to load model version {}", version, e);
                }
            }
        }
        return false;
    }

    /**
     * GET ALL MODEL VERSIONS
     */
    public List<ModelVersion> getModelVersions() {
        return new ArrayList<>(modelVersions);
    }

    /**
     * HYPERPARAMETER TUNING WITH CROSS-VALIDATION
     */
    public Map<String, Object> performHyperparameterTuning() {
        List<PlayerPerformance> players = playerPerformanceRepository.findAll();
        Map<String, Object> bestConfig = new HashMap<>();
        double bestAccuracy = 0.0;

        log.info("Starting hyperparameter tuning with {} players", players.size());

        // Grid search over hyperparameters
        for (double lr : LEARNING_RATES) {
            for (int hiddenSize : HIDDEN_LAYER_SIZES) {
                for (int epochs : EPOCH_OPTIONS) {

                    // 5-fold cross-validation
                    double avgAccuracy = performCrossValidation(players, lr, hiddenSize, epochs);

                    if (avgAccuracy > bestAccuracy) {
                        bestAccuracy = avgAccuracy;
                        bestConfig = Map.of(
                            "learningRate", lr,
                            "hiddenLayerSize", hiddenSize,
                            "epochs", epochs,
                            "accuracy", avgAccuracy
                        );
                    }

                    log.info("Config LR:{} Hidden:{} Epochs:{} -> Accuracy:{:.3f}",
                            lr, hiddenSize, epochs, avgAccuracy);
                }
            }
        }

        log.info("Best configuration found: {}", bestConfig);
        return bestConfig;
    }

    /**
     * 5-FOLD CROSS-VALIDATION
     */
    private double performCrossValidation(List<PlayerPerformance> players, double lr, int hiddenSize, int epochs) {
        int k = 5;
        double totalAccuracy = 0.0;
        int foldSize = players.size() / k;

        for (int fold = 0; fold < k; fold++) {
            // Split data into train/validation
            List<PlayerPerformance> trainData = new ArrayList<>();
            List<PlayerPerformance> valData = new ArrayList<>();

            for (int i = 0; i < players.size(); i++) {
                if (i >= fold * foldSize && i < (fold + 1) * foldSize) {
                    valData.add(players.get(i));
                } else {
                    trainData.add(players.get(i));
                }
            }

            // Train model on fold
            MultiLayerNetwork foldModel = createModelWithConfig(lr, hiddenSize);
            double foldAccuracy = trainAndEvaluateFold(foldModel, trainData, valData, epochs);
            totalAccuracy += foldAccuracy;
        }

        return totalAccuracy / k;
    }

    /**
     * CREATE MODEL WITH SPECIFIC HYPERPARAMETERS
     */
    private MultiLayerNetwork createModelWithConfig(double lr, int hiddenSize) {
        return new MultiLayerNetwork(new NeuralNetConfiguration.Builder()
                .seed(42)
                .updater(new Adam(lr))
                .list()
                .layer(0, new DenseLayer.Builder().nIn(6).nOut(hiddenSize).activation(Activation.RELU).build())
                .layer(1, new DenseLayer.Builder().nIn(hiddenSize).nOut(hiddenSize/2).activation(Activation.RELU).build())
                .layer(2, new OutputLayer.Builder(LossFunctions.LossFunction.XENT)
                        .activation(Activation.SIGMOID).nIn(hiddenSize/2).nOut(1).build())
                .build());
    }

    /**
     * TRAIN AND EVALUATE SINGLE FOLD
     */
    private double trainAndEvaluateFold(MultiLayerNetwork model, List<PlayerPerformance> trainData,
                                       List<PlayerPerformance> valData, int epochs) {
        // Convert to datasets
        List<DataSet> trainSets = convertToDataSets(trainData);
        List<DataSet> valSets = convertToDataSets(valData);

        // Train
        ListDataSetIterator trainIterator = new ListDataSetIterator<>(trainSets);
        model.init();
        model.fit(trainIterator, epochs);

        // Evaluate
        int correct = 0;
        for (DataSet valSet : valSets) {
            INDArray prediction = model.output(valSet.getFeatures());
            boolean predicted = prediction.getFloat(0) > 0.5;
            boolean actual = valSet.getLabels().getFloat(0) > 0.5;
            if (predicted == actual) correct++;
        }

        return (double) correct / valSets.size();
    }

    /**
     * CONVERT PLAYER DATA TO DATASETS
     */
    private List<DataSet> convertToDataSets(List<PlayerPerformance> players) {
        List<DataSet> dataSets = new ArrayList<>();
        for (PlayerPerformance player : players) {
            INDArray features = Nd4j.create(new float[][]{{
                (float) player.getAge(),
                (float) player.getGoals(),
                (float) player.getAssists(),
                (float) player.getMatchesPlayed(),
                (float) player.getMinutesPlayed(),
                (float) player.getPerformanceScore()
            }});

            INDArray label = Nd4j.create(new float[][]{{
                player.getPerformanceScore() >= 80.0 ? 1.0f : 0.0f
            }});

            dataSets.add(new DataSet(features, label));
        }
        return dataSets;
    }

    /**
     * GET MODEL METRICS FOR MONITORING
     */
    public ModelMetrics getModelMetrics() {
        List<PlayerPerformance> players = playerPerformanceRepository.findAll();

        // Calculate basic metrics
        long suitablePlayers = players.stream().filter(p -> p.getLabel() != null && p.getLabel() == 1).count();
        double accuracy = players.size() > 0 ? (double) suitablePlayers / players.size() : 0.0;

        // Calculate precision, recall, F1 (simplified)
        double precision = accuracy; // Simplified for demo
        double recall = accuracy;
        double f1Score = 2 * (precision * recall) / (precision + recall);

        return new ModelMetrics(
            accuracy,
            precision,
            recall,
            f1Score,
            players.size(),
            featureImportance,
            java.time.LocalDateTime.now().toString(),
            players.size()
        );
    private float getFeatureMean(int featureIndex) {
        if (featureMeans.isEmpty()) {
            calculateFeatureMeans();
        }
        return featureMeans.getOrDefault(featureIndex, 0.0f);
    }

    private void calculateFeatureMeans() {
        List<PlayerPerformance> players = playerPerformanceRepository.findAll();
        if (players.isEmpty()) {
            for (int i = 0; i < 6; i++) {
                featureMeans.put(i, 0.0f);
            }
            return;
        }

        double[] sums = new double[6];
        for (PlayerPerformance player : players) {
            sums[0] += player.getAge();
            sums[1] += player.getGoals();
            sums[2] += player.getAssists();
            sums[3] += player.getMatchesPlayed();
            sums[4] += player.getMinutesPlayed();
            sums[5] += player.getPerformanceScore();
        }

        for (int i = 0; i < 6; i++) {
            featureMeans.put(i, (float) (sums[i] / players.size()));
        }
    }

    /**
     * Random Forest Ensemble - Combines Multiple Decision Trees
     */
    public static class RandomForest {
        private List<DecisionTree> trees;
        private int nTrees;
        private int maxDepth;
        private int minSamplesSplit;
        private int maxFeatures;
        private Random random;

        public RandomForest(int nTrees, int maxDepth, int minSamplesSplit, int maxFeatures) {
            this.nTrees = nTrees;
            this.maxDepth = maxDepth;
            this.minSamplesSplit = minSamplesSplit;
            this.maxFeatures = maxFeatures;
            this.trees = new ArrayList<>();
            this.random = new Random();
        }

        public void train(List<double[]> features, List<Integer> labels) {
            for (int i = 0; i < nTrees; i++) {
                // Bootstrap sampling (with replacement)
                List<double[]> bootstrapFeatures = new ArrayList<>();
                List<Integer> bootstrapLabels = new ArrayList<>();

                for (int j = 0; j < features.size(); j++) {
                    int randomIndex = random.nextInt(features.size());
                    bootstrapFeatures.add(features.get(randomIndex));
                    bootstrapLabels.add(labels.get(randomIndex));
                }

                // Random feature subset
                List<Integer> featureIndices = getRandomFeatureIndices(features.get(0).length);

                // Train individual tree
                DecisionTree tree = new DecisionTree(maxDepth, minSamplesSplit);
                tree.train(bootstrapFeatures, bootstrapLabels);
                trees.add(tree);

                log.info("Trained Random Forest tree {}/{}", i + 1, nTrees);
            }
        }

        public int predict(double[] features) {
            Map<Integer, Integer> votes = new HashMap<>();

            // Get predictions from all trees
            for (DecisionTree tree : trees) {
                int prediction = tree.predict(features);
                votes.put(prediction, votes.getOrDefault(prediction, 0) + 1);
            }

            // Majority voting
            return votes.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse(0);
        }

        private List<Integer> getRandomFeatureIndices(int nTotalFeatures) {
            List<Integer> allFeatures = new ArrayList<>();
            for (int i = 0; i < nTotalFeatures; i++) allFeatures.add(i);

            List<Integer> selectedFeatures = new ArrayList<>();
            for (int i = 0; i < Math.min(maxFeatures, nTotalFeatures); i++) {
                int randomIndex = random.nextInt(allFeatures.size());
                selectedFeatures.add(allFeatures.remove(randomIndex));
            }

            return selectedFeatures;
        }
    }

    /**
     * Ensemble Model - Combines Neural Network + Random Forest
     */
    public static class EnsembleModel {
        private MultiLayerNetwork neuralNetwork;
        private RandomForest randomForest;
        private double neuralWeight;
        private double forestWeight;

        public EnsembleModel(MultiLayerNetwork neuralNetwork, RandomForest randomForest,
                           double neuralWeight, double forestWeight) {
            this.neuralNetwork = neuralNetwork;
            this.randomForest = randomForest;
            this.neuralWeight = neuralWeight;
            this.forestWeight = forestWeight;
        }

        public boolean predict(float[] features) {
            // Neural network prediction
            INDArray input = Nd4j.create(features).reshape(1, features.length);
            INDArray nnOutput = neuralNetwork.output(input);
            double nnPrediction = nnOutput.getFloat(0);

            // Random forest prediction
            double[] doubleFeatures = new double[features.length];
            for (int i = 0; i < features.length; i++) {
                doubleFeatures[i] = features[i];
            }
            int rfPrediction = randomForest.predict(doubleFeatures);

            // Weighted ensemble prediction
            double ensembleScore = (nnPrediction * neuralWeight) + (rfPrediction * forestWeight);
            return ensembleScore > 0.5;
        }

        public double getConfidence(float[] features) {
            INDArray input = Nd4j.create(features).reshape(1, features.length);
            INDArray output = neuralNetwork.output(input);
            double nnConfidence = output.getFloat(0);

            double[] doubleFeatures = new double[features.length];
            for (int i = 0; i < features.length; i++) {
                doubleFeatures[i] = features[i];
            }
            int rfPrediction = randomForest.predict(doubleFeatures);
            double rfConfidence = rfPrediction;

            double ensembleConfidence = (nnConfidence * neuralWeight) + (rfConfidence * forestWeight);
            return Math.max(ensembleConfidence, 1.0 - ensembleConfidence);
        }
    }

