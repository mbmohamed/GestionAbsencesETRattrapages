#!/bin/bash

echo " Démarrage de la suite de tests AbsenceManagement..."

# 1. Nettoyer et Lancer les tests
echo " Exécution de 'mvn clean test'..."
echo " Exécution des tests d'intégration API (MockMvc)..."
mvn clean test -Dnet.bytebuddy.experimental=true

if [ $? -eq 0 ]; then
    echo " Tous les tests ont réussi:NIIIIIICCCEEEE !!!!!!!"
else
    echo " Certains tests ont échoué. Vérifiez les logs ci-dessus."
fi

# 2. Générer le rapport JaCoCo
echo "Génération du rapport de couverture JaCoCo..."
mvn jacoco:report

# 3. Afficher l'emplacement du rapport
REPORT_PATH="$(pwd)/target/site/jacoco/index.html"
echo "--------------------------------------------------"
echo " Rapport disponible ici : $REPORT_PATH"
echo "--------------------------------------------------"

# 4. Tentative d'ouverture (Linux)
if command -v chromium-browser &> /dev/null; then
    chromium-browser "$REPORT_PATH" &
elif command -v xdg-open &> /dev/null; then
    xdg-open "$REPORT_PATH"
else
    echo " Copiez le chemin ci-dessus dans votre navigateur pour voir le rapport."
fi
