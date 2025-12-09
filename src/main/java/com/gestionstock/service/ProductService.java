package com.gestionstock.service;

import com.gestionstock.dao.ProductDAO;
import com.gestionstock.model.Product;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.List;

/**
 * Service métier pour la gestion des produits.
 * Fait le lien entre la couche DAO et la couche UI.
 */
public class ProductService {
    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);
    private final ProductDAO productDAO;
    private final ImageFeatureExtractor featureExtractor;

    /**
     * Constructeur qui initialise le DAO et l'extracteur de features.
     */
    public ProductService() {
        this.productDAO = new ProductDAO();
        this.featureExtractor = new ImageFeatureExtractor();
    }

    /**
     * Crée un nouveau produit.
     * Extrait automatiquement les features de l'image si une image est fournie.
     * @param product Le produit à créer
     * @return Le produit créé
     */
    public Product createProduct(Product product) {
        logger.info("Création d'un nouveau produit: {}", product.getNom());
        validateProduct(product);
        
        // Extraire les features de l'image si présente
        extractAndSetImageFeatures(product);
        
        return productDAO.create(product);
    }

    /**
     * Récupère tous les produits.
     * @return Liste de tous les produits
     */
    public List<Product> getAllProducts() {
        logger.info("Récupération de tous les produits");
        return productDAO.findAll();
    }

    /**
     * Récupère un produit par son ID.
     * @param id L'ID du produit
     * @return Le produit trouvé ou null
     */
    public Product getProductById(ObjectId id) {
        logger.info("Récupération du produit avec ID: {}", id);
        return productDAO.findById(id);
    }

    /**
     * Met à jour un produit existant.
     * Extrait automatiquement les features de l'image si une image est fournie.
     * @param product Le produit à mettre à jour
     * @return true si la mise à jour a réussi
     */
    public boolean updateProduct(Product product) {
        logger.info("Mise à jour du produit: {}", product.getNom());
        validateProduct(product);
        if (product.getId() == null) {
            throw new IllegalArgumentException("L'ID du produit est requis pour la mise à jour");
        }
        
        // Extraire les features de l'image si présente
        extractAndSetImageFeatures(product);
        
        return productDAO.update(product);
    }

    /**
     * Supprime un produit.
     * @param id L'ID du produit à supprimer
     * @return true si la suppression a réussi
     */
    public boolean deleteProduct(ObjectId id) {
        logger.info("Suppression du produit avec ID: {}", id);
        return productDAO.delete(id);
    }

    /**
     * Recherche des produits par nom ou catégorie.
     * @param searchTerm Le terme de recherche
     * @return Liste des produits correspondants
     */
    public List<Product> searchProducts(String searchTerm) {
        logger.info("Recherche de produits avec le terme: {}", searchTerm);
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllProducts();
        }
        return productDAO.searchByNomOrCategorie(searchTerm.trim());
    }

    /**
     * Valide les données d'un produit avant sauvegarde.
     * @param product Le produit à valider
     * @throws IllegalArgumentException si les données sont invalides
     */
    private void validateProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Le produit ne peut pas être null");
        }
        if (product.getNom() == null || product.getNom().trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du produit est requis");
        }
        if (product.getPrix() == null || product.getPrix() < 0) {
            throw new IllegalArgumentException("Le prix doit être positif");
        }
        if (product.getQuantite() == null || product.getQuantite() < 0) {
            throw new IllegalArgumentException("La quantité doit être positive ou nulle");
        }
        if (product.getCategorie() == null || product.getCategorie().trim().isEmpty()) {
            throw new IllegalArgumentException("La catégorie est requise");
        }
    }

    /**
     * Extrait les features de l'image d'un produit si une image est présente.
     * @param product Le produit dont on veut extraire les features
     */
    private void extractAndSetImageFeatures(Product product) {
        if (product.getImagePath() != null && !product.getImagePath().trim().isEmpty()) {
            try {
                File imageFile = new File(product.getImagePath());
                if (imageFile.exists() && imageFile.isFile()) {
                    logger.info("Extraction des features pour l'image: {}", product.getImagePath());
                    float[] features = featureExtractor.extractFeatures(imageFile);
                    product.setImageFeatures(features);
                    logger.info("Features extraites avec succès (dimension: {})", 
                               features != null ? features.length : 0);
                } else {
                    logger.warn("Le fichier image n'existe pas: {}", product.getImagePath());
                    product.setImageFeatures(null);
                }
            } catch (Exception e) {
                logger.error("Erreur lors de l'extraction des features de l'image", e);
                product.setImageFeatures(null);
            }
        } else {
            // Pas d'image, pas de features
            product.setImageFeatures(null);
        }
    }
}

