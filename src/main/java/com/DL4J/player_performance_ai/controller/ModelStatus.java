package com.DL4J.player_performance_ai.controller;

public class ModelStatus {
    private String lastTrained;
    private int datasetSize;
    private boolean isTraining;

    public ModelStatus(String lastTrained, int datasetSize, boolean isTraining) {
        this.lastTrained = lastTrained;
        this.datasetSize = datasetSize;
        this.isTraining = isTraining;
    }

    // Getters and setters
    public String getLastTrained() { return lastTrained; }
    public void setLastTrained(String lastTrained) { this.lastTrained = lastTrained; }

    public int getDatasetSize() { return datasetSize; }
    public void setDatasetSize(int datasetSize) { this.datasetSize = datasetSize; }

    public boolean isTraining() { return isTraining; }
    public void setTraining(boolean training) { isTraining = training; }
}
