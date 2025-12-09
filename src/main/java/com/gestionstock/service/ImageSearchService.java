package com.gestionstock.service;

import com.gestionstock.dao.ProductDAO;
import com.gestionstock.model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service pour la recherche intelligente par image utilisant l'IA.
 * Extrait les features de l'image recherchée et les compare avec celles des produits en base.
 */
public class ImageSearchService {
    private static final Logger logger = LoggerFactory.getLogger(ImageSearchService.class);
    private final ProductDAO productDAO;
    private final ImageFeatureExtractor featureExtractor;
    private static final double SIMILARITY_THRESHOLD = 0.1; // Seuil de similarité minimum (réduit pour être plus permissif)

    /**
     * Constructeur qui initialise le DAO et l'extracteur de features.
     */
    public ImageSearchService() {
        this.productDAO = new ProductDAO();
        this.featureExtractor = new ImageFeatureExtractor();
    }

    /**
     * Recherche des produits similaires à partir d'une image.
     * 
     * 1. Extrait les features de l'image recherchée
     * 2. Compare avec les features des produits en base
     * 3. Retourne les produits les plus similaires (triés par score de similarité)
     * 
     * @param imageFile Le fichier image à analyser
     * @return Liste des produits similaires triés par similarité décroissante
     */
    public List<Product> searchSimilarProducts(File imageFile) {
        logger.info("Recherche de produits similaires pour l'image: {}", imageFile.getName());
        
        try {
            // Vérifier que le fichier existe
            if (!imageFile.exists() || !imageFile.isFile()) {
                logger.warn("Le fichier image n'existe pas: {}", imageFile.getPath());
                return new ArrayList<>();
            }

            // Vérifier le type de fichier
            String fileName = imageFile.getName().toLowerCase();
            if (!fileName.endsWith(".jpg") && !fileName.endsWith(".jpeg") && 
                !fileName.endsWith(".png") && !fileName.endsWith(".gif") &&
                !fileName.endsWith(".bmp")) {
                logger.warn("Format d'image non supporté: {}", fileName);
                return new ArrayList<>();
            }

            // Extraire les features de l'image recherchée
            logger.info("Extraction des features de l'image recherchée...");
            float[] queryFeatures = featureExtractor.extractFeatures(imageFile);
            if (queryFeatures == null || queryFeatures.length == 0) {
                logger.warn("Impossible d'extraire les features de l'image");
                return new ArrayList<>();
            }
            logger.info("Features extraites: {} dimensions", queryFeatures.length);

            // Récupérer tous les produits
            List<Product> allProducts = productDAO.findAll();
            logger.info("Total de produits en base: {}", allProducts.size());
            
            // Filtrer les produits avec des features
            List<Product> productsWithFeatures = allProducts.stream()
                .filter(p -> {
                    boolean hasFeatures = p.getImageFeatures() != null && 
                                        p.getImageFeatures().length > 0;
                    boolean hasImagePath = p.getImagePath() != null && 
                                         !p.getImagePath().isEmpty();
                    if (!hasFeatures) {
                        logger.debug("Produit '{}' n'a pas de features (imagePath: {})", 
                                   p.getNom(), p.getImagePath());
                    }
                    return hasFeatures && hasImagePath;
                })
                .collect(Collectors.toList());

            logger.info("{} produits avec features trouvés sur {} total", 
                       productsWithFeatures.size(), allProducts.size());

            if (productsWithFeatures.isEmpty()) {
                logger.warn("Aucun produit avec features trouvé. Assurez-vous que les produits ont été créés avec des images.");
                return new ArrayList<>();
            }

            // Calculer la similarité pour chaque produit
            List<ProductSimilarity> similarities = new ArrayList<>();
            for (Product product : productsWithFeatures) {
                double similarity = calculateSimilarity(queryFeatures, product.getImageFeatures());
                logger.debug("Similarité avec '{}': {}", product.getNom(), String.format("%.4f", similarity));
                
                // Ajouter tous les résultats pour déboguer, mais marquer ceux en dessous du seuil
                if (similarity >= SIMILARITY_THRESHOLD) {
                    similarities.add(new ProductSimilarity(product, similarity));
                    logger.info("Produit '{}' ajouté avec similarité: {}", 
                              product.getNom(), String.format("%.4f", similarity));
                } else {
                    logger.debug("Produit '{}' rejeté (similarité {} < seuil {})", 
                               product.getNom(), 
                               String.format("%.4f", similarity), 
                               String.format("%.4f", SIMILARITY_THRESHOLD));
                }
            }

            // Trier par similarité décroissante
            similarities.sort(Comparator.comparingDouble(ProductSimilarity::getSimilarity).reversed());

            // Extraire les produits
            List<Product> similarProducts = similarities.stream()
                .map(ProductSimilarity::getProduct)
                .collect(Collectors.toList());

            logger.info("{} produits similaires trouvés (seuil: {})", 
                       similarProducts.size(), String.format("%.4f", SIMILARITY_THRESHOLD));
            
            if (similarProducts.isEmpty() && !productsWithFeatures.isEmpty()) {
                logger.warn("Aucun produit n'a atteint le seuil de similarité. " +
                           "Essayez de réduire le seuil ou vérifiez que les images sont vraiment similaires.");
            }
            
            return similarProducts;
        } catch (Exception e) {
            logger.error("Erreur lors de la recherche par image", e);
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * Calcule la similarité cosinus entre deux vecteurs de features.
     * La similarité cosinus est comprise entre -1 et 1, mais pour des features normalisées,
     * elle est généralement entre 0 et 1.
     * 
     * @param features1 Premier vecteur de features
     * @param features2 Second vecteur de features
     * @return Score de similarité (0-1)
     */
    private double calculateSimilarity(float[] features1, float[] features2) {
        if (features1 == null || features2 == null) {
            return 0.0;
        }
        
        int minLength = Math.min(features1.length, features2.length);
        if (minLength == 0) {
            return 0.0;
        }

        // Calcul de la similarité cosinus
        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;
        
        for (int i = 0; i < minLength; i++) {
            dotProduct += features1[i] * features2[i];
            norm1 += features1[i] * features1[i];
            norm2 += features2[i] * features2[i];
        }
        
        if (norm1 == 0.0 || norm2 == 0.0) {
            return 0.0;
        }
        
        double similarity = dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
        
        // Normaliser entre 0 et 1 (la similarité cosinus peut être négative)
        return Math.max(0.0, similarity);
    }

    /**
     * Classe interne pour stocker un produit avec son score de similarité.
     */
    private static class ProductSimilarity {
        private final Product product;
        private final double similarity;

        public ProductSimilarity(Product product, double similarity) {
            this.product = product;
            this.similarity = similarity;
        }

        public Product getProduct() {
            return product;
        }

        public double getSimilarity() {
            return similarity;
        }
    }
}
