# Guide de Débogage : Recherche par Image

## Problème : Aucun résultat retourné

Si la recherche par image ne retourne aucun résultat, suivez ces étapes :

### 1. Vérifier que les produits ont des features

**Problème le plus courant** : Les produits ont été créés avant l'implémentation de l'IA, ou les features n'ont pas été extraites.

**Solution** :
1. Cliquez sur le bouton **"Extraire Features"** dans l'interface principale
2. Cette opération va extraire les features pour tous les produits qui ont une image mais pas de features
3. Attendez la fin de l'opération (peut prendre quelques minutes selon le nombre de produits)

### 2. Vérifier les logs

Les logs contiennent des informations détaillées :

```bash
# Vérifier les logs de l'application
# Les logs montrent :
# - Combien de produits ont des features
# - Les scores de similarité calculés
# - Les produits ajoutés/rejetés
```

**Messages importants à chercher** :
- `"X produits avec features trouvés"` - Doit être > 0
- `"Features extraites avec succès"` - Confirme que l'extraction fonctionne
- `"Produit 'X' ajouté avec similarité: Y"` - Montre les résultats trouvés

### 3. Vérifier que les images existent

**Problème** : Le chemin de l'image est incorrect ou le fichier a été déplacé.

**Solution** :
1. Vérifiez que le chemin `imagePath` dans MongoDB pointe vers un fichier existant
2. Utilisez des chemins absolus plutôt que relatifs
3. Vérifiez les permissions d'accès aux fichiers

### 4. Ajuster le seuil de similarité

Le seuil actuel est **0.1** (très permissif). Si vous voulez être encore plus permissif :

**Fichier** : `ImageSearchService.java`
```java
private static final double SIMILARITY_THRESHOLD = 0.05; // Encore plus permissif
```

### 5. Vérifier l'extraction des features

**Test manuel** :
```java
ImageFeatureExtractor extractor = new ImageFeatureExtractor();
File image = new File("/chemin/vers/image.jpg");
float[] features = extractor.extractFeatures(image);
System.out.println("Features extraites: " + features.length + " dimensions");
```

### 6. Vérifier MongoDB

**Vérifier que les features sont stockées** :
```javascript
// Dans MongoDB shell (mongosh)
use gestion_stock
db.products.find({}, {nom: 1, imagePath: 1, imageFeatures: 1}).limit(5)
```

**Vérifier qu'un produit a des features** :
```javascript
db.products.findOne({imageFeatures: {$exists: true, $ne: []}})
```

### 7. Problèmes courants et solutions

| Problème | Cause | Solution |
|----------|-------|----------|
| Aucun produit avec features | Features non extraites | Cliquer sur "Extraire Features" |
| Features vides (tableau vide) | Erreur lors de l'extraction | Vérifier les logs, réessayer |
| Similarité toujours 0 | Features mal calculées | Vérifier l'extraction OpenCV |
| Images non trouvées | Chemin incorrect | Vérifier les chemins dans MongoDB |

### 8. Commandes utiles

**Extraire les features pour un produit spécifique** (dans le code) :
```java
FeatureExtractionHelper helper = new FeatureExtractionHelper();
helper.extractFeaturesForProduct(productId);
```

**Vérifier les features d'un produit** :
```java
Product product = productDAO.findById(id);
if (product.getImageFeatures() != null) {
    System.out.println("Features: " + product.getImageFeatures().length + " dimensions");
} else {
    System.out.println("Pas de features");
}
```

### 9. Améliorer les résultats

Si les résultats ne sont pas satisfaisants :

1. **Utiliser des images plus similaires** - L'algorithme fonctionne mieux avec des images vraiment similaires
2. **Vérifier la qualité des images** - Images floues ou de mauvaise qualité donnent de mauvais résultats
3. **Ajuster le seuil** - Réduire encore plus le seuil si nécessaire
4. **Vérifier les formats** - JPG, PNG, GIF, BMP sont supportés

### 10. Logs détaillés

Pour activer les logs détaillés, modifiez `logback.xml` ou utilisez :
```java
Logger logger = LoggerFactory.getLogger(ImageSearchService.class);
logger.setLevel(Level.DEBUG);
```

## Résumé des actions

1. ✅ **Cliquer sur "Extraire Features"** pour les produits existants
2. ✅ **Vérifier les logs** pour voir ce qui se passe
3. ✅ **Vérifier MongoDB** que les features sont stockées
4. ✅ **Tester avec des images vraiment similaires**
5. ✅ **Ajuster le seuil** si nécessaire

