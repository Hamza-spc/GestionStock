package com.gestionstock.controller;

import com.gestionstock.model.Product;
import com.gestionstock.service.ImageSearchService;
import com.gestionstock.service.ProductService;
import javafx.animation.PauseTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.List;

/**
 * Contrôleur principal de l'application.
 * Gère l'affichage de la liste des produits et les actions principales.
 */
public class MainController {
    private static final Logger logger = LoggerFactory.getLogger(MainController.class);

    private final ProductService productService = new ProductService();
    private final ImageSearchService imageSearchService = new ImageSearchService();
    private final ObservableList<Product> productList = FXCollections.observableArrayList();
    private PauseTransition searchPauseTransition;

    @FXML
    private TableView<Product> productsTable;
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
    private TextField searchField;
    @FXML
    private Button searchButton;
    @FXML
    private Button addButton;
    @FXML
    private Button editButton;
    @FXML
    private Button deleteButton;
    @FXML
    private Button imageSearchButton;
    @FXML
    private Label statusLabel;

    /**
     * Initialise le contrôleur et charge les données.
     */
    public void initialize() {
        logger.info("Initialisation du contrôleur principal");

        // Configuration de la colonne image
        imageColumn.setCellValueFactory(new PropertyValueFactory<>("imagePath"));
        imageColumn.setCellFactory(column -> new ImageTableCell());

        // Configuration des colonnes du tableau
        idColumn.setCellValueFactory(cellData -> {
            ObjectId id = cellData.getValue().getId();
            return new javafx.beans.property.SimpleStringProperty(id != null ? id.toString() : "");
        });
        nomColumn.setCellValueFactory(new PropertyValueFactory<>("nom"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        prixColumn.setCellValueFactory(new PropertyValueFactory<>("prix"));
        quantiteColumn.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        quantiteColumn.setCellFactory(column -> {
            QuantityCell cell = new QuantityCell();
            cell.setMainController(this);
            return cell;
        });
        categorieColumn.setCellValueFactory(new PropertyValueFactory<>("categorie"));

        // Configuration du tableau
        productsTable.setItems(productList);
        productsTable.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        // Configuration des boutons
        setupButtons();

        // Charger les produits
        loadProducts();

        // Recherche en temps réel (live) avec debounce pour éviter trop de recherches
        searchPauseTransition = new PauseTransition(Duration.millis(300)); // Délai de 300ms
        searchPauseTransition.setOnFinished(e -> searchProducts());

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            // Annuler la recherche précédente si l'utilisateur continue à taper
            searchPauseTransition.stop();
            // Relancer le délai
            searchPauseTransition.playFromStart();
        });

        // Recherche au clic sur le bouton (optionnel, pour compatibilité)
        searchButton.setOnAction(e -> {
            searchPauseTransition.stop();
            searchProducts();
        });

        // Recherche à l'appui sur Entrée dans le champ de recherche (optionnel)
        searchField.setOnAction(e -> {
            searchPauseTransition.stop();
            searchProducts();
        });
    }

