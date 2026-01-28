#!/bin/bash

ARCHIVE_FILE="/app/model.tar.gz"
EXTRACT_DIR="/app/universal-sentence-encoder-4-java"
DOWNLOAD_URL="https://www.kaggle.com/api/v1/models/google/universal-sentence-encoder/tensorFlow2/universal-sentence-encoder/2/download"

# Vérifiez si le dossier extrait existe déjà et s'il n'est pas vide
if [ ! -d "$EXTRACT_DIR" ] || [ -z "$(ls -A "$EXTRACT_DIR")" ]; then
    echo "Le dossier $EXTRACT_DIR n'existe pas ou est vide. Téléchargement et extraction du fichier..."

    mkdir -p "$EXTRACT_DIR"
    wget -O "$ARCHIVE_FILE" "$DOWNLOAD_URL"
    tar -xf "$ARCHIVE_FILE" -C "$EXTRACT_DIR"
    # Supprimez le fichier zip après extraction
    rm "$ARCHIVE_FILE"

    echo "Extraction terminée."
else
    echo "Le dossier $EXTRACT_DIR existe déjà et n'est pas vide. Pas besoin de télécharger ou extraire."
fi

# Exécutez la commande Java originale
exec java -Xmx64g -Dspring.profiles.active=dev -jar -Dserver.port=8081 /app/com3t/com3t.jar
