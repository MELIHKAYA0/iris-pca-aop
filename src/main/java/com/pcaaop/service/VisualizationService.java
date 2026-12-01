package com.pcaaop.service;

import com.pcaaop.model.PcaResult;
import org.knowm.xchart.BitmapEncoder;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;
import org.knowm.xchart.XYSeries;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class VisualizationService {

    public String savePcaScatterPlot(PcaResult pcaResult, String outputFilePath) {
        if (pcaResult == null || pcaResult.getProjectedData().length == 0) {
            throw new IllegalArgumentException("Gorsellestirme icin PCA sonucu bos olamaz.");
        }

        double pc1Var = pcaResult.getExplainedVarianceRatio()[0] * 100.0;
        double pc2Var = pcaResult.getExplainedVarianceRatio()[1] * 100.0;

        XYChart chart = new XYChartBuilder()
                .width(900)
                .height(650)
                .title("Iris Veri Seti - PCA (PC1 vs PC2)")
                .xAxisTitle(String.format("PC1 (Aciklanan Varyans: %.2f%%)", pc1Var))
                .yAxisTitle(String.format("PC2 (Aciklanan Varyans: %.2f%%)", pc2Var))
                .build();

        chart.getStyler().setDefaultSeriesRenderStyle(XYSeries.XYSeriesRenderStyle.Scatter);
        chart.getStyler().setMarkerSize(8);

        Map<String, List<Double>> xBySpecies = new LinkedHashMap<>();
        Map<String, List<Double>> yBySpecies = new LinkedHashMap<>();

        double[][] projected = pcaResult.getProjectedData();
        List<String> labels = pcaResult.getLabels();

        for (int i = 0; i < projected.length; i++) {
            String species = labels.get(i);
            xBySpecies.computeIfAbsent(species, k -> new ArrayList<>()).add(projected[i][0]);
            yBySpecies.computeIfAbsent(species, k -> new ArrayList<>()).add(projected[i][1]);
        }

        for (String species : xBySpecies.keySet()) {
            chart.addSeries(species, xBySpecies.get(species), yBySpecies.get(species));
        }

        try {
            BitmapEncoder.saveBitmap(chart, outputFilePath, BitmapEncoder.BitmapFormat.PNG);
            return outputFilePath.endsWith(".png") ? outputFilePath : outputFilePath + ".png";
        } catch (Exception e) {
            throw new RuntimeException("Grafik kaydedilirken hata olustu: " + e.getMessage(), e);
        }
    }
}