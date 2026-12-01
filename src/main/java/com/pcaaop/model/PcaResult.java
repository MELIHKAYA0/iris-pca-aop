package com.pcaaop.model;

import java.util.List;

public class PcaResult {
    private final double[][] projectedData;
    private final List<String> labels;
    private final double[] eigenvalues;
    private final double[] explainedVarianceRatio;
    private final double[][] eigenvectors;

    public PcaResult(double[][] projectedData, List<String> labels, double[] eigenvalues,
                     double[] explainedVarianceRatio, double[][] eigenvectors) {
        this.projectedData = projectedData;
        this.labels = labels;
        this.eigenvalues = eigenvalues;
        this.explainedVarianceRatio = explainedVarianceRatio;
        this.eigenvectors = eigenvectors;
    }

    public double[][] getProjectedData() {
        return projectedData;
    }

    public List<String> getLabels() {
        return labels;
    }

    public double[] getEigenvalues() {
        return eigenvalues;
    }

    public double[] getExplainedVarianceRatio() {
        return explainedVarianceRatio;
    }

    public double[][] getEigenvectors() {
        return eigenvectors;
    }
}