# Politique de Confidentialité — SoftMix

**Date d'entrée en vigueur :** 27 décembre 2026  
**Développeur :** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contact du Support :** maanindersinghsidhu@gmail.com  
**URL de la politique en ligne :** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#soft-mix

## 1. Fonctionnement Local
SoftMix (`com.northfield.softmix`) est conçu pour fonctionner hors-ligne sur votre appareil Android. Tous les préréglages d'équipements, devis, configurations de coûts et historiques sont stockés localement dans une base de données Room SQLite et des préférences DataStore.

## 2. Permissions
SoftMix demande **zéro permission sensible en cours d'exécution** (pas de caméra, localisation, contacts ou stockage). Lorsque vous choisissez d'analyser la photo d'une tache, SoftMix utilise le sélecteur de photos du système Android, n'accordant qu'un accès temporaire et unique à l'image sélectionnée.

## 3. Synchronisation Cloud et Fonctionnalités IA (Pro)
- **Connexion Google et Synchronisation :** Strictement optionnelle. Si activée, vos préréglages et devis sont stockés dans une base de données Cloud Firestore (`soft-mix`) sécurisée liée à votre identifiant utilisateur (`uid`).
- **Firebase AI Logic :** Lorsque vous soumettez la photo d'une propriété pour inspection en ligne, l'image est transmise de manière sécurisée à Google Firebase AI Logic (`gemini-2.5-flash`) uniquement pour retourner les recommandations de sécurité et de SH %.
- **Google Play Billing :** Les abonnements et déblocages à vie sont traités exclusivement par Google Play Billing ; Northfield Software LTD ne reçoit ni ne stocke jamais vos coordonnées bancaires.

## 4. Suppression et Exportation des Données
Vous pouvez exporter vos données sous forme de CSV ou JSON à tout moment, supprimer des enregistrements locaux ou demander la suppression complète du compte en envoyant un e-mail à `maanindersinghsidhu@gmail.com`.
