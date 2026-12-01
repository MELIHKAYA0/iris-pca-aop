package com.pcaaop.service;

import com.pcaaop.model.PcaResult;
import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.RealMatrix;
import org.apache.commons.math3.stat.correlation.Covariance;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class PcaService {

    public PcaResult applyPca(double[][] standardizedData, List<String> labels, int numComponents) {
        if (standardizedData == null || standardizedData.length == 0) {
            throw new IllegalArgumentException("Standartlastirilmis veri bos olamaz.");
        }
        int featureCount = standardizedData[0].length;
        if (numComponents < 1 || numComponents > featureCount) {
            throw new IllegalArgumentException("Bilesen sayisi 1 ile " + featureCount + " arasinda olmalidir.");
        }

        RealMatrix dataMatrix = new Array2DRowRealMatrix(standardizedData);
        Covariance covariance = new Covariance(dataMatrix);
        RealMatrix covarianceMatrix = covariance.getCovarianceMatrix();

        EigenDecomposition eigen = new EigenDecomposition(covarianceMatrix);
        double[] rawEigenvalues = eigen.getRealEigenvalues();

        Integer[] indices = new Integer[featureCount];
        for (int i = 0; i < featureCount; i++) {
            indices[i] = i;
        }
        Arrays.sort(indices, (a, b) -> Double.compare(rawEigenvalues[b], rawEigenvalues[a]));

        double[] sortedEigenvalues = new double[featureCount];
        double totalVariance = 0.0;
        for (int i = 0; i < featureCount; i++) {
            sortedEigenvalues[i] = rawEigenvalues[indices[i]];
            totalVariance += sortedEigenvalues[i];
        }

        double[] explainedVarianceRatio = new double[featureCount];
        for (int i = 0; i < featureCount; i++) {
            explainedVarianceRatio[i] = sortedEigenvalues[i] / totalVariance;
        }

        double[][] topEigenvectors = new double[featureCount][numComponents];
        for (int k = 0; k < numComponents; k++) {
            double[] vec = eigen.getEigenvector(indices[k]).toArray();
            for (int r = 0; r < featureCount; r++) {
                topEigenvectors[r][k] = vec[r];
            }
        }

        RealMatrix projectionMatrix = new Array2DRowRealMatrix(topEigenvectors);
        RealMatrix projectedMatrix = dataMatrix.multiply(projectionMatrix);

        return new PcaResult(
                projectedMatrix.getData(),
                labels,
                sortedEigenvalues,
                explainedVarianceRatio,
                topEigenvectors
        );
    }
}