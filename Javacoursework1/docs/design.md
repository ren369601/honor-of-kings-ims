# Simple Design Document for Honor of Kings IMS (First Draft)

## 1. Design Idea and Structure

This coursework project is mainly a console-based management system for Honor of Kings. To avoid putting all code into `Main.java` and turning it into one huge messy class, I divided the project into four simple parts:

- `model`: basic data classes, used to store information about heroes, equipment, players, teams, and match records.
- `service`: business logic classes, such as combat simulation, equipment recommendation, ranking, authentication, and file storage.
- `util`: helper classes, such as `DataInitializer`, which creates the initial test data, and `InputHelper`, which handles console input.
- `Main.java`: mainly responsible for printing menus, receiving keyboard input, and calling service classes.

This structure is not very complicated, but it makes the project easier to read and explain.

---

## 2. Code Package Structure

```text
src/
  Main.java
  model/
    Person.java          // parent class for system users
    Admin.java           // administrator user
    Player.java          // normal player user
    Hero.java            // hero class
    Equipment.java       // equipment class
    Team.java            // team class
    MatchRecord.java     // match record class
    BattleReport.java    // combat result report
    Searchable.java      // search interface
    Reportable.java      // report output interface
    HeroType.java        // hero type enum
    MatchResult.java     // match result enum
    Role.java            // user role enum
    EquipmentType.java   // equipment type enum
  service/
    AuthenticationService.java // login validation
    GameDataManager.java       // central data add/search/edit/delete manager
    FileStorageService.java    // read and write TXT files
    RankingService.java        // leaderboard sorting
    CombatSimulator.java       // extra feature: combat simulation
    RecommendationEngine.java  // extra feature: equipment recommendation
  util/
    DataInitializer.java       // initial data
    InputHelper.java           // helper class to reduce console input errors
```

---

## 3. Core Object-Oriented Design

### User Inheritance: Person, Admin, and Player

I created an abstract class called `Person`. It stores the fields that all system users have, such as ID, name, password, and role.

Then `Admin` and `Player` both extend `Person`. An admin has full data-management permission, while a player can mainly view information and edit limited personal data. During login, the system can use a `Person` reference to store the successfully logged-in user, and then route the user to the correct menu. This shows inheritance and polymorphism.

### Relationship Design

- `Hero` and `Equipment`: this is an association relationship. A hero can use several equipment items, and equipment also stores attributes such as usage count and rating.
- `Team` and `Player`: a team contains a `List<Player>`. Players can still exist separately even if the team changes, so this is closer to aggregation.
- `MatchRecord`: it uses a `Map<Player, Hero>` to store which player picked which hero in a match. This makes it easier to connect players, heroes, and match data.

---

## 4. Interfaces and Enums

- `Searchable` interface: it has one method, `boolean matches(String keyword)`. Classes such as heroes, players, teams, and match records can implement this interface. When writing search logic, the system can call this method without caring too much about the exact object type.

- `Reportable` interface: it has one method, `String generateReport()`. It is used by classes that need to produce formatted report text, such as `BattleReport`.

- Strongly typed enums: I used enums for hero positions, match results, user roles, and equipment types. For example, hero types include mage, tank, assassin, warrior, archer, and support. Match results use `WIN` and `LOSS`. This is safer than using plain strings because it avoids spelling mistakes in the code.

---

## 5. Core Functions and Extra Algorithms

### File Storage

All data is stored in several `.txt` files under the `data/` folder. The main delimiter is `|`. When the program starts, it reads the text files and rebuilds object relationships in memory, such as which player belongs to which team and which equipment is connected to each hero.

When the user exits the program or changes data, the latest data is written back to the text files automatically. This satisfies the file I/O requirement and also makes the system more realistic.

### CombatSimulator (Extra Feature)

I added a turn-based combat simulator. Two heroes can fight with selected equipment. The hero with higher speed attacks first. Damage has a random variation between 0.85 and 1.15. The calculation also includes critical hit rate and dodge rate.

The battle stops when one hero loses all HP or when the round count reaches 20. Each round's combat log is stored and finally printed through a `BattleReport`.

### RecommendationEngine (Extra Feature)

The recommendation engine recommends equipment based on the hero type. For example, if the hero is a mage, the magic bonus of equipment has a higher weight. If the hero is a tank or support, health and defense bonuses are more important.

The main formula is:

```text
Recommendation Score = Attribute Match Score + Equipment Rating * 5 + Usage Count * 0.5
```

After calculating the score, the system sorts compatible equipment in descending order and recommends the top 3 items.

---

## 6. Defensive Programming and Error Handling

When users type input in the console, mistakes can happen easily. For example, a user may type letters when the system asks for a number, or type an invalid enum value. To avoid crashing, I used input checking and `try-catch` blocks in the menu flow.

For numeric input, `InputHelper` keeps asking until the user enters a valid number. For enum conversion errors, the system catches `IllegalArgumentException` and prints a warning message instead of exiting suddenly.

For file loading, `FileStorageService` also has defensive logic. If the `.txt` files are missing, empty, or incomplete, it can call `DataInitializer` to generate a default dataset and write it back into the `data/` folder. This prevents null pointer errors and makes the system easier to recover.

---

## 7. Short Summary

Overall, this design uses basic but clear Java OOP ideas. It includes inheritance, aggregation, association, interfaces, enums, collections, file I/O, exception handling, and several service classes. The system is still simple, but the structure is separated enough to show the main design decisions and support extra features like combat simulation and equipment recommendation.
