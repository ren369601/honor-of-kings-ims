# Project Plan - Honor of Kings Information Management System

## 1. Project Goal

The goal of this project is to build a Java console-based Information Management System for Honor of Kings. The system manages players, administrators, heroes, equipment, teams, and match records while demonstrating core Object-Oriented Programming concepts required by the coursework.

The final system supports two user roles:

- **Admin**: Can log in, view all reports, and manage players, heroes, equipment, teams, and match records.
- **Player**: Can log in, view personal information, edit basic profile information, browse public system data, view rankings, launch combat simulation, and use intelligent equipment recommendation.

The project is developed with AI assistance, but the work is split into small tasks. Each generated part is reviewed, integrated, compiled, and tested manually before being accepted.

## 2. Requirement Analysis

### 2.1 Core Functional Requirements

1. **User authentication and role routing**
   - Implement login before showing the main menu.
   - Authenticate both Admin and Player accounts.
   - Route successful users to different menus based on their actual runtime type.

2. **Player detailed lookup**
   - Search a player by ID or name.
   - Display player profile, team name, level, win rate, owned heroes, and hero equipment details.

3. **Team overview and statistics**
   - Search a team by ID or name.
   - Display team members, average level, total matches, win rate, and top player.

4. **Hero details**
   - Search a hero by ID or name.
   - Display hero type, attack, defense, health, magic power, speed, compatible equipment, owners, pick count, and recommended equipment.

5. **Equipment statistics**
   - Rank equipment by a custom score.
   - Current formula: `power score + rating * 10 + usage count * 1.5`.

6. **Match history**
   - Query recent matches by player or team.
   - Display date, opponent, result, and selected hero information.

7. **Leaderboard**
   - Rank players by win rate, level, or total match count.
   - Apply tie-breaking rules using chained `Comparator` logic.

8. **Admin data management**
   - Allow Admin users to add, edit, and delete players, heroes, equipment, teams, and match records.
   - Player users cannot access the data-management menu.

9. **Exception handling and invalid input protection**
   - Use `InputHelper` to repeatedly ask for valid numeric input.
   - Use `try-catch` blocks for enum and date parsing.
   - Keep the program running when the user enters invalid data.

10. **Text-file data persistence**
    - Store data in the project root `data/` folder.
    - Use `.txt` files and a custom `|` delimiter.
    - Load data on startup and save data after changes or normal exit.

### 2.2 Extra Credit Features

1. **Turn-based combat simulator**
   - Implemented in `service.CombatSimulator`.
   - Allows two heroes with selected equipment to fight for up to 20 rounds.
   - Uses random damage variation, speed order, critical hits, dodge chance, and a detailed battle log.

2. **Battle report generation**
   - Implemented in `model.BattleReport`.
   - Uses the `Reportable` interface to format combat simulation output.

3. **Intelligent equipment recommendation**
   - Implemented in `service.RecommendationEngine`.
   - Scores compatible equipment based on hero type, item attributes, rating, and usage count.
   - Returns the top three recommended items.

4. **Robust persistence recovery**
   - Implemented in `service.FileStorageService`.
   - If files are missing, empty, or incomplete, the system restores default data through `DataInitializer`.

5. **AI process documentation**
   - AI prompts are recorded in `ai/prompts.md`.
   - Additional AI review and reflection documents are planned for final submission.

## 3. Java Concepts Used

- **Inheritance**: `Admin` and `Player` extend the abstract `Person` class.
- **Interfaces**: `Searchable` standardizes keyword matching, and `Reportable` standardizes report generation.
- **Polymorphism**: Login returns a `Person` reference, then runtime type checks route users to Admin or Player menus.
- **Encapsulation**: Model fields are private and accessed through getters, setters, and controlled methods.
- **Aggregation**: `Team` contains a list of `Player` objects.
- **Association**: `Player` owns heroes, `Hero` connects to equipment, and `MatchRecord` connects teams, players, and heroes.
- **Collections**: `ArrayList`, `LinkedHashMap`, `LinkedHashSet`, and `Comparator` are used throughout the system.
- **Enums**: `HeroType`, `EquipmentType`, `MatchResult`, and `Role` remove string hard-coding.
- **Exception handling**: `try-catch` and try-with-resources are used to handle invalid input and file I/O.
- **File I/O**: `BufferedReader`, `BufferedWriter`, `Files`, `Path`, and UTF-8 encoding are used for persistence.

## 4. Package and Class Design

### 4.1 Root Entry

- `Main.java`
  - Starts the program.
  - Shows login and menus.
  - Calls service classes to perform business operations.
  - Handles console workflow for lookup, editing, ranking, simulator, and recommendation.

### 4.2 model Package

- `Person`
  - Abstract base class for system users.
  - Stores ID, name, password, and role.

- `Admin`
  - Extends `Person`.
  - Stores administrator permissions.

- `Player`
  - Extends `Person`.
  - Stores level, wins, losses, team, and owned heroes.

- `Hero`
  - Stores hero attributes and equipment relationships.
  - Supports equipment compatibility and combat power calculation.

- `Equipment`
  - Stores item bonuses, price, rating, usage count, critical rate, and dodge rate.
  - Supports ranking score calculation.

- `Team`
  - Stores team members and team match statistics.
  - Calculates average level, win rate, and top player.

- `MatchRecord`
  - Stores match date, two teams, result, and player-hero picks.

- `BattleReport`
  - Stores combat simulator result and formatted battle logs.

- `Searchable`
  - Common search interface.

- `Reportable`
  - Common report-generation interface.

- `HeroType`, `EquipmentType`, `MatchResult`, `Role`
  - Strongly typed enums for system states.

### 4.3 service Package

- `GameDataManager`
  - Central in-memory data manager.
  - Provides search, add, edit, delete, and query operations.
  - Coordinates persistence through `FileStorageService`.

