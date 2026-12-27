# SoftMix — Application de Proportion et Devis de Lavage sous Pression

**SoftMix** (`com.northfield.softmix`) est un instrument de terrain à fort contraste et lisible en plein soleil, conçu spécifiquement pour les professionnels du lavage sous pression et du soft-wash. Dosez des concentrations exactes d'hypochlorite de sodium (SH %) et créez des devis pour allées, toitures et bardages en quelques secondes et hors-ligne.

## Capacités Principales
- **Cadran Proportioner à Double Anneau (`0–5`) :** Cadran Compose interactif avec crans haptiques simulant les vannes SH, eau et surfactant, recettes de réservoirs et rapports d'injecteurs downstream (`10:1`, `15:1`, `20:1`).
- **Préréglages de Sécurité des Surfaces :** Plages de SH et utilisation de gallons pour le vinyle, stuc/EIFS, toitures en bardeaux, béton, terrasses en bois et maçonnerie.
- **Pile de Devis de Surface :** Estimateur de pieds carrés et linéaires avec multiplicateurs de pente (`1.00x`–`1.55x`), télémétrie de marge brute, forfaits Bon / Mieux / Optimal et partage SMS / CSV / PDF Pro.
- **Widget Jetpack Glance :** Épinglez votre préréglage d'équipement actif directement sur votre écran d'accueil de tablette ou de téléphone.
- **Conseiller IA de Taches et Substrats (Pro) :** Utilise le sélecteur de photos Android + Firebase AI Logic (`gemini-2.5-flash`) avec aperçu heuristique pour classer les taches et protéger les surfaces fragiles.
- **Synchronisation Cloud Optionnelle (Pro) :** Authentification Google Credential Manager + Firebase Auth et Cloud Firestore (`soft-mix`).

## Fonctionnement Hors-Ligne et Confidentialité
- Les calculateurs principaux, la base de données Room et les exportations fonctionnent à 100% hors-ligne sans connexion obligatoire et sans publicité.
- Zéro permission sensible en cours d'exécution (sélecteur de photos utilisé uniquement lors de la sélection volontaire d'une image).
- Voir [PRIVACY_POLICY.fr.md](PRIVACY_POLICY.fr.md) pour plus de détails.
