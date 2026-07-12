# Educ-Africa - Version Web pour Netlify 🌍

Ce dossier contient la version web complète, interactive et prête à être déployée sur **Netlify** de votre application **Educ-Africa** !

## 📂 Contenu du dossier

1. **`index.html`** : L'interface utilisateur moderne, épurée et responsive reprenant les codes de design d'Android (Material 3) adaptés au web avec une identité visuelle majestueuse (Vert Forêt, Or de la Savane).
2. **`app.js`** : Le moteur interactif qui gère les rôles (Administrateurs et Étudiants), l'accès aux filières, la simulation interactive du **Tuteur IA RAG** indexé sur vos documents de cours, et la simulation des paiements **Mobile Money (MTN, Moov, Celtiis)**.
3. **`data.json`** : Vos données universitaires initiales pré-indexées (Syllabus, cours réels sur Jetpack Compose, MVVM, Droit Civil, et Franc CFA).

---

## 🚀 Comment déployer sur Netlify en 10 secondes

Vous pouvez héberger cette version web gratuitement sur Netlify sans installer d'outils compliqués. Voici comment faire :

### Méthode 1 : Glisser-Déposer (Le plus simple)
1. Téléchargez les fichiers de votre projet (le ZIP de votre application).
2. Extrayez le dossier `/web` sur votre ordinateur.
3. Rendez-vous sur [Netlify Drop](https://app.netlify.com/drop).
4. Glissez et déposez l'intégralité du dossier **`web`** dans la zone de dépôt sur le navigateur.
5. Votre site est en ligne en quelques secondes avec une URL personnalisée !

### Méthode 2 : GitHub
1. Si vous poussez votre projet vers un dépôt GitHub, liez-le simplement à Netlify.
2. Configurez le **Publish directory** (Dossier de publication) à : `web`
3. Cliquez sur **Deploy** !

---

## ✨ Fonctionnalités interactives incluses dans cette version web :

- **Changement de profil dynamique :** Basculez à tout moment entre **Mamadou Tassini (Admin)** et **Amina Soglo (Étudiante)** directement depuis le menu supérieur.
- **Ajout de contenu en temps réel :** En mode Administrateur, ajoutez de nouvelles filières, publiez des annonces officielles, et déposez de nouveaux documents de cours.
- **Tuteur IA intelligent indexé :** Posez des questions au Tuteur IA. Il scannera sémantiquement les documents déposés dans la filière active pour vous répondre de manière précise et sourcée (RAG local hautement performant).
- **Simulateur Mobile Money :** Simulez l'abonnement mensuel à **2 000 FCFA** par MTN MoMo, Moov ou Celtiis pour débloquer l'accès étudiant et l'IA !
