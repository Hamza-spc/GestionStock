package com.gestionstock.controller;

import com.gestionstock.model.Product;
import com.gestionstock.service.ProductService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;

/**
 * Contrôleur pour le formulaire d'ajout/modification de produit.
 */
public class ProductFormController {
    private static final Logger logger = LoggerFactory.getLogger(ProductFormController.class);
    
    private final ProductService productService = new ProductService();
    private Product product;
    private MainController mainController;

    @FXML
    private TextField nomField;
    @FXML
    private TextField descriptionField;
    @FXML
    private TextField prixField;
    @FXML
    private TextField quantiteField;
    @FXML
    private TextField categorieField;
    @FXML
    private TextField imagePathField;
    @FXML
    private javafx.scene.control.Button saveButton;
    @FXML
    private javafx.scene.control.Button cancelButton;
    @FXML
    private javafx.scene.control.Button browseImageButton;

    /**
     * Initialise le formulaire.
     */
    @FXML
    private void initialize() {
        browseImageButton.setOnAction(e -> browseImage());
        saveButton.setOnAction(e -> saveProduct());
        cancelButton.setOnAction(e -> closeWindow());
    }

    /**
     * Configure le formulaire avec un produit existant (pour modification).
     */
    public void setProduct(Product product) {
        this.product = product;
        if (product != null) {
            // Mode modification
            nomField.setText(product.getNom());
            descriptionField.setText(product.getDescription());
            prixField.setText(product.getPrix() != null ? product.getPrix().toString() : "");
            quantiteField.setText(product.getQuantite() != null ? product.getQuantite().toString() : "");
            categorieField.setText(product.getCategorie());
            imagePathField.setText(product.getImagePath() != null ? product.getImagePath() : "");
        }
    }

    /**
     * Définit le contrôleur principal pour pouvoir rafraîchir la liste.
     */
    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    /**
     * Ouvre un sélecteur de fichier pour choisir une image.
     */
    private void browseImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Sélectionner une image");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Images", "*.jpg", "*.jpeg", "*.png", "*.gif")
        );

        File selectedFile = fileChooser.showOpenDialog(browseImageButton.getScene().getWindow());
        if (selectedFile != null) {
            imagePathField.setText(selectedFile.getAbsolutePath());
        }
    }

    /**
     * Sauvegarde le produit (création ou modification).
     */
    private void saveProduct() {
        try {
            // Validation des champs
            if (nomField.getText().trim().isEmpty()) {
                showAlert("Erreur de validation", "Le nom est requis", Alert.AlertType.ERROR);
                return;
            }
            if (categorieField.getText().trim().isEmpty()) {
                showAlert("Erreur de validation", "La catégorie est requise", Alert.AlertType.ERROR);
                return;
            }

            Double prix = null;
            try {
                if (!prixField.getText().trim().isEmpty()) {
                    prix = Double.parseDouble(prixField.getText().trim());
                    if (prix < 0) {
                        showAlert("Erreur de validation", "Le prix doit être positif", Alert.AlertType.ERROR);
                        return;
                    }
                }
            } catch (NumberFormatException e) {
                showAlert("Erreur de validation", "Le prix doit être un nombre valide", Alert.AlertType.ERROR);
                return;
            }

            Integer quantite = null;
            try {
                if (!quantiteField.getText().trim().isEmpty()) {
                    quantite = Integer.parseInt(quantiteField.getText().trim());
                    if (quantite < 0) {
                        showAlert("Erreur de validation", "La quantité doit être positive", Alert.AlertType.ERROR);
                        return;
                    }
                }
            } catch (NumberFormatException e) {
                showAlert("Erreur de validation", "La quantité doit être un nombre entier valide", Alert.AlertType.ERROR);
                return;
            }

            // Création ou mise à jour du produit
            if (product == null) {
                // Mode création
                product = new Product();
            }

            product.setNom(nomField.getText().trim());
            product.setDescription(descriptionField.getText().trim());
            product.setPrix(prix);
            product.setQuantite(quantite);
            product.setCategorie(categorieField.getText().trim());
            product.setImagePath(imagePathField.getText().trim());

            if (product.getId() == null) {
                // Création
                productService.createProduct(product);
                logger.info("Produit créé: {}", product.getNom());
            } else {
                // Modification
                productService.updateProduct(product);
                logger.info("Produit modifié: {}", product.getNom());
            }

            // Rafraîchir la liste dans le contrôleur principal
            if (mainController != null) {
                mainController.refreshProducts();
            }

            closeWindow();
        } catch (Exception e) {
            logger.error("Erreur lors de la sauvegarde", e);
            showAlert("Erreur", "Erreur lors de la sauvegarde: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Ferme la fenêtre du formulaire.
     */
    private void closeWindow() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }

    /**
     * Affiche une alerte.
     */
    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

