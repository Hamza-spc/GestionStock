#!/bin/bash

# Script de lancement de l'application Gestion de Stock
# Usage: ./run.sh

echo "Compilation du projet..."
mvn clean compile

if [ $? -eq 0 ]; then
    echo "Lancement de l'application..."
    mvn javafx:run
else
    echo "Erreur lors de la compilation. Vérifiez que MongoDB est démarré."
    exit 1
fi

