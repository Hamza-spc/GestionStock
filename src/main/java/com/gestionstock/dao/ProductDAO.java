package com.gestionstock.dao;

import com.gestionstock.model.Product;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Data Access Object pour les opérations CRUD sur les produits dans MongoDB.
 */
public class ProductDAO {
    private static final Logger logger = LoggerFactory.getLogger(ProductDAO.class);
    private final MongoCollection<Document> collection;

    /**
     * Constructeur qui initialise la collection MongoDB.
     */
    public ProductDAO() {
        MongoDatabase database = MongoConnection.getInstance().getDatabase();
        this.collection = database.getCollection("products");
        logger.info("ProductDAO initialisé");
    }

    /**
     * Convertit un Document MongoDB en objet Product.
     */
    private Product documentToProduct(Document doc) {
        Product product = new Product();
        if (doc.getObjectId("_id") != null) {
            product.setId(doc.getObjectId("_id"));
        }
        product.setNom(doc.getString("nom"));
        product.setDescription(doc.getString("description"));
        product.setPrix(doc.getDouble("prix"));
        product.setQuantite(doc.getInteger("quantite"));
        product.setCategorie(doc.getString("categorie"));
        product.setImagePath(doc.getString("imagePath"));
        
        // Récupérer les features si présentes
        if (doc.get("imageFeatures") != null) {
            @SuppressWarnings("unchecked")
            List<Double> featuresList = (List<Double>) doc.get("imageFeatures");
            if (featuresList != null && !featuresList.isEmpty()) {
                float[] features = new float[featuresList.size()];
                for (int i = 0; i < featuresList.size(); i++) {
                    features[i] = featuresList.get(i).floatValue();
                }
                product.setImageFeatures(features);
            }
        }
        
        return product;
    }

    /**
     * Convertit un objet Product en Document MongoDB.
     */
    private Document productToDocument(Product product) {
        Document doc = new Document();
        if (product.getId() != null) {
            doc.append("_id", product.getId());
        }
        doc.append("nom", product.getNom())
           .append("description", product.getDescription())
           .append("prix", product.getPrix())
           .append("quantite", product.getQuantite())
           .append("categorie", product.getCategorie())
           .append("imagePath", product.getImagePath());
        
        // Ajouter les features si présentes
        if (product.getImageFeatures() != null) {
            List<Double> featuresList = new ArrayList<>();
            for (float f : product.getImageFeatures()) {
                featuresList.add((double) f);
            }
            doc.append("imageFeatures", featuresList);
        }
        
        return doc;
    }

    /**
     * Crée un nouveau produit dans la base de données.
     * @param product Le produit à créer
     * @return Le produit créé avec son ID généré
     */
    public Product create(Product product) {
        try {
            Document doc = productToDocument(product);
            collection.insertOne(doc);
            product.setId(doc.getObjectId("_id"));
            logger.info("Produit créé avec succès: {}", product.getNom());
            return product;
        } catch (Exception e) {
            logger.error("Erreur lors de la création du produit", e);
            throw new RuntimeException("Erreur lors de la création du produit", e);
        }
    }

    /**
     * Récupère tous les produits de la base de données.
     * @return Liste de tous les produits
     */
    public List<Product> findAll() {
        List<Product> products = new ArrayList<>();
        try {
            for (Document doc : collection.find()) {
                products.add(documentToProduct(doc));
            }
            logger.info("{} produits récupérés", products.size());
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération des produits", e);
            throw new RuntimeException("Erreur lors de la récupération des produits", e);
        }
        return products;
    }

    /**
     * Récupère un produit par son ID.
     * @param id L'ID du produit
     * @return Le produit trouvé ou null
     */
    public Product findById(ObjectId id) {
        try {
            Document doc = collection.find(Filters.eq("_id", id)).first();
            if (doc != null) {
                return documentToProduct(doc);
            }
            return null;
        } catch (Exception e) {
            logger.error("Erreur lors de la recherche du produit par ID", e);
            throw new RuntimeException("Erreur lors de la recherche du produit", e);
        }
    }

