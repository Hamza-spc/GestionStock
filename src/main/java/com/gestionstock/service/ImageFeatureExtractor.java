package com.gestionstock.service;

import org.bytedeco.javacpp.Loader;
import org.bytedeco.opencv.global.opencv_imgcodecs;
import org.bytedeco.opencv.global.opencv_imgproc;
import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_core.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.nio.ByteBuffer;

/**
 * Service d'extraction de features d'images utilisant OpenCV.
 * Extrait un vecteur de caractéristiques visuelles pour la recherche par similarité.
 */
public class ImageFeatureExtractor {
    private static final Logger logger = LoggerFactory.getLogger(ImageFeatureExtractor.class);
    private static final int FEATURE_DIMENSION = 256; // Dimension du vecteur de features
    private static final int RESIZE_WIDTH = 224;
    private static final int RESIZE_HEIGHT = 224;
    
    static {
        try {
            // Charger les bibliothèques natives OpenCV
            Loader.load(org.bytedeco.opencv.global.opencv_core.class);
            Loader.load(org.bytedeco.opencv.global.opencv_imgcodecs.class);
            Loader.load(org.bytedeco.opencv.global.opencv_imgproc.class);
            logger.info("OpenCV chargé avec succès");
        } catch (Exception e) {
            logger.error("Erreur lors du chargement d'OpenCV", e);
        }
    }

    /**
     * Extrait les features d'une image.
     * Combine plusieurs descripteurs visuels :
     * - Histogramme de couleurs (RGB et HSV)
     * - Texture (gradients)
     * - Statistiques de l'image
     * 
     * @param imageFile Le fichier image
     * @return Vecteur de features de dimension FEATURE_DIMENSION
     */
    public float[] extractFeatures(File imageFile) {
        if (imageFile == null || !imageFile.exists()) {
            logger.warn("Fichier image invalide: {}", imageFile);
            return new float[FEATURE_DIMENSION];
        }

        Mat image = null;
        Mat resized = null;
        Mat gray = null;
        Mat hsv = null;

        try {
            // Charger l'image
            image = opencv_imgcodecs.imread(imageFile.getAbsolutePath());
            if (image == null || image.empty()) {
                logger.warn("Impossible de charger l'image: {}", imageFile.getAbsolutePath());
                return new float[FEATURE_DIMENSION];
            }

            // Redimensionner l'image pour un traitement uniforme
            resized = new Mat();
            opencv_imgproc.resize(image, resized, new Size(RESIZE_WIDTH, RESIZE_HEIGHT));
            
            // Extraire différents types de features
            float[] features = new float[FEATURE_DIMENSION];
            int offset = 0;
            
            // 1. Histogramme RGB simplifié (64 features)
            offset = extractSimpleColorHistogram(resized, features, offset, 64);
            
            // 2. Convertir en HSV et extraire histogramme HSV (64 features)
            hsv = new Mat();
            opencv_imgproc.cvtColor(resized, hsv, opencv_imgproc.COLOR_BGR2HSV);
            offset = extractSimpleColorHistogram(hsv, features, offset, 64);
            
            // 3. Statistiques de l'image (moyenne, écart-type par canal) - 64 features
            offset = extractStatisticalFeatures(resized, features, offset, 64);
            
            // 4. Gradients simplifiés (texture) - 64 features
            gray = new Mat();
            opencv_imgproc.cvtColor(resized, gray, opencv_imgproc.COLOR_BGR2GRAY);
            offset = extractSimpleGradientFeatures(gray, features, offset, 64);
            
            logger.info("Features extraites avec succès pour: {} (dimension: {})", 
                       imageFile.getName(), FEATURE_DIMENSION);
            return features;
            
        } catch (Exception e) {
            logger.error("Erreur lors de l'extraction des features", e);
            return new float[FEATURE_DIMENSION];
        } finally {
            // Libérer la mémoire
            if (image != null) image.close();
            if (resized != null) resized.close();
            if (gray != null) gray.close();
            if (hsv != null) hsv.close();
        }
    }

