# Micro-Éditeur de Formes

Éditeur graphique de formes réalisé en Java Swing dans le cadre d'un projet d'architecture logicielle.

## Objectif du projet

Ce projet développe un micro-éditeur permettant de créer, modifier et organiser des formes graphiques.
Les utilisateurs peuvent dessiner des formes, les combiner, les déplacer et les sauvegarder/charger de fichiers.

## Fonctionnalités principales

- **Dessin de formes** : Rectangles et polygones réguliers
- **Édition interactive** : Déplacement, redimensionnement, modification des propriétés
- **Système d'annulation/rétablissement** : Undo/Redo complet avec pattern Command
- **Sélection multiple** : Sélectionner et manipuler plusieurs formes simultanément
- **Barre d'outils** : Prototypes de formes réutilisables
- **Persistance** : Sauvegarde et chargement de formes avec pattern Memento
- **Drag & Drop** : Support complet du déplacement graphique

## Architecture et patterns de conception

L'application utilise plusieurs patterns de conception :

- **Command** : Gestion des actions réversibles (undo/redo) via `CommandManager`
- **Observer** : Notification des changements d'état des formes
- **Memento** : Persistance des listes de formes avec sauvegarde sécurisée
- **Composite** : Hiérarchie de formes via `FormComposite`
- **Singleton** : Instance unique du modèle via `WhiteboardModel.getInstance()`
- **Prototype** : Duplication des formes/prototypes via `cloneForm()`
- **Façade** : API simplifiée pour les opérations de haut niveau via `WhiteboardController` (sauvegarde, chargement, undo/redo)

## Technologies et dépendances

- **Java** : 17+
- **Framework UI** : Swing AWT
- **Build** : Maven 3.8+
- **Tests** : JUnit 4
- **Documentation** : Javadoc en français

## Prérequis

Avant de lancer le projet, vérifier que les outils suivants sont installés :

- JDK 17+
- Maven 3.8+

Vérifier rapidement les versions :

```bash
java -version
mvn -version
```

## Installation

Cloner le dépôt et se placer à la racine du projet :

```bash
git clone https://github.com/Fandu11/mini-editor.git
cd micro-editeur
```

## Lancer l'application

La manière recommandée de démarrer l'application est :

```bash
mvn clean compile exec:java
```

Ou directement si déjà compilé :

```bash
mvn exec:java
```

## Compiler et tester

Compiler le projet :

```bash
mvn clean compile
```

Exécuter les tests unitaires (aucun test n'est actuellement présent dans `src/test`) :

```bash
mvn test
```

Générer la documentation Javadoc :

```bash
mvn javadoc:javadoc
```

Construire le package JAR :

```bash
mvn clean package
```

## Structure du projet

```text
micro-editeur/
├── pom.xml
├── README.md
└── src/
    └── main/
        └── java/com/
            ├── App.java (point d'entrée)
            ├── controller/
            │   ├── WhiteboardController.java
            │   └── command/ (Pattern Command - undo/redo)
            ├── view/
            │   ├── WhiteboardPanel.java
            │   ├── Toolbar.java
            │   ├── MenuBar.java
            │   ├── FormPanel.java
            │   ├── FormEditDialog.java
            │   └── DragOverlayPanel.java
            └── model/
                ├── form/ (Pattern Composite)
                ├── observer/ (Pattern Observer)
                ├── memento/ (Pattern Memento)
                └── tool/ (Persistance I/O)
```

## État actuel

- ✅ Interface Swing complète et fonctionnelle
- ✅ Édition interactive de formes (rectangle, polygone)
- ✅ Système d'undo/redo avec pattern Command
- ✅ Barre d'outils avec prototypes réutilisables
- ✅ Sauvegarde/chargement avec pattern Memento
- ✅ Javadoc complète en français
- ✅ Support du drag & drop
- ✅ Sélection multiple et groupement de formes

## Utilisation

### Ajouter une forme
1. Sélectionner/glisser un prototype dans la barre d'outils (Rectangle, Polygone)
2. Déposer la forme sur le whiteboard pour la placer

### Manipuler des formes
- **Déplacement** : Drag & drop sur le whiteboard
- **Sélection** : Clic simple ou drag pour sélectionner plusieurs formes
- **Suppression** : Sélectionner et appuyer sur Delete

### Opérations
- **Undo** : Ctrl+Z
- **Redo** : Ctrl+Y (ou Ctrl+Shift+Z)
- **Sauvegarder** : bouton `Save as`
- **Charger** : bouton `Load`

## Évolutions futures possibles

- Ajouter d'autres types de formes (cercle, triangle, etc.)
- Exporter en image (PNG, SVG)
- Historique visuel des actions
- Collaboration en temps réel
- Augmenter la couverture de tests
- Édition avancée de propriétés (couleurs, styles)

## Auteur

- Fahoareau

## Licence

Projet réalisé dans le cadre du cursus Master 1 - Architecture Logicielle à l'Université de Bordeaux
