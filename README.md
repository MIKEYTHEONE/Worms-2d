# README — Projet Worms-2D (Groupe 13-5)

## Présentation du projet

Ce projet est une implémentation en Java du jeu Worms en 2D, réalisée dans le cadre d’un module universitaire de conduite de projet et programmation orientée object.

Le jeu consiste en une simulation où :
- des vers se déplacent sur une carte 2D
- interagissent avec le terrain
- utilisent des armes
- subissent la gravité et les collisions

Le projet met l’accent sur :
- conception orientée objet
- modélisation progressive du domaine
- utilisation d’outils professionnels
- tests et qualité du code
- travail collaboratif en groupe

Documents associés :
- DESIGN.md
- ORGANISATION.md
- CHANGELOG.md
- LICENSE




## Objectifs pédagogiques du module

- structurer un projet Java avec Maven
- pratiquer les méthodes agiles
- écrire et maintenir un backlog
- mettre en place CI/CD
- collaborer avec Git et GitLab
- produire une documentation lisible et complète
- assurer la qualité technique du code



## Structure du dépôt

    projetgroupe13-5-main/
    ├── CHANGELOG.md
    ├── DESIGN.md
    ├── ORGANISATION.md
    ├── LICENSE
    └── worms-2d/
        ├── README.md
        ├── pom.xml
        └── src/
            ├── main/java
            └── test/java


---

## Outillage utilisé

Langage et compilation :
- Java 17+
- Apache Maven

Contrôle de version :
- Git
- GitLab
- branches par fonctionnalité

Tests :
- JUnit 5

IDE :
- VS Code ou Eclipse

Collaboration :
- issues GitLab
- backlog partagé
- réunions d’équipe
- groupe Discord

---

## Mise en place du projet avec Maven

Maven est utilisé pour :
- structurer le projet
- gérer les dépendances
- lancer les tests
- produire un fichier JAR exécutable
- automatiser la compilation et l’exécution

Commandes principales :

mvn clean install  
mvn test  
mvn exec:java  

---

## Structure du code

    worms-2d/
    ├─ pom.xml
    ├─ src/
    │  ├─ main/java/worms/
    │  │  ├─ model/
    │  │  ├─ view/
    │  │  ├─ controller/
    │  │  ├─ io/
    │  │  └─ util/
    │  └─ test/java/worms/
    └─ target/  (généré automatiquement)

Le dossier target est généré par Maven et ignoré via .gitignore.

---

## Modèle du domaine

Principales entités :
- World : carte 2D
- Worm : ver jouable
- Team : équipe de vers
- Weapon : arme
- Game : état global du jeu

Modèle physique :
- gravité
- collisions
- trajectoires de projectiles

---

## Installation et exécution

1. Cloner le dépôt

git clone <url-du-projet>  
cd projetgroupe13-5-main/worms-2d  

2. Compiler le projet

mvn clean install  

3. Lancer la version graphique

mvn compile exec:java -Dexec.mainClass="worms.Main" -Dexec.args="--gui"

4. Lancer la version console

mvn compile exec:java -Dexec.mainClass="worms.Main" -Dexec.args="--console"

## Alternative

Télécharger et éxécuter le fichier Worm2D.jar

---

## Intégration continue (CI/CD)

L’intégration continue est assurée avec GitLab CI via le fichier :

.gitlab-ci.yml

Le pipeline effectue :
- compilation Maven
- exécution des tests
- vérification d’erreurs
- génération d’artefacts

Objectifs :
- automatisation de la qualité
- détection des régressions
- reproductibilité des builds

---

## Backlog du projet

Fonctionnalités réalisées :

| ID  | User story                                   |
|-----|-----------------------------------------------|
| US1 | Afficher la carte                             |
| US2 | Déplacer un ver                               |
| US3 | Gérer des équipes                             |
| US4 | Gérer les collisions simples                  |

Fonctionnalités en cours :

| ID  | User story                                   |
|-----|-----------------------------------------------|
| US5 | Tir de projectiles                            |
| US6 | Amélioration de la physique                   |
| US7 | Interface graphique enrichie                  |

Fonctionnalités à venir :

| ID  | User story                                   |
|-----|-----------------------------------------------|
| US8 | Système de sauvegarde                         |
| US9 | IA simple                                     |
| US10| Nouvelles armes                               |
| US11| Animations graphiques                         |

---

## Organisation du groupe 

Méthode utilisée :
- travail itératif et incrémental
- sprints courts
- réunions régulières

Rôles tournants :
- Scrum Master
- Product Owner
- Responsable qualité
- Développeurs

Outils :
- tableau Kanban GitLab
- backlog priorisé
- merge requests

---

## Qualité logicielle

Mise en place de :
- tests unitaires JUnit
- pipeline CI
- architecture MVC
- conventions de nommage
- commits clairs et réguliers

Definition of Done :
- code compilable
- testé
- documenté
- relu
- intégré dans la branche principale

---

## Limites actuelles et améliorations possibles

- collisions parfois imprécises
- interface graphique partielle
- couverture de tests à augmenter
- optimisation de la physique
- IA non encore implémentée

---

## Documentation

- DESIGN.md
- CHANGELOG.md
- ORGANISATION.md
- LICENSE
