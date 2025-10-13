# PartielApp - Application de Gestion d'Examens

[![GitHub issues](https://img.shields.io/github/issues/username/repo.svg)]
[![Java Version](https://img.shields.io/badge/Java-23-blue.svg)](https://openjdk.java.net/)
[![Maven Build](https://img.shields.io/badge/build-Maven-red.svg)](https://maven.apache.org/)
[![License](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE.md)

PartielApp est une application de bureau développée en Java Swing pour la création, la gestion et la passation de quiz. Elle est conçue pour un environnement éducatif, séparant les fonctionnalités pour les enseignants et les étudiants.

## Fonctionnalités

L'application est divisée en deux espaces principaux :

### Espace Enseignant
- **Gestion de la Banque de Questions** : Créez et gérez une collection de questions réutilisables de différents types :
  - **QCM** (`QuestionQCM`) : Choix multiples.
  - **Réponse Texte** (`QuestionText`) : Réponse libre.
  - **Réponse Numérique** (`QuestionNum`) : Réponse numérique exacte.
  - **Oui/Non** (`QuestionYesNo`) : Réponse binaire.
- **Création de Quiz** : Assemblez des quiz personnalisés en sélectionnant des questions depuis la banque.
- **Configuration des Quiz** : Définissez un titre et une limite de temps pour chaque quiz.
- **Publication** : Rendez les quiz accessibles aux étudiants en les publiant.

### Espace Étudiant
- **Consultation des Quiz** : Visualisez la liste des quiz publiés par les enseignants.
- **Passation de Quiz** : Répondez aux questions dans le temps imparti. (Fonctionnalité en cours de développement)

## Architecture

Le projet suit une architecture inspirée du modèle **MVC (Modèle-Vue-Contrôleur)** pour séparer les préoccupations :

- **Modèle (`com.chokri.model`)** : Contient les classes de données (`Quiz`, `Question`, `Submission`, etc.). Elles représentent l'état et la structure de l'application.
- **Vue (`com.chokri.view`)** : Composants de l'interface graphique utilisateur (GUI) construits avec **Java Swing**. Chaque vue est responsable de l'affichage des données et de la capture des interactions utilisateur (`HomeView`, `TeacherView`, `CreateQuizView`, etc.).
- **Contrôleur (`com.chokri.controller`)** : Fait le lien entre le modèle et la vue. Il contient la logique métier, traite les actions de l'utilisateur et met à jour le modèle (`QuizController`, `QuestionController`).
- **Repository (`com.chokri.repository`)** : Gère la persistance des données. `JsonDataStore` est un singleton qui lit et écrit les données des quiz et des questions dans des fichiers JSON.

## Persistance des Données

Les données sont stockées localement dans le dossier `data/` à la racine du projet.

- `data/questions.json`: Contient un tableau de toutes les questions créées.
- `data/quiz.json`: Contient un tableau de tous les quiz, avec des références aux IDs des questions.

### Format des Questions
La sérialisation polymorphique est utilisée pour gérer les différents types de questions grâce à la propriété `type`.

**Exemple (`questions.json`)**:
```json
[
  {
    "type": "qcm",
    "id": "uuid-qcm-1",
    "title": "Quelle est la capitale de la France ?",
    "points": 10,
    "options": ["Paris", "Londres", "Berlin"],
    "correctAnswer": "Paris"
  },
  {
    "type": "yesno",
    "id": "uuid-yn-1",
    "title": "Java est-il un langage compilé ?",
    "points": 5,
    "correctAnswer": true
  }
]
```

## Démarrage

### Prérequis
- **Java 23** ou supérieur.
- **Maven 3.6+** pour la gestion des dépendances et du build.

### Installation et Exécution
1.  Clonez le dépôt :
    ```sh
    git clone <url-du-projet>
    cd PartielApp
    ```
2.  Compilez le projet avec Maven :
    ```sh
    mvn compile
    ```
3.  Exécutez l'application :
    ```sh
    mvn exec:java -Dexec.mainClass="com.chokri.Main"
    ```

### Tests
Lancez les tests unitaires (JUnit 5) pour vérifier l'intégrité des modèles et des contrôleurs :
```sh
mvn test
```

## TODO - Améliorations Possibles

Voici une liste de tâches pour les futures versions. N'hésitez pas à en ajouter !r

- **Titre** : Ajouter fonctionnalité de recherche de questions
    - **Description** : Permettre aux enseignants de rechercher des questions dans la banque par mots-clés ou type.
    - **Priorité** : faible
    - **Difficulté** : moyenne

- **Titre** : Ajouter fonctionnalité de filtrage des quiz
    - **Description** : Permettre aux étudiants de filtrer les quiz par titre ou par enseignant.
    - **Priorité** : faible
    - **Difficulté** : moyenne

- **Titre** : Ajouter fonctionnalité de statistiques
    - **Description** : Fournir des statistiques sur les performances des étudiants pour chaque quiz. Déplacer le bouton dans la vue prédédente (liste des quiz)
    - **Priorité** : moyenne
    - **Difficulté** : difficile

Table : trier par date décroissante


## Licence

Ce projet est sous licence MIT. Voir le fichier [LICENSE.md](LICENSE.md) pour plus de détails.
