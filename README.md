# Iris Veri Seti Üzerinde PCA Analizi ve AOP Tabanlı İzleme Sistemi

Bu proje, makine öğrenmesinde yaygın olarak kullanılan **Iris veri seti** üzerinde **Temel Bileşenler Analizi (PCA - Principal Component Analysis)** uygulamak ve tüm bu süreci **Aspect-Oriented Programming (AOP)** yaklaşımıyla izlemek, loglamak, doğrulamak ve performans analizini yapmak amacıyla **Java 21** ve **Spring Boot AOP** kullanılarak geliştirilmiştir.

---

## Proje Mimarisi ve Klasör Yapısı

```text
iris-pca-aop/
├── src/main/java/com/pcaaop/
│   ├── IrisPcaAopApplication.java      # Uygulama giriş noktası ve akış yönetimi
│   ├── model/
│   │   ├── IrisSample.java             # Iris veri seti satır modeli
│   │   ├── PcaResult.java              # PCA özdeğer, varyans ve projeksiyon modeli
│   │   └── PerformanceMetric.java      # AOP performans ölçüm modeli
│   ├── service/
│   │   ├── IrisDataService.java        # Veri yükleme, özetleme ve standartlaştırma
│   │   ├── PcaService.java             # Kovaryans matrisi ve özdeğer ayrışımı ile PCA
│   │   └── VisualizationService.java   # XChart ile 2D saçılım grafiği üretimi
│   └── aspect/
│       ├── ValidationAspect.java       # @Before ile parametre ve veri doğrulama
│       ├── LoggingAspect.java          # @Before / @AfterReturning ile işlem loglama
│       ├── PerformanceAspect.java      # @Around ile süre (ms) ve bellek (KB) ölçümü
│       └── ErrorHandlingAspect.java    # @AfterThrowing ile merkezi hata yakalama
├── src/main/resources/
│   └── iris.csv                        # 150 örnekli Iris veri seti
├── pca_scatter_plot.png                # Oluşturulan PCA görselleştirme çıktısı
└── pom.xml                             # Maven bağımlılık yapılandırması
```

---

## Kullanılan Teknolojiler ve Kütüphaneler

| Teknoloji / Kütüphane | Kullanım Amacı |
| :--- | :--- |
| **Java 21** | Temel programlama dili |
| **Spring Boot 3.4.5 & Spring AOP** | Kesişen ilgilerin (Cross-Cutting Concerns) modüler yönetimi |
| **Apache Commons Math 3.6.1** | Kovaryans matrisi, özdeğer ve özvektör hesaplamaları |
| **XChart 3.8.8** | PCA sonuçlarının 2 boyutlu saçılım grafiğine (PNG) aktarılması |
| **SLF4J & Logback** | Yapılandırılmış konsol loglaması |

---

## Gerçekleştirilen İşlemler

### 1. Iris Veri Seti ve PCA Süreci
* **Veri Yükleme ve Özetleme:** `iris.csv` dosyası okunarak 150 örneğin 4 sayısal özelliği (`sepal_length`, `sepal_width`, `petal_length`, `petal_width`) ve 3 sınıf dağılımı (`setosa`, `versicolor`, `virginica` — her biri 50 örnek) raporlanır.
* **Ön İşleme (Standartlaştırma):** Her özellik için Z-skoru normalizasyonu uygulanarak ölçek farklılıkları giderilir.
* **PCA Uygulaması:** Standartlaştırılmış matrisin kovaryans matrisi çıkarılır, özdeğer/özvektör ayrışımı yapılır ve 4 boyutlu veri 2 temel bileşene (`PC1`, `PC2`) indirgenir.
* **Görselleştirme:** Elde edilen 2 boyutlu veriler türlerine göre renklendirilerek `pca_scatter_plot.png` olarak kaydedilir.

### 2. AOP (Aspect-Oriented Programming) Katmanı
İş mantığı (servis sınıfları) kirletilmeden tüm kesişen sorumluluklar `@Aspect` sınıflarına ayrılmıştır:
* **Veri Doğrulama (`ValidationAspect` - `@Order(1)`):** Metotlar çalışmadan önce `null`, boş liste, negatif değer veya `NaN/Infinity` kontrolü yapar.
* **İşlem Loglama (`LoggingAspect` - `@Order(2)`):** Her servis metodunun başlangıcını ve dönüş tipini loglar.
* **Performans ve Metrik Toplama (`PerformanceAspect` - `@Order(3)`):** `@Around` ile her metodun çalışma süresini (milisaniye) ve bellek değişimini (KB) ölçerek program sonunda özet rapor sunar.
* **Hata Yönetimi (`ErrorHandlingAspect` - `@Order(4)`):** `@AfterThrowing` ile servis katmanında oluşan istisnaları merkezi olarak yakalar ve hata tipini/mesajını loglar.

---

## Örnek PCA Analiz Sonuçları

| Bileşen | Özdeğer (Eigenvalue) | Açıklanan Varyans | Kümülatif Varyans |
| :--- | :---: | :---: | :---: |
| **PC1** | 2.9381 | %72.96 | %72.96 |
| **PC2** | 0.9202 | %22.85 | **%95.81** |
| **PC3** | 0.1477 | %3.67 | %99.48 |
| **PC4** | 0.0209 | %0.52 | %100.00 |

### PCA Saçılım Grafiği
![Iris PCA Scatter Plot](pca_scatter_plot.png)

---

## Kurulum ve Çalıştırma

Projeyi bilgisayarınızda çalıştırmak için **Java 21** kurulu olması yeterlidir (Maven Wrapper proje içindedir):

```bash
git clone [https://github.com/MELIHKAYA0/iris-pca-aop.git](https://github.com/MELIHKAYA0/iris-pca-aop.git)
cd iris-pca-aop
```

**Windows (PowerShell / CMD):**
```powershell
.\mvnw.cmd spring-boot:run
```

**macOS / Linux:**
```bash
./mvnw spring-boot:run
```

---

## Proje Ekibi
* **Melih Kaya** - 5250505034