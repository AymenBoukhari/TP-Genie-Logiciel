# RPG Player Manager : Kata de génie logiciel

> Reprise d'un code legacy Java : tests, mutation, refactoring, nouvelles fonctionnalités.

**Auteur : BOUKHARI Mouaad**
Module Génie Logiciel : TP « Amélioration d'un Kata »

![Java](https://img.shields.io/badge/Java-21-orange)
![Build](https://img.shields.io/badge/build-Gradle-02303A)
![Tests](https://img.shields.io/badge/tests-JUnit%205%20%2B%20ApprovalTests-brightgreen)
![Coverage](https://img.shields.io/badge/coverage-JaCoCo-blue)
![Mutation](https://img.shields.io/badge/mutation-PIT-purple)

---

## Sommaire

1. [Présentation](#1-présentation)
2. [Démarche suivie](#2-démarche-suivie)
3. [Architecture](#3-architecture)
4. [Règles métier](#4-règles-métier)
5. [Installation et commandes](#5-installation-et-commandes)
6. [Stratégie de tests](#6-stratégie-de-tests)
7. [Mutation testing (PIT)](#7-mutation-testing-pit)
8. [Refactoring réalisé](#8-refactoring-réalisé)
9. [Fonctionnalités ajoutées](#9-fonctionnalités-ajoutées)
10. [Choix de conception](#10-choix-de-conception)
11. [Historique Git](#11-historique-git)

---

## 1. Présentation

RPG Player Manager gère des fiches de personnage de jeu de rôle : classe, niveau, points d'expérience,
capacités, argent, inventaire et points de vie.

Le code de départ fonctionnait (sauf pour le passage de l'aventurier au niveau 2), mais il était difficile
à lire : conditions imbriquées, nommage incohérent, structures inadaptées. L'objectif du TP était de le
faire évoluer **sans rien casser**, en s'appuyant sur des tests.

## 2. Démarche suivie

```mermaid
flowchart LR
    A["Partie 1<br/>Tests unitaires<br/>couverture 100 %"] --> B["Partie 2<br/>Mutation (PIT)<br/>tests aux limites"]
    B --> C["Partie 3<br/>Refactoring<br/>petits commits"]
    C --> D["Partie 4<br/>Nouvelles<br/>fonctionnalités"]
    D --> E["TDD<br/>affichage Markdown"]
```

| Étape | Règle respectée |
|---|---|
| Tests | Code source non modifié tant que la couverture n'était pas atteinte |
| Mutation | Tests ajoutés sur les valeurs limites (ex. niveau exactement égal à 3) |
| Refactoring | Tests inchangés dans leur logique (seuls des renommages), tests verts à chaque commit |
| Fonctionnalités | Un commit par fonctionnalité, tests écrits avec le code |
| Affichage Markdown | TDD : un commit de tests, puis un commit d'implémentation |

## 3. Architecture

```
src
├── main/java/re/forestier/edu
│   ├── Main.java
│   ├── model
│   │   ├── AvatarClass.java      # classes jouables et capacités par niveau
│   │   ├── Item.java             # objet : nom, description, poids, valeur
│   │   └── Player.java           # fiche de personnage
│   ├── service
│   │   └── UpdatePlayer.java     # gain d'XP, récompenses, fin de tour
│   └── display
│       └── Affichage.java        # affichage texte et Markdown
└── test/java/re/forestier/edu
    ├── UnitTests.java
    ├── GlobalTest.java           # tests d'approbation
    └── GlobalTest.*.approved.txt
```

```mermaid
classDiagram
    class AvatarClass {
        <<enumeration>>
        ADVENTURER
        ARCHER
        DWARF
        GOBLIN
        +abilitiesAtLevel(level) Map
    }
    class Item {
        -String name
        -String description
        -int weight
        -int value
        +toString() String
    }
    class Player {
        +gainXp(amount)
        +retrieveLevel() int
        +applyAbilitiesOfLevel(level)
        +addItem(item) boolean
        +sell(item) boolean
        +addMoney(amount)
        +removeMoney(amount)
        +hasItem(name) boolean
    }
    class UpdatePlayer {
        +addXp(player, xp) boolean
        +majFinDeTour(player)
    }
    class Affichage {
        +afficherJoueur(player) String
        +afficherJoueurMarkdown(player) String
    }

    Player --> AvatarClass : a une classe
    Player "1" o-- "*" Item : inventaire
    UpdatePlayer ..> Player : modifie
    Affichage ..> Player : lit
```

## 4. Règles métier

### Niveaux

Le niveau dépend de l'XP totale :

| XP totale | Niveau |
|---|---|
| 0 à 9 | 1 |
| 10 à 26 | 2 |
| 27 à 56 | 3 |
| 57 à 110 | 4 |
| 111 et plus | 5 |

À chaque changement de niveau, le joueur reçoit un objet tiré au hasard parmi sept récompenses
et ses capacités sont mises à jour.

```mermaid
flowchart TD
    A["addXp(joueur, xp)"] --> B["Ajouter l'XP"]
    B --> C{"Niveau<br/>changé ?"}
    C -- non --> D["Retourne false"]
    C -- oui --> E["Récompense aléatoire<br/>ajoutée à l'inventaire<br/>si le poids le permet"]
    E --> F["Capacités du<br/>nouveau niveau"]
    F --> G["Retourne true"]
```

### Capacités par classe et par niveau

| Classe | Niveau 1 | Niveau 2 | Niveau 3 | Niveau 4 | Niveau 5 |
|---|---|---|---|---|---|
| ADVENTURER | INT 1, DEF 1, ATK 3, CHA 2 | INT 2, CHA 3 | ATK 5, ALC 1 | DEF 3 | VIS 1, DEF 4 |
| ARCHER | INT 1, ATK 3, CHA 1, VIS 3 | DEF 1, CHA 2 | ATK 3 | DEF 2 | ATK 4 |
| DWARF | ALC 4, INT 1, ATK 3 | DEF 1, ALC 5 | ATK 4 | DEF 2 | CHA 1 |
| GOBLIN | INT 2, ATK 2, ALC 1 | ATK 3, ALC 4 | VIS 1 | DEF 1 | DEF 2, ATK 4 |

Les valeurs d'un niveau remplacent celles de même nom et complètent les autres.

### Fin de tour

| Situation | Effet |
|---|---|
| 0 point de vie | Le joueur est KO, rien ne change |
| Vie au-dessus de la moitié du maximum | Aucune régénération |
| Vie sous la moitié, **nain** | +1 PV (+2 avec un *Holy Elixir*) |
| Vie sous la moitié, **archer** | +1 PV (bonus supplémentaire avec un *Magic Bow*) |
| Vie sous la moitié, **aventurier** | +2 PV, réduit à +1 avant le niveau 3 |
| Vie sous la moitié, **gobelin** | Aucune régénération |
| Vie au-dessus du maximum | Ramenée au maximum |

### Inventaire

- Chaque objet a un nom, une description, un poids et une valeur.
- Le joueur a un poids maximal transportable (20 par défaut). Ajouter un objet qui dépasse ce poids **échoue**
  (`addItem` renvoie `false`).
- `sell(item)` retire l'objet de l'inventaire et crédite sa valeur ; vendre un objet absent renvoie `false`.

## 5. Installation et commandes

Prérequis : **JDK 21**.

```bash
# Linux / macOS
./gradlew test                  # lance les tests
./gradlew jacocoTestReport      # rapport de couverture
./gradlew pitest                # rapport de mutation
```

```powershell
# Windows (PowerShell)
.\gradlew test
.\gradlew jacocoTestReport
.\gradlew pitest
```

| Rapport | Emplacement |
|---|---|
| JaCoCo | `build/reports/jacoco/test/html/index.html` |
| PIT | `build/reports/pitest/index.html` |

Lancer `test` avant `jacocoTestReport`, sinon le rapport n'est pas à jour.

## 6. Stratégie de tests

- **Tests unitaires** (`UnitTests`, JUnit 5) : un test par cas, nommés par `@DisplayName`.
  - création et initialisation d'un joueur,
  - gestion de l'argent (ajout, retrait, solde négatif refusé),
  - seuils de niveau et valeur de retour de `addXp`,
  - capacités de chaque classe à chaque niveau,
  - régénération en fin de tour pour chaque classe et chaque cas limite,
  - format exact de l'affichage texte,
  - objets : limite de poids, vente, inventaire initial trop lourd,
  - énumération : niveau inconnu, classe inconnue.
- **Tests globaux** (`GlobalTest`, ApprovalTests) : l'affichage complet est comparé à un fichier
  `*.approved.txt`. En cas d'écart, un fichier `*.received.txt` est généré (ignoré par Git).
- **Code volontairement non testé** : la méthode `main` et les branches inatteignables.

## 7. Mutation testing (PIT)

PIT modifie automatiquement les conditions du code (par exemple `< 3` devient `<= 3`) et vérifie que
les tests échouent. Les tests ont été complétés avec des **valeurs limites** pour tuer ces mutants
(niveau exactement 3, vie exactement à la moitié, 10 XP pile, etc.).

| Moment | Mutations tuées |
|---|---|
| Avant refactoring | _à compléter_ % |
| Après refactoring | _à compléter_ % |

**Pourquoi des mutations ne sont plus couvertes après le refactoring ?** Le refactoring a supprimé des
branches et des conditions imbriquées, mutualisé du code dupliqué et remplacé des chaînes de caractères par une
énumération. Certains mutants de l'ancien code n'existent donc plus, et d'autres sont devenus équivalents :
leur mutation ne change aucun comportement observable. Le comportement reste couvert, c'est le code visé
par PIT qui a changé.

## 8. Refactoring réalisé

| Problème initial | Solution |
|---|---|
| Classe `player` en minuscule, champs `Avatar_name`, `AvatarClass`, `healthpoints` | Renommés en `Player`, `avatarName`, `avatarClass`, `healthPoints`… |
| Classes de personnage en chaînes (`"DWARF"`) | Énumération `AvatarClass` |
| Tables de capacités construites par de longues suites de `put` | Données déclarées directement dans l'énumération, structure immuable |
| Conditions imbriquées et `if`/`else` en cascade | Méthodes courtes, `switch` sur l'énumération |
| Calcul du niveau par `if` en chaîne | Boucle sur les seuils d'XP |
| Code dupliqué de régénération | Une méthode par classe, plafonnement mutualisé |
| Opérations répétitives sur l'argent | Opérateurs `+=` / `-=` |
| Trois classes dans un seul package | Découpage en `model`, `service`, `display` |
| Absence de gestion d'erreur | Exceptions explicites (niveau inconnu, poids négatif, classe nulle, inventaire initial trop lourd) |
| Champ `xp` modifiable depuis l'extérieur | Accès contrôlé par `gainXp` |

## 9. Fonctionnalités ajoutées

1. **Correction du bug de l'aventurier niveau 2** : les capacités changent désormais au passage de niveau.
2. **Nouvelle classe Gobelin (`GOBLIN`)** : capacités définies pour les niveaux 1 à 5 (voir tableau
   plus haut).
3. **Objets** : `Item` avec nom, description, poids et valeur ; méthode `sell` ; poids maximal du joueur.
4. **Affichage Markdown** (développé en TDD) :

```markdown
# Gnognak le Barbare

Joué par *Florian*

**Niveau :** 2 (XP totale : 20)

## Capacités
* INT : 2

## Inventaire
* Sword : Lame courte
* Shield
```

## 10. Choix de conception

- **Récompense trop lourde** : si l'objet tiré au niveau supérieur dépasse le poids maximal, il n'est pas
  ajouté, mais le passage de niveau et les capacités ne sont jamais bloqués.
- **Classe inconnue** : avec l'énumération, un joueur ne peut plus être créé avec une classe invalide
  (`AvatarClass.valueOf` lève une exception). L'ancien test de ce cas a donc été remplacé : c'est le seul
  test dont la logique a changé, car le cas qu'il vérifiait n'existe plus.
- **Gobelin niveau 5** : l'ATK vaut 4, conformément à l'énoncé du TP.
- **Immuabilité** : `Item` est immuable et `getInventory()` renvoie une copie.

## 11. Historique Git

L'historique suit les phases du TP :

```
test       : tests unitaires et couverture
mutation   : tests aux limites pour PIT
refactoring: une série de petits commits, tests verts à chaque étape
feature    : correctif niveau 2, gobelin, objets
test       : test d'approbation de l'affichage Markdown   (TDD, rouge)
feat       : implémentation de l'affichage Markdown       (TDD, vert)
```

---

**Auteur : BOUKHARI Mouaad**
