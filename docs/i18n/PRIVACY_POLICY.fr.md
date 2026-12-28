# Politique de confidentialité — InkMatrix

**Date d'entrée en vigueur :** 27 décembre 2026  
**Éditeur :** Northfield Software LTD, 89 Queens Head Road, Birmingham, Royaume-Uni  
**Contact :** maanindersinghsidhu@gmail.com  
**Version en ligne :** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ink-matrix

## 1. Hors ligne par défaut & Zéro suivi
InkMatrix fonctionne 100 % hors ligne par défaut pour les devis de tailles, le calcul sérigraphie/broderie et les exports CSV/fiches d'atelier. Nous n'affichons **aucune publicité** et n'incluons **aucun SDK publicitaire ni traceur comportemental**.

## 2. Stockage local
Vos devis, tarifs de textiles vierges, postes Pantone et taux horaires sont stockés localement via Android Room et DataStore Preferences.

## 3. Synchronisation Cloud optionnelle
Si vous choisissez de vous connecter avec Google dans les Paramètres, InkMatrix utilise Google Credential Manager, un locataire Firebase Auth isolé (`ink-matrix-bkdes`) et une base Cloud Firestore dédiée (`ink-matrix`) uniquement pour sauvegarder vos propres devis sous `/users/{uid}/`.

## 4. Analyse IA des maquettes (Gemini 2.5 Flash)
Lorsque vous sélectionnez une maquette pour analyse IA, l'image est transmise à Firebase AI Logic (`gemini-2.5-flash`) uniquement pour estimer les séparations couleur et les points. Hors ligne, l'analyse heuristique locale s'exécute sur l'appareil sans transmission réseau.

## 5. Achats & Suppression des données
Les abonnements et licences à vie passent par Google Play Billing. Pour supprimer vos données locales, désinstallez l'application ou supprimez les devis enregistrés. Pour supprimer les données cloud, écrivez à `maanindersinghsidhu@gmail.com`.
