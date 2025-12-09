package com.gestionstock.model;

import org.bson.types.ObjectId;

/**
 * Modèle représentant un produit dans le système de gestion de stock.
 */
public class Product {
    private ObjectId id;
    private String nom;
    private String description;
    private Double prix;
    private Integer quantite;
    private String categorie;
    private String imagePath; // Chemin vers l'image ou données encodées en base64
    private float[] imageFeatures; // Features extraites de l'image pour la recherche IA

    // Constructeur par défaut
    public Product() {
    }

    // Constructeur avec tous les champs
    public Product(String nom, String description, Double prix, Integer quantite, String categorie, String imagePath) {
        this.nom = nom;
        this.description = description;
        this.prix = prix;
        this.quantite = quantite;
        this.categorie = categorie;
        this.imagePath = imagePath;
    }

    // Getters et Setters
    public ObjectId getId() {
        return id;
    }

    public void setId(ObjectId id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getPrix() {
        return prix;
    }

    public void setPrix(Double prix) {
        this.prix = prix;
    }

    public Integer getQuantite() {
        return quantite;
    }

    public void setQuantite(Integer quantite) {
        this.quantite = quantite;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public float[] getImageFeatures() {
        return imageFeatures;
    }

    public void setImageFeatures(float[] imageFeatures) {
        this.imageFeatures = imageFeatures;
    }

    @Override
    public String toString() {
        return "Product{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", description='" + description + '\'' +
                ", prix=" + prix +
                ", quantite=" + quantite +
                ", categorie='" + categorie + '\'' +
                ", imagePath='" + imagePath + '\'' +
                '}';
    }
}

