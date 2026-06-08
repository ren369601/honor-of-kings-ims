# Design Document for Honor of Kings IMS

## 1. Design Purpose

This project is an Information Management System for Honor of Kings. The main version is console-based, and an additional Java Swing GUI entry point is provided as an extension. The system manages admins, players, teams, heroes, equipment, match records, leaderboards, file persistence, combat simulation, and intelligent equipment recommendation.

The main design idea is to keep the presentation layer separate from the main business logic. `Main.java` handles console interaction, `GuiMain.java` handles Swing GUI interaction, while most real work is delegated to classes in the `model`, `service`, and `util` packages. This avoids putting every feature into one huge class and makes the system easier to explain.

## 2. Overall Folder Structure

```text
Javacoursework1/
  data/
    admins.txt
    players.txt
    heroes.txt
    equipment.txt
    teams.txt
    matches.txt
  docs/
    plan.md
    design.md
    test-cases.md
  src/
    Main.java
    GuiMain.java
    model/
    service/
    util/
```

The `data` folder stores persistent text files. The `docs` folder stores coursework documentation. The `src` folder stores all Java source code.

## 3. Source Code Package Structure

```text
src/
  Main.java
  GuiMain.java
  model/
    Person.java
    Admin.java
    Player.java
    Hero.java
    Equipment.java
    Team.java
    MatchRecord.java
    BattleReport.java
    Searchable.java
    Reportable.java
    Role.java
    HeroType.java
    EquipmentType.java
    MatchResult.java
  service/
    AuthenticationService.java
    GameDataManager.java
    FileStorageService.java
    RankingService.java
    CombatSimulator.java
    RecommendationEngine.java
  util/
    DataInitializer.java
    InputHelper.java
```

Each package has a clear responsibility:

- `model` contains the domain objects and shared types.
- `service` contains business logic and data processing.
- `util` contains helper classes that support the program.
- `Main.java` is the console presentation layer.
- `GuiMain.java` is the Swing GUI presentation layer.

## 4. Model Layer Design

### 4.1 User Classes

`Person` is the abstract parent class of system users. It stores common user fields such as ID, name, password, and role.

`Admin` extends `Person`. It represents an administrator account and has full data-management permissions.

`Player` extends `Person`. It represents a normal player account. A player has a level, wins, losses, a team reference, and a list of owned heroes.

This inheritance structure is useful during login. The system can first treat the logged-in user as a `Person`, and then decide whether to open the Admin menu or Player menu.

### 4.2 Game Data Classes

`Hero` stores hero information, including ID, name, type, attack, defense, health, difficulty, magic power, speed, compatible equipment, and equipped items.

`Equipment` stores equipment information, including ID, name, equipment type, attack bonus, magic bonus, defense bonus, health bonus, speed bonus, critical rate, dodge rate, price, usage count, and rating.

`Team` contains a list of players. This is an aggregation relationship because players can still exist as separate objects.

`MatchRecord` stores one match result. It includes the match date, two teams, result, and a `Map<Player, Hero>` to record each player's hero pick.

`BattleReport` stores the result of a combat simulation. It contains fighter names, winner name, total rounds, and detailed combat logs.

## 5. Interfaces and Enums

The system uses two simple interfaces:

```text
Searchable
  boolean matches(String keyword)

Reportable
  String generateReport()
```

`Searchable` is used by model objects that can be searched by keyword. `Reportable` is used by classes that can generate formatted report text, such as `BattleReport`.

The system also uses enums instead of plain strings:

- `Role`: `ADMIN`, `PLAYER`
- `HeroType`: `MAGE`, `TANK`, `ASSASSIN`, `WARRIOR`, `ARCHER`, `SUPPORT`
- `EquipmentType`: `ATTACK`, `DEFENSE`, `MAGIC`, `MOVEMENT`, `JUNGLE`
- `MatchResult`: `WIN`, `LOSS`

Using enums makes the code safer because the program does not depend on manually typed string values.

## 6. Service Layer Design

### 6.1 AuthenticationService

`AuthenticationService` checks the user ID and password. If the login is successful, it returns a `Person` object. `Main.java` then checks whether the user is an `Admin` or a `Player`.

### 6.2 GameDataManager

`GameDataManager` is the central data manager. It keeps the main lists of admins, players, teams, heroes, equipment, and match records. It provides methods for searching, adding, deleting, editing, and retrieving data.

It also calls `FileStorageService` to save changes, so most menu operations can update memory and file data together.

### 6.3 FileStorageService

`FileStorageService` is responsible for reading and writing the text files in the `data` folder:

```text
data/admins.txt
data/players.txt
data/heroes.txt
data/equipment.txt
data/teams.txt
data/matches.txt
```

The file format uses `|` as the main delimiter. Some fields store ID lists, such as hero IDs owned by a player or player IDs in a team. When loading data, this service rebuilds object references in memory.

If files are missing, empty, or incomplete, the service restores default data using `DataInitializer`. This prevents the program from starting with broken data.

### 6.4 RankingService

`RankingService` is used for leaderboard functions. It sorts players by win rate, level, or total matches. It also sorts equipment by a custom score based on power, rating, and usage count.

### 6.5 CombatSimulator