    /**
     * Extrait un histogramme de couleurs simplifié.
     */
    private int extractSimpleColorHistogram(Mat image, float[] features, int offset, int numFeatures) {
        try {
            int channels = image.channels();
            int featuresPerChannel = numFeatures / Math.max(channels, 3);
            
            for (int c = 0; c < Math.min(channels, 3) && offset < features.length; c++) {
                Mat channel = new Mat();
                org.bytedeco.opencv.global.opencv_core.extractChannel(image, channel, c);
                
                // Calculer moyenne et écart-type
                ByteBuffer buffer = channel.createBuffer();
                long sum = 0;
                int count = 0;
                
                while (buffer.hasRemaining() && count < channel.rows() * channel.cols()) {
                    sum += buffer.get() & 0xFF;
                    count++;
                }
                
                float mean = count > 0 ? (float) sum / count : 0;
                
                // Calculer écart-type
                buffer.rewind();
                count = 0;
                float variance = 0;
                while (buffer.hasRemaining() && count < channel.rows() * channel.cols()) {
                    int value = buffer.get() & 0xFF;
                    variance += (value - mean) * (value - mean);
                    count++;
                }
                variance = count > 0 ? variance / count : 0;
                float stdDev = (float) Math.sqrt(variance);
                
                // Remplir les features
                for (int i = 0; i < featuresPerChannel && (offset + i) < features.length; i++) {
                    if (i == 0) {
                        features[offset + i] = mean / 255.0f;
                    } else if (i == 1) {
                        features[offset + i] = stdDev / 255.0f;
                    } else {
                        // Distribution basée sur la moyenne et l'écart-type
                        features[offset + i] = (mean + (i - 1) * stdDev / featuresPerChannel) / 255.0f;
                    }
                }
                offset += featuresPerChannel;
                
                channel.close();
            }
            
            // Remplir le reste avec des zéros si nécessaire
            while (offset < features.length && offset < numFeatures) {
                features[offset++] = 0.0f;
            }
            
            return offset;
        } catch (Exception e) {
            logger.error("Erreur lors de l'extraction de l'histogramme", e);
            // Remplir avec des zéros en cas d'erreur
            while (offset < features.length && offset < numFeatures) {
                features[offset++] = 0.0f;
            }
            return offset;
        }
    }

    /**
     * Extrait des features basées sur les gradients (texture) de manière simplifiée.
     */
    private int extractSimpleGradientFeatures(Mat gray, float[] features, int offset, int numFeatures) {
        try {
            // Calculer les gradients avec Sobel
            Mat gradX = new Mat();
            Mat gradY = new Mat();
            opencv_imgproc.Sobel(gray, gradX, org.bytedeco.opencv.global.opencv_core.CV_32F, 1, 0, 3, 1.0, 0.0, org.bytedeco.opencv.global.opencv_core.BORDER_DEFAULT);
            opencv_imgproc.Sobel(gray, gradY, org.bytedeco.opencv.global.opencv_core.CV_32F, 0, 1, 3, 1.0, 0.0, org.bytedeco.opencv.global.opencv_core.BORDER_DEFAULT);
            
            // Calculer la magnitude
            Mat magnitude = new Mat();
            org.bytedeco.opencv.global.opencv_core.cartToPolar(gradX, gradY, magnitude, new Mat(), false);
            
            // Extraire des statistiques
            org.bytedeco.opencv.opencv_core.Scalar meanScalar = org.bytedeco.opencv.global.opencv_core.mean(magnitude);
            double mean = meanScalar.get(0);
            
            // Remplir les features avec des valeurs basées sur la magnitude
            for (int i = 0; i < numFeatures && (offset + i) < features.length; i++) {
                features[offset + i] = (float) (mean / 255.0);
            }
            offset += numFeatures;
            
            gradX.close();
            gradY.close();
            magnitude.close();
            
            return offset;
        } catch (Exception e) {
            logger.error("Erreur lors de l'extraction des gradients", e);
            // Remplir avec des zéros
            while (offset < features.length && offset < numFeatures) {
                features[offset++] = 0.0f;
            }
            return offset;
        }
    }

    /**
     * Extrait des statistiques de l'image (moyenne, écart-type par canal).
     */
    private int extractStatisticalFeatures(Mat image, float[] features, int offset, int numFeatures) {
        try {
            int channels = Math.min(image.channels(), 3);
            int featuresPerChannel = numFeatures / channels;
            
            for (int c = 0; c < channels; c++) {
                Mat channel = new Mat();
                org.bytedeco.opencv.global.opencv_core.extractChannel(image, channel, c);
                
                // Calculer moyenne et écart-type
                org.bytedeco.opencv.opencv_core.Scalar meanScalar = org.bytedeco.opencv.global.opencv_core.mean(channel);
                double mean = meanScalar.get(0);
                
                // Calculer l'écart-type
                ByteBuffer buffer = channel.createBuffer();
                int count = 0;
                double variance = 0;
                while (buffer.hasRemaining() && count < channel.rows() * channel.cols()) {
                    int value = buffer.get() & 0xFF;
                    variance += (value - mean) * (value - mean);
                    count++;
                }
                variance = count > 0 ? variance / count : 0;
                double stdDev = Math.sqrt(variance);
                
                // Remplir les features
                for (int i = 0; i < featuresPerChannel && (offset + i) < features.length; i++) {
                    if (i == 0) {
                        features[offset + i] = (float) (mean / 255.0);
                    } else if (i == 1) {
                        features[offset + i] = (float) (stdDev / 255.0);
                    } else {
                        features[offset + i] = (float) ((mean + (i - 1) * stdDev / featuresPerChannel) / 255.0);
                    }
                }
                offset += featuresPerChannel;
                
                channel.close();
            }
            
            return offset;
        } catch (Exception e) {
            logger.error("Erreur lors de l'extraction des statistiques", e);
            // Remplir avec des zéros
            while (offset < features.length && offset < numFeatures) {
                features[offset++] = 0.0f;
            }
            return offset;
        }
    }
}