    /**
     * Configure les actions des boutons.
     */
    private void setupButtons() {
        addButton.setOnAction(e -> showProductForm(null));
        editButton.setOnAction(e -> {
            Product selected = productsTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showProductForm(selected);
            } else {
                showAlert("Aucun produit sélectionné", "Veuillez sélectionner un produit à modifier.",
                        Alert.AlertType.WARNING);
            }
        });
        deleteButton.setOnAction(e -> {
            Product selected = productsTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                deleteProduct(selected);
            } else {
                showAlert("Aucun produit sélectionné", "Veuillez sélectionner un produit à supprimer.",
                        Alert.AlertType.WARNING);
            }
        });
        imageSearchButton.setOnAction(e -> showImageSearchDialog());
    }

    /**
     * Charge tous les produits dans le tableau.
     */
    private void loadProducts() {
        try {
            List<Product> products = productService.getAllProducts();
            productList.clear();
            productList.addAll(products);
            updateStatus("Produits chargés: " + products.size());
            logger.info("{} produits chargés", products.size());
        } catch (Exception e) {
            logger.error("Erreur lors du chargement des produits", e);
            showAlert("Erreur", "Erreur lors du chargement des produits: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Recherche des produits par nom ou catégorie.
     */
    private void searchProducts() {
        String searchTerm = searchField.getText().trim();
        try {
            List<Product> products = productService.searchProducts(searchTerm);
            productList.clear();
            productList.addAll(products);
            updateStatus("Recherche: " + products.size() + " produit(s) trouvé(s)");
            logger.info("Recherche effectuée: {} résultats", products.size());
        } catch (Exception e) {
            logger.error("Erreur lors de la recherche", e);
            showAlert("Erreur", "Erreur lors de la recherche: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Affiche le formulaire d'ajout/modification de produit.
     */
    private void showProductForm(Product product) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gestionstock/view/product-form.fxml"));
            Scene scene = new Scene(loader.load(), 600, 500);
            Stage stage = new Stage();
            stage.setTitle(product == null ? "Nouveau Produit" : "Modifier Produit");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);

            ProductFormController controller = loader.getController();
            controller.setProduct(product);
            controller.setMainController(this);

            stage.showAndWait();
        } catch (Exception e) {
            logger.error("Erreur lors de l'ouverture du formulaire", e);
            showAlert("Erreur", "Erreur lors de l'ouverture du formulaire: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Supprime un produit.
     */
    private void deleteProduct(Product product) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer le produit");
        alert.setContentText("Êtes-vous sûr de vouloir supprimer le produit \"" + product.getNom() + "\" ?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    productService.deleteProduct(product.getId());
                    loadProducts();
                    updateStatus("Produit supprimé avec succès");
                    logger.info("Produit supprimé: {}", product.getNom());
                } catch (Exception e) {
                    logger.error("Erreur lors de la suppression", e);
                    showAlert("Erreur", "Erreur lors de la suppression: " + e.getMessage(), Alert.AlertType.ERROR);
                }
            }
        });
    }

    /**
     * Affiche la boîte de dialogue de recherche par image.
     */
    private void showImageSearchDialog() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Sélectionner une image");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.jpg", "*.jpeg", "*.png", "*.gif"));

        File selectedFile = fileChooser.showOpenDialog(productsTable.getScene().getWindow());
        if (selectedFile != null) {
            try {
                List<Product> similarProducts = imageSearchService.searchSimilarProducts(selectedFile);
                if (similarProducts.isEmpty()) {
                    showAlert("Aucun résultat",
                            "Aucun produit similaire trouvé.\n\n" +
                                    "Vérifiez que :\n" +
                                    "• Des produits avec des images ont été ajoutés à la base\n" +
                                    "• Les images sont vraiment similaires\n" +
                                    "• Les features ont été extraites lors de l'ajout des produits\n\n" +
                                    "Consultez les logs pour plus de détails.",
                            Alert.AlertType.INFORMATION);
                } else {
                    showImageSearchResults(similarProducts, selectedFile.getName());
                }
            } catch (Exception e) {
                logger.error("Erreur lors de la recherche par image", e);
                showAlert("Erreur", "Erreur lors de la recherche par image: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    /**
     * Affiche les résultats de la recherche par image.
     */
    private void showImageSearchResults(List<Product> products, String imageName) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/gestionstock/view/image-search-results.fxml"));
            Scene scene = new Scene(loader.load(), 800, 600);
            Stage stage = new Stage();
            stage.setTitle("Résultats de recherche par image: " + imageName);
            stage.setScene(scene);

            ImageSearchResultsController controller = loader.getController();
            controller.setProducts(products);
            controller.setImageName(imageName);

            stage.show();
        } catch (Exception e) {
            logger.error("Erreur lors de l'affichage des résultats", e);
            showAlert("Erreur", "Erreur lors de l'affichage des résultats: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Met à jour le label de statut.
     */
    private void updateStatus(String message) {
        statusLabel.setText(message);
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

    /**
     * Méthode publique pour recharger les produits (appelée depuis
     * ProductFormController).
     */
    public void refreshProducts() {
        loadProducts();
    }
}
