# Livrable 4 – Documentation Complète

## 1. README

## 1. Introduction

Ce livrable présente l’intégration complète du rôle « Vendeur » dans l’application **uTaste**. Il s’appuie sur les livrables précédents (authentification, gestion des utilisateurs, gestion des recettes et bilan nutritionnel) et ajoute tout ce qui concerne l’enregistrement et le suivi des ventes.  

Conformément à l’énoncé, le vendeur peut désormais : consulter la liste des recettes avec leur bilan calorique, enregistrer une vente en lui associant une note et une appréciation, puis consulter un bilan agrégé des ventes par recette (nombre de ventes et note moyenne). Un rapport final en Markdown résume également l’organisation de l’équipe, les difficultés rencontrées, les contributions de chacun et le temps passé par livrable.

## 2. Fonctionnalités du rôle Vendeur

### 2.1 Consultation des recettes et de leur bilan calorique

- Le vendeur se connecte avec un compte possédant le rôle « Waiter ».
- Depuis l’écran d’accueil vendeur, il accède à une **liste de recettes** déjà définies par le Chef.
- Pour chaque recette, l’écran affiche :
  - le nom de la recette ;
  - éventuellement une image illustrant la recette ;
  - un **bilan calorique** (total de calories) calculé à partir des données nutritionnelles mises en place au livrable 3. 
  
- Cette liste est en lecture seule pour le vendeur : il ne modifie pas les recettes, il les consulte seulement.

### 2.2 Enregistrement d’une vente avec note et appréciation

- À partir de la liste des recettes, le vendeur sélectionne une recette pour enregistrer une nouvelle vente.
- Un écran « Nouvelle vente » est affiché avec :
  - la recette déjà sélectionnée ;
  - un champ **note** (par exemple entre 1 et 5) ;
  - un champ **appréciation** (commentaire texte libre) ;
  - la date de vente renseignée automatiquement.
- Les champs sont validés :
  - la note doit être dans l’intervalle attendu ;
  - les champs obligatoires ne peuvent pas être vides ;
  - en cas d’erreur, un message explicite est affiché à l’utilisateur.
- Une fois la saisie valide, la vente est enregistrée en base de données SQLite, liée à la recette concernée.

### 2.3 Bilan des ventes (liste, quantités, note moyenne)

- Le vendeur dispose d’un écran « Bilan des ventes ».
- Pour chaque recette vendue, l’écran affiche :
  - le **nom de la recette** ;
  - le **nombre total de ventes** enregistrées pour cette recette ;
  - la **note moyenne** calculée à partir de toutes les ventes liées à cette recette.
- Les données sont récupérées depuis la base SQLite au moyen de requêtes d’agrégation (compte et moyenne).
- Cet écran permet au vendeur (et indirectement au Chef / à l’Admin) de voir quelles recettes se vendent le mieux et comment elles sont évaluées par les clients. 

### 2.4 Navigation, authentification et déconnexion

- Le vendeur conserve les fonctionnalités génériques de l’application :
  - **authentification** avec son adresse courriel et mot de passe ;
  - **changement de mot de passe** après connexion ;
  - **déconnexion** pour permettre à un autre utilisateur de se connecter sur le même terminal.
- Les menus du rôle Vendeur sont séparés de ceux de l’Administrateur et du Chef afin de respecter les responsabilités de chaque rôle.

## 3. Architecture technique

Le rôle Vendeur s’appuie sur l’architecture mise en place aux livrables précédents et l’étend avec de nouvelles entités et écrans :

- **Recipe**  
  Représente une recette avec son identifiant, son nom, son image et son descriptif sommaire. Cette entité est déjà utilisée par le Chef pour la création et la gestion des recettes. 

- **Sale** (ou équivalent)  
  Représente une vente unique :
  - idVente (clé primaire) ;
  - idRecette (clé étrangère vers Recipe) ;
  - note ;
  - appréciation ;
  - dateVente.  

