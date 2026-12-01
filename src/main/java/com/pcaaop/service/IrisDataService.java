package com.pcaaop.service;

import com.pcaaop.model.IrisSample;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class IrisDataService {

    public List<IrisSample> loadDataset(String resourcePath) {
        if (resourcePath == null || resourcePath.isBlank()) {
            throw new IllegalArgumentException("Veri seti dosya yolu bos olamaz.");
        }

        List<IrisSample> samples = new ArrayList<>();
        ClassPathResource resource = new ClassPathResource(resourcePath);

        if (!resource.exists()) {
            throw new IllegalArgumentException("Veri seti bulunamadi: " + resourcePath);
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String line = reader.readLine();
            if (line == null) {
                throw new IllegalStateException("Veri seti dosyasi bos.");
            }

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length != 5) {
                    throw new IllegalArgumentException("Gecersiz CSV satiri: " + line);
                }

                double sepalLength = Double.parseDouble(parts[0].trim());
                double sepalWidth = Double.parseDouble(parts[1].trim());
                double petalLength = Double.parseDouble(parts[2].trim());
                double petalWidth = Double.parseDouble(parts[3].trim());
                String species = parts[4].trim();

                samples.add(new IrisSample(sepalLength, sepalWidth, petalLength, petalWidth, species));
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Veri seti okunurken hata olustu: " + e.getMessage(), e);
        }

        return samples;
    }

    public void summarizeDataset(List<IrisSample> samples) {
        System.out.println("\n================ IRIS VERI SETI OZETI ================");
        System.out.println("Toplam Ornek Sayisi : " + samples.size());
        System.out.println("Ozellikler (4 adet) : sepal_length, sepal_width, petal_length, petal_width");

        Map<String, Integer> speciesCounts = new LinkedHashMap<>();
        for (IrisSample sample : samples) {
            speciesCounts.merge(sample.getSpecies(), 1, Integer::sum);
        }

        System.out.println("Tur Dagilimi        : " + speciesCounts);

        String[] featureNames = {"Sepal Length", "Sepal Width", "Petal Length", "Petal Width"};
        for (int col = 0; col < 4; col++) {
            double min = Double.MAX_VALUE;
            double max = Double.MIN_VALUE;
            double sum = 0.0;

            for (IrisSample sample : samples) {
                double val = sample.toFeatureArray()[col];
                if (val < min) min = val;
                if (val > max) max = val;
                sum += val;
            }

            double mean = sum / samples.size();
            System.out.printf("%-14s -> Min: %.2f | Max: %.2f | Ortalama: %.2f%n",
                    featureNames[col], min, max, mean);
        }
        System.out.println("======================================================\n");
    }

    public double[][] preprocessData(List<IrisSample> samples) {
        int rows = samples.size();
        int cols = 4;
        double[][] raw = new double[rows][cols];

        for (int i = 0; i < rows; i++) {
            raw[i] = samples.get(i).toFeatureArray();
        }

        double[] means = new double[cols];
        double[] stds = new double[cols];

        for (int j = 0; j < cols; j++) {
            double sum = 0.0;
            for (int i = 0; i < rows; i++) {
                sum += raw[i][j];
            }
            means[j] = sum / rows;

            double varianceSum = 0.0;
            for (int i = 0; i < rows; i++) {
                double diff = raw[i][j] - means[j];
                varianceSum += diff * diff;
            }
            stds[j] = Math.sqrt(varianceSum / rows);
            if (stds[j] == 0.0) {
                throw new IllegalStateException("Standart sapma sifir olamaz, sutun: " + j);
            }
        }

        double[][] standardized = new double[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                standardized[i][j] = (raw[i][j] - means[j]) / stds[j];
            }
        }

        return standardized;
    }
}