# TP2AppMobile

# EvenementsMSHGH

Application Android qui permet de consulter des évènements provenant de
Ticketmaster, de choisir ses critères de recherche et de sauvegarder ses favoris.

## 1. Répartition des tâches

### MSH
- Création du projet Android et configuration des dépendances Gradle.
- Mise en place de la navigation Compose et de la structure initiale des écrans.
- Mise en place de Room : entité Event, DAO, base de données et affichage
  d’une liste à partir des données locales.
- Préparation du client Retrofit, du service API et des modèles de réponse JSON.
- Intégration de Firebase Authentication : inscription, connexion et déconnexion.
- Création du profil et du formulaire de critères de recherche, avec validation
  des dates et sauvegarde dans Firestore.
- Ajout des ressources françaises et anglaises pour les écrans réalisés.

### GH
- Intégration des requêtes Ticketmaster avec les critères de l’utilisateur
  et conversion des réponses en évènements pour Room.
- Ajout du bouton de rafraîchissement et gestion du cache, des erreurs réseau
  et des recherches sans résultat.
- Finalisation de la liste et de la fiche de détail : images avec Coil,
  informations sur l’évènement et lien vers la billetterie.
- Ajout des favoris, de la recherche par mot-clé et du tri.
- Ajout des Snackbar avec annulation pour le profil, les critères et les favoris.
- Personnalisation du thème Material Design 3, adaptation de la mise en page
  à la largeur de l’écran et traduction des nouveaux éléments.

## 2. Fonctionnalités supplémentaires

- **Favoris :** chaque utilisateur peut ajouter ou retirer un évènement depuis
  sa fiche et retrouver ses favoris dans un écran dédié. Ils sont conservés
  dans Firestore après déconnexion.
- **Recherche par mot-clé :** filtre les évènements déjà chargés selon le nom,
  la salle, la ville, la catégorie ou le genre. Elle ne lance pas une nouvelle
  requête Ticketmaster.
- **Tri :** permet de classer les évènements par nom ou par date, en ordre
  croissant ou décroissant.