- **RecipeSalesSummary** (ou équivalent)  
  Structure de données utilisée pour regrouper :
  - une recette ;
  - le nombre total de ventes ;
  - la note moyenne.

- **DatabaseHelper**  
  Classe centrale de gestion SQLite, étendue pour :
  - créer la table des ventes ;
  - gérer les opérations CRUD nécessaires (insertion de ventes, requêtes de regroupement pour le bilan des ventes).

- **Module de persistance des ventes**  
  Un repository ou ensemble de méthodes permettant :
  - d’enregistrer une nouvelle vente ;
  - de récupérer la liste de toutes les ventes ;
  - de calculer pour chaque recette le nombre de ventes et la note moyenne.

- **Activities / Screens du flux Vendeur**  
  - Écran d’accueil Vendeur (menu des actions disponibles) ;
  - Écran « Liste des recettes et bilan calorique » ;
  - Écran « Nouvelle vente » ;
  - Écran « Bilan des ventes ».

Cette architecture reste cohérente avec le modèle UML global (diagramme de classes, diagrammes d’activité et de séquence) mis à jour pour inclure la classe de vente et les interactions liées au vendeur. 

## 4. Tests et validation

Même si le livrable 4 ne demande pas explicitement de nouveaux tests unitaires, les fonctionnalités Vendeur s’appuient sur :

- les tests unitaires et instrumentés déjà mis en place pour :
  - la gestion des utilisateurs et des rôles ;
  - la gestion des recettes et du bilan nutritionnel ; 
- une **batterie de tests manuels** centrés sur le rôle Vendeur :
  - parcours de consultation des recettes ;
  - enregistrement de vente (cas valide et cas invalides) ;
  - consultation du bilan des ventes avec différents jeux de données.

Ces tests manuels constituent le **scénario de validation** associé à ce livrable et sont rejoués avant de créer le tag `deliverable-4`.

## 5. Utilisation du rôle Vendeur

### 5.1 Connexion et accès au menu Vendeur

1. L’administrateur a au préalable créé un ou plusieurs comptes avec le rôle « Waiter ». 
2. Le vendeur ouvre l’application uTaste.
3. Il saisit son courriel et son mot de passe.
4. Après authentification, il est redirigé vers l’écran d’accueil Vendeur avec les options :
   - Voir les recettes et leur bilan calorique ;
   - Enregistrer une vente ;
   - Voir le bilan des ventes ;
   - Changer son mot de passe ;
   - Se déconnecter.

### 5.2 Consulter les recettes et leur bilan calorique

1. Depuis l’accueil Vendeur, choisir « Voir les recettes ».
2. Une liste de recettes apparaît avec :
   - nom de la recette ;
   - image (le cas échéant) ;
   - calories totales (données calculées par le module Chef).
3. Le vendeur peut faire défiler la liste pour conseiller les clients en fonction des recettes et de leur profil nutritionnel.

### 5.3 Enregistrer une vente

1. Dans la liste des recettes, le vendeur sélectionne la recette commandée.
2. Il ouvre l’écran « Nouvelle vente ».
3. Il renseigne la **note** (par exemple de 1 à 5) et une **appréciation** (commentaire court sur le feedback client).
4. Il valide le formulaire :
   - si les champs sont valides, la vente est enregistrée en base ;
   - sinon, un message d’erreur explique ce qui doit être corrigé (par exemple « Note obligatoire » ou « Note hors intervalle »).
5. Il revient ensuite à la liste ou à l’accueil Vendeur.

### 5.4 Consulter le bilan des ventes

1. Depuis l’accueil Vendeur, choisir « Bilan des ventes ».
2. L’écran affiche un tableau récapitulatif :
   - une ligne par recette vendue ;
   - le nombre de ventes de la recette ;
   - la note moyenne calculée sur l’ensemble des ventes.