- `AuthenticationService`
  - Validates account ID and password.

- `FileStorageService`
  - Loads and saves all data files under `data/`.
  - Rebuilds object references after loading.

- `RankingService`
  - Provides player and equipment leaderboards.

- `CombatSimulator`
  - Runs the turn-based hero battle algorithm.

- `RecommendationEngine`
  - Recommends top compatible equipment for a selected hero.

### 4.4 util Package

- `DataInitializer`
  - Creates default system data.
  - Provides enough initial teams, players, heroes, equipment, and matches.

- `InputHelper`
  - Wraps `Scanner`.
  - Provides safe text, integer, decimal, and confirmation input methods.

## 5. UML Relationship Plan

The class diagram is recorded in `docs/uml-class-diagram.md`.

Main relationships:

- `Admin` inherits from `Person`.
- `Player` inherits from `Person`.
- `Person`, `Hero`, `Equipment`, `Team`, and `MatchRecord` implement `Searchable`.
- `Person`, `Hero`, `Equipment`, `Team`, `MatchRecord`, and `BattleReport` implement `Reportable`.
- `Team` aggregates multiple `Player` objects.
- `Player` is associated with multiple `Hero` objects.
- `Hero` is associated with multiple `Equipment` objects.
- `MatchRecord` is associated with two teams and a player-to-hero pick map.
- `Main` depends on service classes and `InputHelper`.

## 6. Data Design

Persistent data is stored in the project root `data/` folder:

- `data/admins.txt`
- `data/players.txt`
- `data/heroes.txt`
- `data/equipment.txt`
- `data/teams.txt`
- `data/matches.txt`

The current default dataset includes:

- 2 administrators
- 15 players
- 15 heroes
- 20 equipment items
- 3 teams
- 10 match records

Each record is stored on one line. Fields are separated by `|`. List fields use `,`, and player-hero match pairs use `:`.

Object references are saved by ID and restored during loading. For example, `players.txt` stores owned hero IDs, and `FileStorageService` reconnects those IDs to actual `Hero` objects after loading `heroes.txt`.

## 7. Development Timeline

1. **Stage 1: Requirement reading and project setup**
   - Read the coursework PDF.
   - Inspect the project directory.
   - Create the initial package structure.

2. **Stage 2: Model layer construction**
   - Build `Person`, `Admin`, `Player`, `Hero`, `Equipment`, `Team`, and `MatchRecord`.
   - Add enums and interfaces.

3. **Stage 3: Initial data setup**
   - Create `DataInitializer`.
   - Generate enough default data to satisfy the requirement.

4. **Stage 4: Core service layer**
   - Implement `GameDataManager`.
   - Implement search, query, add, edit, and delete operations.

5. **Stage 5: Authentication and menu routing**
   - Implement `AuthenticationService`.
   - Add Admin and Player menus in `Main.java`.

6. **Stage 6: Persistence**
   - Implement `FileStorageService`.
   - Save and load all system data from text files.
   - Rebuild object references on startup.

7. **Stage 7: Reporting and ranking**
   - Implement player leaderboard.
   - Implement equipment statistics and ranking.

8. **Stage 8: Extra features**
   - Implement `CombatSimulator`.
   - Implement `BattleReport`.
   - Implement `RecommendationEngine`.
   - Connect both extra features to the console menu.

9. **Stage 9: Testing and regression repair**
   - Write manual test cases in `docs/test-cases.md`.
   - Record the RecommendationEngine routing defect as TC11.
   - Verify the repair as TC12.
   - Expand test coverage to 20 cases.

10. **Stage 10: Final documentation**
    - Write `README.md`.
    - Write `docs/design.md`.
    - Write `docs/uml-class-diagram.md`.
    - Record AI prompts in `ai/prompts.md`.
    - Prepare final AI log, reflection, and Git history export.

## 8. Testing Plan

The testing plan is documented in `docs/test-cases.md`.

Current test coverage includes:

- User role authentication
- Searchable interface polymorphism
- Data persistence
- Player detailed lookup
- Team operational statistics
- Equipment leaderboard sorting
- Admin data insertion
- Combat simulator
- Invalid input robustness
- Empty data recovery
- RecommendationEngine routing defect
- RecommendationEngine routing fix
- Failed login rejection
- Player permission boundary
- Match editing
- Match result enum recovery
- Cascading deletion synchronization
- Equipment compatibility filtering
- Match history query
- Object reference recovery after restart

## 9. Risk Analysis

1. **Risk: AI-generated code may contain hidden bugs**
   - Mitigation: Compile after integration, inspect source code, and run manual test cases.

2. **Risk: Persistence files may be missing or corrupted**
   - Mitigation: `FileStorageService` checks required data and restores defaults if needed.

3. **Risk: Console input may crash the program**
   - Mitigation: Use `InputHelper` and try-catch logic for numeric, enum, and date inputs.

4. **Risk: Object references may break after deletion**
   - Mitigation: Delete methods in `GameDataManager` clean related team, hero, equipment, and match references.

5. **Risk: Documentation may drift away from implementation**
   - Mitigation: Update `plan.md`, `design.md`, `README.md`, and test cases after major implementation changes.

## 10. Final Submission Checklist

- Source code compiles successfully with `javac`.
- `README.md` explains compile and run steps.
- `docs/design.md` explains the design.
- `docs/plan.md` matches the final implementation.
- `docs/test-cases.md` contains at least 10 test cases.
- `docs/uml-class-diagram.md` records the class diagram.
- `ai/prompts.md` records AI prompt usage.
- `ai/agent-log.md` records AI-assisted development steps.
- `ai/reflection.md` records human review and reflection.
- `git-history.txt` exports commit history.

