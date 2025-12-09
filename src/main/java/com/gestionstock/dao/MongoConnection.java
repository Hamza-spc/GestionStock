package com.gestionstock.dao;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Classe de gestion de la connexion MongoDB.
 * Implémente le pattern Singleton pour garantir une seule instance de connexion.
 */
public class MongoConnection {
    private static final Logger logger = LoggerFactory.getLogger(MongoConnection.class);
    private static MongoConnection instance;
    private MongoClient mongoClient;
    private MongoDatabase database;
    private static final String CONNECTION_STRING = "mongodb://localhost:27017/";
    private static final String DATABASE_NAME = "gestion_stock";

    /**
     * Constructeur privé pour le pattern Singleton.
     */
    private MongoConnection() {
        try {
            mongoClient = MongoClients.create(CONNECTION_STRING);
            database = mongoClient.getDatabase(DATABASE_NAME);
            logger.info("Connexion MongoDB établie avec succès");
        } catch (Exception e) {
            logger.error("Erreur lors de la connexion à MongoDB", e);
            throw new RuntimeException("Impossible de se connecter à MongoDB", e);
        }
    }

    /**
     * Obtient l'instance unique de MongoConnection.
     * @return L'instance MongoConnection
     */
    public static synchronized MongoConnection getInstance() {
        if (instance == null) {
            instance = new MongoConnection();
        }
        return instance;
    }

    /**
     * Obtient la base de données MongoDB.
     * @return L'objet MongoDatabase
     */
    public MongoDatabase getDatabase() {
        return database;
    }

    /**
     * Ferme la connexion MongoDB.
     */
    public void close() {
        if (mongoClient != null) {
            mongoClient.close();
            logger.info("Connexion MongoDB fermée");
        }
    }
}

