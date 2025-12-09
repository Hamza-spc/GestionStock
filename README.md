# Application de Gestion de Stock

Application Java avec interface graphique JavaFX pour la gestion de stock avec MongoDB et recherche intelligente par image.

## Fonctionnalités

- **CRUD complet** : Créer, Lire, Mettre à jour, Supprimer des produits
- **Recherche** : Recherche par nom ou catégorie
- **Recherche par image** : Recherche intelligente de produits similaires à partir d'une image
- **Interface moderne** : Interface graphique JavaFX intuitive et moderne

## Structure du Projet

```
GestionStock/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/gestionstock/
│   │   │       ├── App.java                    # Classe principale
│   │   │       ├── model/
│   │   │       │   └── Product.java            # Modèle de données
│   │   │       ├── dao/
│   │   │       │   ├── MongoConnection.java   # Gestion connexion MongoDB
│   │   │       │   └── ProductDAO.java         # Accès aux données
│   │   │       ├── service/
│   │   │       │   ├── ProductService.java     # Service métier
│   │   │       │   └── ImageSearchService.java # Service recherche IA
│   │   │       └── controller/
│   │   │           ├── MainController.java
│   │   │           ├── ProductFormController.java
│   │   │           └── ImageSearchResultsController.java
│   │   └── resources/
│   │       └── com/gestionstock/view/
│   │           ├── main.fxml
│   │           ├── product-form.fxml
│   │           └── image-search-results.fxml
│   └── test/
└── pom.xml
```

## Prérequis

- **Java 17** ou supérieur
- **Maven 3.6+**
- **MongoDB** installé et en cours d'exécution sur `localhost:27017`
- **macOS M1** (compatible avec les dépendances)

## Installation

1. **Cloner ou télécharger le projet**

2. **Vérifier que MongoDB est démarré** :
   ```bash
   # Sur macOS avec Homebrew
   brew services start mongodb-community
   
   # Ou démarrer manuellement
   mongod --config /usr/local/etc/mongod.conf
   ```

3. **Compiler le projet** :
   ```bash
   mvn clean compile
   ```

## Exécution

### Avec Maven (recommandé) :
```bash
mvn javafx:run
```

### Avec Java directement :
```bash
mvn clean package
java --module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml -cp target/gestion-stock-1.0-SNAPSHOT.jar com.gestionstock.App
```

## Configuration MongoDB

L'application se connecte par défaut à :
- **URL** : `mongodb://localhost:27017/`
- **Base de données** : `gestion_stock`
- **Collection** : `products`

Pour modifier la connexion, éditez la classe `MongoConnection.java`.

## Utilisation

### Ajouter un produit
1. Cliquez sur le bouton **"Ajouter"**
2. Remplissez le formulaire (nom et catégorie sont obligatoires)
3. Optionnellement, sélectionnez une image
4. Cliquez sur **"Enregistrer"**

### Modifier un produit
1. Sélectionnez un produit dans le tableau
2. Cliquez sur **"Modifier"**
3. Modifiez les champs souhaités
4. Cliquez sur **"Enregistrer"**

### Supprimer un produit
1. Sélectionnez un produit dans le tableau
2. Cliquez sur **"Supprimer"**
3. Confirmez la suppression

### Recherche par nom ou catégorie
1. Entrez un terme de recherche dans le champ de recherche
2. Cliquez sur **"Rechercher"** ou appuyez sur Entrée

### Recherche par image (IA)
1. Cliquez sur **"Recherche par Image"**
2. Sélectionnez une image (JPG, PNG, GIF, BMP)
3. L'application extrait automatiquement les features de l'image avec OpenCV
4. Compare ces features avec celles des produits en base
5. Affiche les produits les plus similaires triés par score de similarité

**Fonctionnement IA** :
- Utilise OpenCV pour extraire des features visuelles (histogrammes de couleurs, textures, gradients)
- Stocke automatiquement les features lors de l'ajout/modification d'un produit avec image
- Compare les features avec la similarité cosinus
- Retourne les produits avec un score de similarité ≥ 0.3

## Architecture

L'application suit une architecture en couches :

- **Modèle** : Classes de données (`Product`)
- **DAO** : Accès aux données MongoDB (`ProductDAO`, `MongoConnection`)
- **Service** : Logique métier (`ProductService`, `ImageSearchService`)
- **Controller** : Gestion de l'interface utilisateur
- **View** : Fichiers FXML pour l'interface graphique

## Dépendances Principales

- **JavaFX 21** : Interface graphique moderne
- **MongoDB Driver 4.11.1** : Connexion et requêtes MongoDB
- **SLF4J** : Logging
- **JavaCV & OpenCV 4.8.1** : Traitement d'images et extraction de features IA

## Fonctionnalités IA Implémentées

✅ **Recherche intelligente par image** :
- Extraction automatique de features avec OpenCV
- Vecteur de 256 dimensions combinant :
  - Histogrammes de couleurs (RGB et HSV)
  - Statistiques de texture (gradients)
  - Statistiques par canal (moyenne, écart-type)
- Stockage des features dans MongoDB
- Comparaison par similarité cosinus
- Tri des résultats par score de similarité

## Améliorations Futures

- [ ] Intégration d'un modèle de deep learning (ONNX Runtime, TensorFlow Lite) pour des features plus précises
- [ ] Affichage du score de similarité dans les résultats
- [ ] Export/Import de données (CSV, JSON)
- [ ] Gestion des catégories avec liste déroulante
- [ ] Affichage des images dans le tableau
- [ ] Statistiques et rapports
- [ ] Authentification utilisateur
- [ ] Index MongoDB pour accélérer la recherche par features

## Dépannage

### Erreur de connexion MongoDB
- Vérifiez que MongoDB est démarré : `brew services list`
- Vérifiez la connexion : `mongosh`

### Erreur JavaFX
- Assurez-vous d'utiliser Java 17+
- Vérifiez que les modules JavaFX sont correctement configurés

### Problèmes de compilation
- Nettoyez le projet : `mvn clean`
- Vérifiez les dépendances : `mvn dependency:resolve`

## Licence

Ce projet est fourni à des fins éducatives.

## Auteur

Projet créé pour la gestion de stock avec JavaFX et MongoDB.