    /**
     * Met à jour un produit existant.
     * @param product Le produit avec les nouvelles valeurs
     * @return true si la mise à jour a réussi, false sinon
     */
    public boolean update(Product product) {
        try {
            Document doc = productToDocument(product);
            doc.remove("_id"); // Ne pas mettre à jour l'ID
            collection.updateOne(
                Filters.eq("_id", product.getId()),
                Updates.combine(
                    Updates.set("nom", product.getNom()),
                    Updates.set("description", product.getDescription()),
                    Updates.set("prix", product.getPrix()),
                    Updates.set("quantite", product.getQuantite()),
                    Updates.set("categorie", product.getCategorie()),
                    Updates.set("imagePath", product.getImagePath())
                )
            );
            
            // Mettre à jour les features si présentes
            if (product.getImageFeatures() != null) {
                List<Double> featuresList = new ArrayList<>();
                for (float f : product.getImageFeatures()) {
                    featuresList.add((double) f);
                }
                collection.updateOne(
                    Filters.eq("_id", product.getId()),
                    Updates.set("imageFeatures", featuresList)
                );
            }
            logger.info("Produit mis à jour avec succès: {}", product.getNom());
            return true;
        } catch (Exception e) {
            logger.error("Erreur lors de la mise à jour du produit", e);
            throw new RuntimeException("Erreur lors de la mise à jour du produit", e);
        }
    }

    /**
     * Supprime un produit par son ID.
     * @param id L'ID du produit à supprimer
     * @return true si la suppression a réussi, false sinon
     */
    public boolean delete(ObjectId id) {
        try {
            collection.deleteOne(Filters.eq("_id", id));
            logger.info("Produit supprimé avec succès: {}", id);
            return true;
        } catch (Exception e) {
            logger.error("Erreur lors de la suppression du produit", e);
            throw new RuntimeException("Erreur lors de la suppression du produit", e);
        }
    }

    /**
     * Recherche des produits par nom (recherche partielle insensible à la casse).
     * @param nom Le nom ou partie du nom à rechercher
     * @return Liste des produits correspondants
     */
    public List<Product> searchByNom(String nom) {
        List<Product> products = new ArrayList<>();
        try {
            Pattern pattern = Pattern.compile(nom, Pattern.CASE_INSENSITIVE);
            for (Document doc : collection.find(Filters.regex("nom", pattern))) {
                products.add(documentToProduct(doc));
            }
            logger.info("{} produits trouvés pour la recherche: {}", products.size(), nom);
        } catch (Exception e) {
            logger.error("Erreur lors de la recherche par nom", e);
            throw new RuntimeException("Erreur lors de la recherche par nom", e);
        }
        return products;
    }

    /**
     * Recherche des produits par catégorie (recherche partielle insensible à la casse).
     * @param categorie La catégorie ou partie de catégorie à rechercher
     * @return Liste des produits correspondants
     */
    public List<Product> searchByCategorie(String categorie) {
        List<Product> products = new ArrayList<>();
        try {
            Pattern pattern = Pattern.compile(categorie, Pattern.CASE_INSENSITIVE);
            for (Document doc : collection.find(Filters.regex("categorie", pattern))) {
                products.add(documentToProduct(doc));
            }
            logger.info("{} produits trouvés pour la catégorie: {}", products.size(), categorie);
        } catch (Exception e) {
            logger.error("Erreur lors de la recherche par catégorie", e);
            throw new RuntimeException("Erreur lors de la recherche par catégorie", e);
        }
        return products;
    }

    /**
     * Recherche des produits par nom ou catégorie.
     * @param searchTerm Le terme de recherche
     * @return Liste des produits correspondants
     */
    public List<Product> searchByNomOrCategorie(String searchTerm) {
        List<Product> products = new ArrayList<>();
        try {
            Pattern pattern = Pattern.compile(searchTerm, Pattern.CASE_INSENSITIVE);
            for (Document doc : collection.find(
                Filters.or(
                    Filters.regex("nom", pattern),
                    Filters.regex("categorie", pattern)
                )
            )) {
                products.add(documentToProduct(doc));
            }
            logger.info("{} produits trouvés pour la recherche: {}", products.size(), searchTerm);
        } catch (Exception e) {
            logger.error("Erreur lors de la recherche", e);
            throw new RuntimeException("Erreur lors de la recherche", e);
        }
        return products;
    }
}

