package com.gestionstock.controller;

import com.gestionstock.model.Product;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.Label;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Contrôleur pour afficher les résultats de la recherche par image.
 */
public class ImageSearchResultsController {
    private static final Logger logger = LoggerFactory.getLogger(ImageSearchResultsController.class);
    
    private final ObservableList<Product> resultsList = FXCollections.observableArrayList();

    @FXML
    private TableView<Product> resultsTable;
    @FXML
    private TableColumn<Product, String> imageColumn;
    @FXML
    private TableColumn<Product, String> idColumn;
    @FXML
    private TableColumn<Product, String> nomColumn;
    @FXML
    private TableColumn<Product, String> descriptionColumn;
    @FXML
    private TableColumn<Product, Double> prixColumn;
    @FXML
    private TableColumn<Product, Integer> quantiteColumn;
    @FXML
    private TableColumn<Product, String> categorieColumn;
    @FXML
    private Label imageNameLabel;
    @FXML
    private Label resultsCountLabel;

    /**
     * Initialise le contrôleur.
     */
    @FXML
    private void initialize() {
        // Configuration de la colonne image
        imageColumn.setCellValueFactory(new PropertyValueFactory<>("imagePath"));
        imageColumn.setCellFactory(column -> new ImageTableCell());
        
        // Configuration des colonnes
        idColumn.setCellValueFactory(cellData -> {
            org.bson.types.ObjectId id = cellData.getValue().getId();
            return new javafx.beans.property.SimpleStringProperty(id != null ? id.toString() : "");
        });
        nomColumn.setCellValueFactory(new PropertyValueFactory<>("nom"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        prixColumn.setCellValueFactory(new PropertyValueFactory<>("prix"));
        quantiteColumn.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        categorieColumn.setCellValueFactory(new PropertyValueFactory<>("categorie"));

        resultsTable.setItems(resultsList);
    }

    /**
     * Définit les produits à afficher.
     */
    public void setProducts(List<Product> products) {
        resultsList.clear();
        resultsList.addAll(products);
        resultsCountLabel.setText(products.size() + " produit(s) trouvé(s)");
        logger.info("Affichage de {} résultats de recherche", products.size());
    }

    /**
     * Définit le nom de l'image recherchée.
     */
    public void setImageName(String imageName) {
        imageNameLabel.setText("Image recherchée: " + imageName);
    }
}