`CombatSimulator` is an extra feature. It simulates a turn-based fight between two heroes. The algorithm uses hero attributes, equipment bonuses, speed, random damage variation, critical hits, dodge rate, and a 20-round limit.

The result is returned as a `BattleReport`, which can print the full combat log.

### 6.6 RecommendationEngine

`RecommendationEngine` is another extra feature. It recommends compatible equipment for a selected hero. The scoring formula considers hero type, equipment attributes, rating, and usage count.

For example, mage heroes receive higher value from magic equipment, while tank and support heroes receive higher value from health and defense equipment. The system returns the top 3 compatible equipment items.

## 7. Utility Layer Design

`DataInitializer` creates the default dataset. It sets up admins, players, teams, heroes, equipment, and match records. It also connects players to teams, players to owned heroes, heroes to compatible equipment, and matches to hero picks.

`InputHelper` handles console input. It reduces crashes caused by invalid numeric input by repeatedly asking the user until a valid number is entered.

## 8. Console Menu Design

`Main.java` is the program entry point. It first shows a login screen. A user must log in before using the system.

After login, the system separates the workflow by role:

```text
Admin Menu
  Player lookup
  Team overview
  Hero details
  Equipment statistics
  Match history
  Leaderboard
  Launch Hero Combat Simulator
  Intelligent Equipment Recommendation
  Data management

Player Menu
  View my profile
  Edit my basic information
  View my match history
  Team overview
  Hero details
  Equipment statistics
  Leaderboard
  Launch Hero Combat Simulator
  Intelligent Equipment Recommendation
```

The Admin menu includes full data management. The Player menu allows viewing public information and editing only the player's own basic information.

## 9. GUI Extension Design

`GuiMain.java` is an independent Java Swing entry point for the same IMS. It does not replace the console version. Instead, it gives the project an additional graphical interface for the extra GUI requirement.

The GUI uses the same backend services as the console program:

```text
GuiMain.java
  -> AuthenticationService
  -> GameDataManager
  -> RankingService
  -> RecommendationEngine
  -> CombatSimulator
```

This means the GUI and console versions share the same model classes, business rules, and persistent data files. For example, both entry points load data through `GameDataManager`, and both save updates through `FileStorageService`.

The GUI provides:

- A Swing login window.
- Tabbed pages for players, teams, heroes, equipment, matches, leaderboards, recommendation, and combat simulation.
- Dialog-based search input.
- Admin-only player insertion from the GUI.
- Equipment recommendation and combat simulation through graphical controls.

This design keeps the GUI as a presentation-layer extension. The core business logic remains inside the service layer, so the project avoids duplicating algorithms between the console and GUI versions.

## 10. Data Flow

The basic data flow is:

```text
Program starts
  -> GameDataManager loads data
  -> FileStorageService reads data/*.txt
  -> objects are rebuilt in memory
  -> Main shows login menu
  -> user chooses a function
  -> Main calls service classes
  -> data changes are saved through FileStorageService
```

For example, when an admin edits a match record:

```text
Main.java
  -> GameDataManager finds the MatchRecord
  -> MatchRecord fields are updated
  -> GameDataManager.saveAllData()
  -> FileStorageService writes data/matches.txt
```

For the GUI version, the flow is very similar:

```text
GuiMain starts
  -> GameDataManager loads data
  -> Swing login window is shown
  -> user clicks a GUI button or tab
  -> GuiMain calls service classes
  -> result text is displayed in the output area
  -> changes are saved through FileStorageService
```

## 11. Object Relationships

The main object relationships are:

```text
Person
  -> Admin
  -> Player

Team
  -> List<Player>

Player
  -> Team
  -> List<Hero>

Hero
  -> List<Equipment> compatibleEquipment
  -> List<Equipment> equippedItems

MatchRecord
  -> Team teamA
  -> Team teamB
  -> Map<Player, Hero> heroPicks
```

These relationships show inheritance, association, aggregation, and collection usage.

## 12. Error Handling Design

The system uses defensive programming in several places:

- `InputHelper` catches invalid number input.
- Menu operations catch `IllegalArgumentException`.
- Enum conversion errors are caught in sensitive workflows such as match editing.
- `FileStorageService` catches file I/O errors.
- Empty or incomplete data files are detected and repaired through default initialization.
- GUI dialog operations catch invalid input and show warning dialogs instead of closing the program unexpectedly.

This means most invalid console inputs or broken data files should not crash the whole program.

## 13. Extra Credit Features

The project currently includes several strong extra features:

- Data persistence with text files.
- Turn-based combat simulation with detailed battle reports.
- Intelligent equipment recommendation based on hero type and equipment attributes.
- Java Swing GUI extension through `GuiMain.java`.

These features are connected to the console menu or GUI entry point, so they can be demonstrated directly during marking.

## 14. Design Summary

The project uses a clear but still simple Java design. The model layer stores data, the service layer handles logic, the util layer supports setup and input, `Main.java` controls console interaction, and `GuiMain.java` provides a Swing interface. The system demonstrates inheritance, interfaces, enums, collections, file I/O, exception handling, aggregation, association, and polymorphism.

The design is not overly complex, but it is organized enough to support all required coursework functions and several extra-credit features.
