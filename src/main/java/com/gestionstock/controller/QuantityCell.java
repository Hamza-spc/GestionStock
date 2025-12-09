package com.gestionstock.controller;

import com.gestionstock.model.Product;
import com.gestionstock.service.ProductService;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.layout.HBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Cellule personnalisée pour afficher et modifier la quantité avec des boutons + et -.
 */
public class QuantityCell extends TableCell<Product, Integer> {
    private static final Logger logger = LoggerFactory.getLogger(QuantityCell.class);
    private final HBox container = new HBox(5);
    private final Button decrementButton = new Button("-");
    private final Button incrementButton = new Button("+");
    private final Label quantityLabel = new Label();
    private final ProductService productService = new ProductService();
    private MainController mainController;

    public QuantityCell() {
        container.setAlignment(Pos.CENTER);
        container.setSpacing(5);
        
        // Configuration des boutons
        decrementButton.setStyle("-fx-background-color: #F44336; -fx-text-fill: white; -fx-min-width: 30px; -fx-max-width: 30px;");
        incrementButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-min-width: 30px; -fx-max-width: 30px;");
        
        quantityLabel.setMinWidth(40);
        quantityLabel.setAlignment(Pos.CENTER);
        
        // Actions des boutons
        decrementButton.setOnAction(e -> {
            Product product = getTableView().getItems().get(getIndex());
            if (product != null && product.getQuantite() != null && product.getQuantite() > 0) {
                updateQuantity(product, product.getQuantite() - 1);
            }
        });
        
        incrementButton.setOnAction(e -> {
            Product product = getTableView().getItems().get(getIndex());
            if (product != null) {
                int newQuantity = (product.getQuantite() != null ? product.getQuantite() : 0) + 1;
                updateQuantity(product, newQuantity);
            }
        });
        
        container.getChildren().addAll(decrementButton, quantityLabel, incrementButton);
    }

    /**
     * Met à jour la quantité d'un produit.
     */
    private void updateQuantity(Product product, int newQuantity) {
        try {
            product.setQuantite(newQuantity);
            productService.updateProduct(product);
            
            // Rafraîchir l'affichage
            updateItem(newQuantity, false);
            
            // Rafraîchir la liste dans le contrôleur principal si disponible
            if (mainController != null) {
                mainController.refreshProducts();
            }
            
            logger.info("Quantité mise à jour pour '{}': {}", product.getNom(), newQuantity);
        } catch (Exception e) {
            logger.error("Erreur lors de la mise à jour de la quantité", e);
        }
    }

    /**
     * Définit le contrôleur principal pour pouvoir rafraîchir la liste.
     */
    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    @Override
    protected void updateItem(Integer quantity, boolean empty) {
        super.updateItem(quantity, empty);

        if (empty || quantity == null) {
            setGraphic(null);
            setText(null);
        } else {
            quantityLabel.setText(String.valueOf(quantity));
            setGraphic(container);
            setText(null);
        }
    }
}

