package com.gestionstock.controller;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;

/**
 * Cellule personnalisée pour afficher des images dans un TableView.
 */
public class ImageTableCell extends TableCell<com.gestionstock.model.Product, String> {
    private static final Logger logger = LoggerFactory.getLogger(ImageTableCell.class);
    private static final int IMAGE_SIZE = 80; // Taille de l'image en pixels
    private final ImageView imageView = new ImageView();
    private final StackPane container = new StackPane();

    public ImageTableCell() {
        imageView.setFitWidth(IMAGE_SIZE);
        imageView.setFitHeight(IMAGE_SIZE);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        imageView.setCache(true);
        
        // Créer un placeholder pour les images manquantes
        Rectangle placeholder = new Rectangle(IMAGE_SIZE, IMAGE_SIZE);
        placeholder.setFill(Color.LIGHTGRAY);
        placeholder.setStroke(Color.GRAY);
        placeholder.setStrokeWidth(1);
        
        Label placeholderLabel = new Label("Pas d'image");
        placeholderLabel.setTextFill(Color.GRAY);
        placeholderLabel.setStyle("-fx-font-size: 10px;");
        
        container.getChildren().addAll(placeholder, placeholderLabel);
        container.setAlignment(Pos.CENTER);
    }

    @Override
    protected void updateItem(String imagePath, boolean empty) {
        super.updateItem(imagePath, empty);

        if (empty || imagePath == null || imagePath.trim().isEmpty()) {
            setGraphic(container);
            setText(null);
            setStyle("-fx-alignment: center; -fx-padding: 5px;");
        } else {
            try {
                File imageFile = new File(imagePath);
                if (imageFile.exists() && imageFile.isFile()) {
                    // Charger l'image depuis le fichier
                    Image image = new Image(imageFile.toURI().toString(), 
                                          IMAGE_SIZE, IMAGE_SIZE, 
                                          true, true, true);
                    
                    // Gérer les erreurs de chargement
                    image.errorProperty().addListener((observable, oldValue, newValue) -> {
                        if (newValue) {
                            logger.warn("Erreur lors du chargement de l'image: {}", imagePath);
                            setGraphic(container);
                        }
                    });
                    
                    // Attendre que l'image soit chargée
                    if (!image.isError()) {
                        imageView.setImage(image);
                        imageView.getStyleClass().add("image-view");
                        setGraphic(imageView);
                    } else {
                        setGraphic(container);
                    }
                    setText(null);
                    setStyle("-fx-alignment: center; -fx-padding: 5px;");
                } else {
                    logger.debug("Fichier image non trouvé: {}", imagePath);
                    setGraphic(container);
                    setText(null);
                    setStyle("-fx-alignment: center; -fx-padding: 5px;");
                }
            } catch (Exception e) {
                logger.error("Erreur lors du chargement de l'image: {}", imagePath, e);
                setGraphic(container);
                setText(null);
                setStyle("-fx-alignment: center; -fx-padding: 5px;");
            }
        }
    }
}

