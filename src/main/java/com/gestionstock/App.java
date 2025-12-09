package com.gestionstock;

import com.gestionstock.controller.MainController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Classe principale de l'application de gestion de stock.
 */
public class App extends Application {
    private static final Logger logger = LoggerFactory.getLogger(App.class);

    @Override
    public void start(Stage stage) throws IOException {
        logger.info("Démarrage de l'application");
        
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/com/gestionstock/view/main.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1200, 700);
        
        // Charger les styles CSS
        try {
            scene.getStylesheets().add(getClass().getResource("/com/gestionstock/view/styles.css").toExternalForm());
        } catch (Exception e) {
            logger.warn("Impossible de charger le fichier CSS", e);
        }
        
        stage.setTitle("Gestion de Stock");
        stage.setScene(scene);
        stage.setMinWidth(1000);
        stage.setMinHeight(600);
        stage.show();
        
        // Initialiser le contrôleur
        MainController controller = fxmlLoader.getController();
        controller.initialize();
        
        // Fermer la connexion MongoDB à la fermeture de l'application
        stage.setOnCloseRequest(e -> {
            logger.info("Fermeture de l'application");
            com.gestionstock.dao.MongoConnection.getInstance().close();
        });
    }

    public static void main(String[] args) {
        launch();
    }
}

