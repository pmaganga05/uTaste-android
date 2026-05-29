# Rapport final : Projet "uTaste"

## Retour d'expérience
### Organisation de l'équipe
L' organisation de l'équipe a été gérée par le Scrum Master. Il assignait des rôles 
à chaque membre selon les besoin de chaque livrable. Notamment : développeur de code, responsable
Git, responsable UI, responsable Base de données et responsable Test.

Le Scrum Master était responsable de la répartition des tâches, qui ont été réparties équitablement.

Afin de mener à bien notre projet, nous avons utilisés plusieurs outils :
- **Pour la communication :** Discord, Gmail, Instagram
- **Pour la gestion du code :** Github, Android Studio, Visual Studio Code
- **Pour la gestion du travail :** Google Docs
**Pour la modélisation :** PlantUML (diagrammes UML en Markdown), draw.io / diagrams.net pour esquisser certains écrans et scénarios  
- **Pour le cours et le suivi des livrables :** Brightspace (dépôt des livrables, accès aux énoncés et barèmes)


### Difficultés rencontrées
- **La répartition des tâches :** au début du projet, la répartition des tâches a causé des problèmes 
car en ayant mal délimité les tâches, plusieurs personnes se retrouvaient avec des tâches similaires qui auraient pu n'en former qu'une.
À cause de cela, certains se sont retrouvés à faire plus de travail que les autres et d'autres n'avaient pas suffisamment de contribution
car les tâches avaient déjà été faites par quelqu'un d'autres. Nous l'avons rencontrée por le premier, deuxième et troisième livrable.
Sur le court terme, la solution trouvée a été de faire une nouvelle répartition des tâches bien départagées. Sur le long
terme, la solution a été d'être plus attentifs aux caractéristiques d'une tâche, afin de ne pas la dupliquer par erreur. Ces solutions ont bien fonctionné et
nous ont permis de surmonter ces difficultés.

**Gestion de Git et conflits de fusion**  
  Plusieurs fois, certains membres oubliaient de faire `git pull` avant de commencer à coder, ce qui provoquait des conflits au moment de fusionner dans `main`.  
  Pour résoudre ce problème, nous avons mis en place une règle simple : avant chaque nouvelle tâche, chacun devait mettre sa branche à jour avec `main`, et les merges vers `main` étaient centralisés par le responsable Git (Joed) et Bryan.

- **Configuration d’Android Studio et de la base SQLite**  
  Nous avons aussi rencontré des problèmes liés aux différences de configuration (version d’Android Studio, SDK, Gradle) et à l’évolution du schéma de base de données.  
  Nous avons décidé d’aligner nos versions d’outils en suivant les recommandations du cours, de documenter les changements de schéma dans le code (DatabaseHelper) et de tester systématiquement sur au moins une machine avant de fusionner.

- **Gestion du temps et des échéances de livrables**  
  Comme dans beaucoup de projets étudiants, une partie du travail a été concentrée proche des dates limites, ce qui a augmenté la pression et réduit le temps de tests.  
  Pour les derniers livrables, nous avons essayé de commencer plus tôt, de découper les tâches en plus petites unités et de faire des points d’avancement réguliers pour limiter ce problème.

### Pour un futur projet 
#### Ce qui s'est bien passé et qui doit être conservé : 
- L'entraide 
- La bonne communication au sein de l'équipe 
- Une bonne ambiance de travail et un esprit d’entraide entre les membres du groupe.
- Une assez bonne compréhension des tâches à effectuer par chacun


#### Leçons à retenir de ce qui aurait pu mieux se passer :
- Mieux répartir les tâches 
- Commencer plus tôt certaines parties (tests, documentation, vidéo) pour ne pas tout concentrer à la fin.
- Mettre à jour le modèle UML et la documentation plus régulièrement, en parallèle du code.
- Ajouter davantage de tests unitaires et manuels dès qu’une fonctionnalité importante est ajoutée, surtout lorsqu’elle touche à la base de données.


## Synthèse des contributions

| Prénom(s) et nom             | Numéro d'étudiant | Contributions                                                                                                                                                                                                                                                                                                                                                                                                               |
|------------------------------|-------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Gnansounou Joed                       | 300372171         | Implementation du bouton record sales, implementation des test Unitaire/DAO;   implementation des digramme uml; ajout du video pour le deliverable 3, travail en groupe pour l'implementation des classe Admin; chef, waiter pour le deliverable1 , ecrit du readme pour le deliverable, assure le debuggin du projet, assure que tout les branche son bien merge dans main, creation du tag pour chaque deliverable1 a 4.  |
| Maganga Paul                       | 300403445       | Ajout d’une nouvelle méthode pour enregistrer les ventes avec note et appréciation dans la base de données. Création du nouveau package `seller` contenant l’activité `RecordSaleActivity` pour permettre au vendeur d’enregistrer une vente. Ajout de la nouvelle table des ventes dans la base SQLite et intégration de cette table avec le rôle Vendeur (enregistrement des ventes liées aux recettes)                                                                                                                                                                                                                                                                                                                                                                                                                 |
| Mariette Basinsa Bafuanikisa | 300445813         | Implémentation de la classe User,<br/> des fonctionnalités de l'administrateur et des tests unitaires (travail de pair avec Joed). <br/>Inmplémentation de l'activité "View recipe and calories" de la classe Waiter (implémentation des méthodes et interface graphique)                                                                                                                                                   |
| Brayan Atta Adou             | 300433616         | Implémentation de l'interface Chef, <br/> Responsable de l'interface graphique pour les trois premiers livrables,<br/> Création des vidéos de démonstration                                                                                                                                                                                                                                                                 |


## Estimation du temps global consacré au projet
1. **Livrable 1 :** 30 heures 
2. **Livrable 2 :** 36 heures 
3. **Livrable 3 :** 28 heures 
4. **Livrable 4 :** 20 heures 

