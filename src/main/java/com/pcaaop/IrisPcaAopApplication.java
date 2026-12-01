package com.pcaaop;

import com.pcaaop.aspect.PerformanceAspect;
import com.pcaaop.model.IrisSample;
import com.pcaaop.model.PcaResult;
import com.pcaaop.service.IrisDataService;
import com.pcaaop.service.PcaService;
import com.pcaaop.service.VisualizationService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class IrisPcaAopApplication {

    public static void main(String[] args) {
        SpringApplication.run(IrisPcaAopApplication.class, args);
    }

    @Bean
    public CommandLineRunner run(IrisDataService dataService,
                                 PcaService pcaService,
                                 VisualizationService visualizationService,
                                 PerformanceAspect performanceAspect) {
        return args -> {
            List<IrisSample> samples = dataService.loadDataset("iris.csv");
            dataService.summarizeDataset(samples);

            double[][] standardized = dataService.preprocessData(samples);
            List<String> labels = samples.stream().map(IrisSample::getSpecies).toList();

            PcaResult pcaResult = pcaService.applyPca(standardized, labels, 2);

            System.out.println("\n==================== PCA ANALIZ SONUCLARI ====================");
            double[] eigenvalues = pcaResult.getEigenvalues();
            double[] varianceRatios = pcaResult.getExplainedVarianceRatio();
            double cumulative = 0.0;
            for (int i = 0; i < eigenvalues.length; i++) {
                cumulative += varianceRatios[i] * 100.0;
                System.out.printf("PC%d -> Ozdeger: %.4f | Aciklanan Varyans: %.2f%% | Kumulatif: %.2f%%%n",
                        (i + 1), eigenvalues[i], varianceRatios[i] * 100.0, cumulative);
            }
            System.out.println("==============================================================\n");

            String chartPath = visualizationService.savePcaScatterPlot(pcaResult, "pca_scatter_plot");
            System.out.println("PCA grafigi kaydedildi: " + chartPath + "\n");

            System.out.println("--- AOP Hata Yonetimi ve Dogrulama Testi ---");
            try {
                dataService.loadDataset("olmayan_dosya.csv");
            } catch (Exception e) {
                System.out.println("Beklenen test hatasi yakalandi: " + e.getMessage());
            }

            performanceAspect.printPerformanceReport();
        };
    }
}