3. Ce bilan peut être utilisé pour discuter avec le Chef et l’Administrateur des recettes à mettre en avant ou à améliorer.

## 6. Reconstruction du projet et exécution

### 6.1 Prérequis

- Android Studio (version recommandée par le cours) installé ;
- JDK configuré ;
- Accès au dépôt GitHub de l’équipe (organisation du cours SEG2505).
- Téléphone Android pour le testage (préféré)

### 6.2 Récupération du projet

1. Cloner le dépôt :

   ```bash
   git clone https://github.com/uOttawa-2025-2026-seg2505-projet/Groupe-24-repo.git
   ```

2. Se placer sur le tag correspondant au livrable 4 :

   ```bash
   git checkout deliverable-4
   ```

### 6.3 Ouverture dans Android Studio

1. Ouvrir Android Studio.  
2. Choisir **Open an Existing Project**.  
3. Sélectionner le répertoire `Groupe-24-repo/`.  
4. Attendre la synchronisation Gradle.  
5. Connecter un émulateur ou un appareil physique Android.  
6. Cliquer sur **Run** pour lancer l’application.

### 6.4 Scénario de validation du livrable 4

1. Se connecter en tant qu’**Administrateur** :
   - vérifier la présence des rôles Admin, Chef et Waiter ;
   - vérifier la possibilité de créer au moins deux vendeurs.

2. Se connecter en tant que **Chef** :
   - créer au moins deux recettes ;
   - s’assurer que le bilan nutritionnel est calculé pour chaque recette.

3. Se connecter en tant que **Vendeur** :
   - consulter la liste des recettes et vérifier l’affichage des calories ;
   - enregistrer plusieurs ventes avec différentes notes et appréciations pour plusieurs recettes ;
   - consulter le bilan des ventes et vérifier :
     - le nombre de ventes par recette ;
     - la note moyenne par recette.

4. Tester des **entrées invalides** (note vide, note hors intervalle, champ texte vide, etc.) et vérifier l’affichage des messages d’erreur.

---

## 7. Limites connues et pistes d’amélioration

- Le bilan des ventes est calculé sur la base de toutes les ventes enregistrées, sans filtres par période (jour, semaine, etc.) ; un filtrage temporel pourrait être ajouté dans une version ultérieure.

- Les ventes ne sont pas modifiables ni supprimables via l’interface Vendeur ; une gestion avancée (édition / annulation de vente) pourrait être envisagée.

- L’application suppose un usage local sur un seul terminal ; aucune synchronisation distante des ventes n’est prévue.

- L’interface utilisateur reste volontairement simple pour se concentrer sur les objectifs pédagogiques (gestion des rôles, base de données, modélisation UML).

## 8. Conclusion

Avec ce livrable 4, l’application uTaste couvre désormais l’ensemble des fonctionnalités demandées pour les trois rôles : Administrateur, Chef et Vendeur. Le vendeur peut consulter les recettes et leur bilan calorique, enregistrer des ventes avec note et appréciation, puis consulter un bilan agrégé de ces ventes (nombre de ventes et note moyenne).

Le rapport final, les modèles UML mis à jour, la vidéo de démonstration et le tag `deliverable-4` sur le dépôt GitHub complètent la livraison de ce livrable et préparent la démonstration finale du projet.
## 9. Hiérarchie du projet (Simplifiée)

```text
Groupe-24-repo/
│
├── app/
│   ├── src/
│   │   └── main/java/com/example/utaste/...
│   ├── docs/
│   │   ├── uml/
│   │   │   ├── diagramme_nutrition.puml
|   |   |   ├── diagramme_sequence_vendeur.puml 
│   │   │   └── diagramme_vendeur.puml 
│   │   └── report/
│   │       └── finalReport.md 
│   └── build.gradle
│
├── demonstration/
│   ├── deliverable-4-demo.mp4 
│
├── README.md  
├── gradle/
└── settings.gradle
