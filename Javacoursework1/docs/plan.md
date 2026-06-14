# Project Plan - Honor of Kings Information Management System

## 1. Project Goal

The goal of this project is to build a Java-based Honor of Kings Information Management System. The system is designed for coursework demonstration, so it must not only provide useful management functions, but also clearly show object-oriented programming concepts such as inheritance, encapsulation, interfaces, polymorphism, collections, exception handling, file I/O, and enum usage.

The system is aimed at two main user groups:

- **Administrators**: users who manage players, heroes, equipment, teams, and match records. They can add, edit, delete, search, view statistics, save data, and use advanced functions.
- **Players**: users who mainly view their own information, browse public data, check rankings, view match history, launch the combat simulator, and use intelligent equipment recommendation.

The final project includes both a console version and a Swing GUI extension. The console version is the main coursework system, while the GUI version is an extra-credit presentation layer that reuses the same model and service classes.

## 2. Requirement Analysis

The system requirements are divided into core functions and extra-credit functions. The implementation plan is to build the data model first, then implement service logic, then connect the console menu, then add persistence, testing, documentation, and extra modules.

### 2.1 Core Functional Requirements

1. **User authentication and role routing**
   - The program must show a login screen before entering the main menu.
   - Admin and Player accounts must be authenticated with ID and password.
   - After successful login, Admin users enter the Admin menu and Player users enter the Player menu.

2. **Player detailed lookup**
   - Search a player by ID or name.
   - Display player ID, name, level, team, win rate, owned heroes, and related hero equipment.

3. **Team overview and statistics**
   - Search a team by ID or name.
   - Display members, average level, total matches, win rate, and top player.

4. **Hero details**
   - Search a hero by ID or name.
   - Display hero type, attack, defense, health, magic power, speed, compatible equipment, owners, pick count, and recommended equipment.

5. **Equipment statistics**
   - Display and rank equipment by a custom score.
   - Current ranking formula: `power score + rating * 10 + usage count * 1.5`.

6. **Match history**
   - Query match records by player or team.
   - Display date, two teams, result, and player-to-hero picks.

7. **Leaderboard**
   - Rank players by win rate, level, or total match count.
   - Use chained `Comparator` rules for sorting and tie-breaking.

8. **Admin data management**
   - Admin users can add, edit, and delete players, heroes, equipment, teams, and match records.
   - Player users must not access the data-management menu.

9. **Invalid input protection**
   - Use `InputHelper` to safely read numeric and text input.
   - Use `try-catch` blocks for enum conversion and date parsing.
   - Keep the program running when users enter invalid values.

10. **Text-file data persistence**
    - Store all persistent data in the project root `data/` folder.
    - Use `.txt` files and a custom `|` delimiter.
    - Load data on startup and save data after changes or normal exit.

### 2.2 Extra Credit Requirements

1. **Turn-based combat simulator**
   - Implemented in `service.CombatSimulator`.
   - Allows two heroes with selected equipment to fight for up to 20 rounds.
   - Uses speed order, random damage variation, critical hits, dodge chance, and detailed battle logs.

2. **Battle report generation**
   - Implemented in `model.BattleReport`.
   - Implements `Reportable` to produce formatted combat simulation output.

3. **Intelligent equipment recommendation**
   - Implemented in `service.RecommendationEngine`.
   - Scores compatible equipment based on hero type, item attributes, rating, and usage count.
   - Returns the top three recommended items.

4. **Swing GUI extension**
   - Implemented in `GuiMain.java`.
   - Provides a graphical login window and tabbed pages for players, teams, heroes, equipment, matches, leaderboards, recommendation, and combat simulation.

5. **Robust persistence recovery**
   - Implemented in `service.FileStorageService`.
   - If files are missing, empty, or seriously incomplete, the system restores default data from `DataInitializer`.

### 2.3 Step-by-Step Implementation Order

1. Create the package structure and core model classes.
2. Add interfaces and enums to make the model safer and more reusable.
3. Build default data with `DataInitializer`.
4. Implement service-layer business logic.
5. Build the console menu and role-based login.
6. Add file persistence and object reference recovery.
7. Add ranking, reporting, combat simulation, and recommendation.
8. Add GUI extension for extra credit.
9. Write test cases and verify the program through compilation and manual testing.
10. Finish documentation and AI-use evidence.

## 3. Java Concepts Used

This project intentionally maps Java concepts to concrete modules instead of only mentioning them generally.

- **Inheritance**
  - `Admin` and `Player` extend the abstract class `Person`.
  - This avoids repeated ID, name, password, and role fields.

- **Encapsulation**
  - Model fields are private.
  - Data is accessed through constructors, getters, setters, and controlled methods such as `addHero()`, `addMember()`, and `equipItem()`.

- **Interfaces**
  - `Searchable` defines `matches(String keyword)` for common keyword matching.
  - `Reportable` defines `generateReport()` for formatted report output.

- **Polymorphism**
  - `AuthenticationService.login()` returns a `Person` reference.
  - The menu layer checks whether the actual object is an `Admin` or `Player` and routes the user accordingly.
  - Classes implementing `Searchable` and `Reportable` can be handled through shared interface behavior.

- **Collections**
  - `ArrayList` stores players, heroes, equipment, teams, matches, and logs.
  - `LinkedHashMap` stores player-to-hero match picks.
  - `LinkedHashSet` stores admin permissions.
  - `Comparator` is used for player and equipment ranking.

- **Exception handling**
  - `InputHelper` prevents number-input crashes.
  - `try-catch` handles invalid enum and date input.
  - `try-with-resources` safely closes file streams in persistence logic.

- **File I/O**
  - `FileStorageService` uses `Path`, `Files`, `BufferedReader`, `BufferedWriter`, and UTF-8 encoding.
  - Object references are saved as IDs and rebuilt after loading.

- **Enums**
  - `Role`, `HeroType`, `EquipmentType`, and `MatchResult` replace hard-coded strings.
  - This reduces spelling mistakes and improves type safety.

## 4. Class Design

The system uses a layered class design. `model` classes store data and domain behavior, `service` classes handle business logic, `util` classes provide helper functions, and `Main.java` / `GuiMain.java` handle user interaction.

### 4.1 Root Entry Classes

- `Main.java`
  - Console entry point.
  - Shows login and role-based menus.
  - Calls services for search, management, ranking, simulation, recommendation, and persistence.

- `GuiMain.java`
  - Swing GUI entry point.
  - Provides graphical login and tabbed pages.
  - Reuses the existing service layer instead of duplicating business logic.

### 4.2 model Package

- `Person`
  - Abstract base class for system users.
  - Stores ID, name, password, and role.

- `Admin`
  - Extends `Person`.
  - Represents administrator users and stores permission information.

- `Player`
  - Extends `Person`.
  - Stores level, wins, losses, team, and owned heroes.

- `Hero`
  - Stores hero attributes such as type, attack, defense, health, magic power, and speed.
  - Manages compatible equipment and equipped items.

- `Equipment`
  - Stores equipment type, attribute bonuses, price, usage count, rating, critical rate, and dodge rate.
  - Provides scoring methods for ranking and recommendation.

- `Team`
  - Stores team members and team win/loss statistics.
  - Calculates average level, win rate, and overview report.

- `MatchRecord`
  - Stores match ID, date, two teams, match result, and player-to-hero picks.

- `BattleReport`
  - Stores combat simulator output.
  - Generates a formatted battle report through `Reportable`.

- `Searchable`
  - Common search interface used by multiple model classes.

- `Reportable`
  - Common report-output interface used by model and report classes.

- `Role`, `HeroType`, `EquipmentType`, `MatchResult`
  - Enum classes for role, hero type, equipment type, and match result.

### 4.3 service Package

- `GameDataManager`
  - Central in-memory data manager.
  - Provides search, add, edit, delete, query, and synchronization operations.
  - Coordinates saving through `FileStorageService`.

- `AuthenticationService`
  - Validates account ID and password.
  - Returns the matched `Person` object after successful login.

- `FileStorageService`
  - Loads and saves text files under the `data/` folder.
  - Rebuilds object relationships after loading.
  - Restores default data when persistent files are missing or invalid.

- `RankingService`
  - Sorts players and equipment by selected criteria.
  - Uses `Comparator` to implement ranking logic.

- `CombatSimulator`
  - Runs the turn-based hero battle algorithm.
  - Uses hero attributes and equipment bonuses to generate a `BattleReport`.

- `RecommendationEngine`
  - Recommends compatible equipment for a selected hero.
  - Uses hero type, equipment attributes, rating, and usage count to calculate recommendation scores.

### 4.4 util Package

- `DataInitializer`
  - Creates the default dataset.
  - Initializes admins, players, heroes, equipment, teams, matches, and their relationships.

- `InputHelper`
  - Wraps `Scanner`.
  - Provides safer input methods for text, integer, double, and confirmation values.

## 5. UML Draft

The UML draft is recorded in both Markdown and PNG form:

- `docs/uml-class-diagram.md`
- `docs/uml-class-diagram.png`

The UML describes the following main relationships:

- `Admin` inherits from `Person`.
- `Player` inherits from `Person`.
- `Person`, `Hero`, `Equipment`, `Team`, and `MatchRecord` implement `Searchable`.
- `Person`, `Hero`, `Equipment`, `Team`, `MatchRecord`, and `BattleReport` implement `Reportable`.
- `Team` aggregates multiple `Player` objects.
- `Player` is associated with multiple `Hero` objects.
- `Hero` is associated with multiple `Equipment` objects.
- `MatchRecord` connects two teams and a player-to-hero pick map.
- `Main` and `GuiMain` depend on the service layer.
- `GameDataManager` depends on `FileStorageService` for persistence.
- `FileStorageService` depends on `DataInitializer` for default recovery.

The Mermaid class diagram is kept in the Markdown file so it can be edited later. The PNG file is provided for easier final submission and marking.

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

Each text line represents one record. Fields are separated by `|`. List fields use `,`, and player-hero match pairs use `:`.

Object references are stored by ID and rebuilt during loading. For example:

- `players.txt` stores a player's team ID and owned hero IDs.
- `heroes.txt` stores compatible equipment IDs.
- `teams.txt` stores team member player IDs.
- `matches.txt` stores team IDs and player-to-hero pick pairs.

When the program starts, `FileStorageService.loadAllData()` reads the text files, creates model objects, builds ID maps, and reconnects references. When the program saves data, `FileStorageService.saveAllData()` converts the current object state back into text records.

If persistent files are missing, empty, or seriously incomplete, the system uses `DataInitializer` to generate a safe default dataset and writes it back to the `data/` folder.

## 7. AI Usage Plan

AI is used as a development assistant, not as an automatic replacement for human work. The project uses simulated AI agent roles so each AI interaction has a clear purpose and boundary.

### 7.1 Architect Agent

Allowed assistance:

- Analyze the coursework requirements.
- Suggest package structure and class relationships.
- Recommend inheritance, interfaces, enums, and UML layout.
- Review whether the architecture matches OOP requirements.

Human control:

- Decide which architecture suggestions are accepted.
- Remove unused or over-complex design ideas.
- Keep the final structure explainable for coursework marking.

### 7.2 Implementation Agent

Allowed assistance:

- Generate focused Java classes or methods.
- Complete model constructors, getters, setters, and validation.
- Implement service-layer logic such as persistence, ranking, combat simulation, and recommendation.
- Help connect functions to the console or GUI menu.

Human control:

- Compile the code after integration.
- Read and adjust generated source code.
- Fix mismatches between generated code and existing classes.
- Avoid accepting incomplete features that are not connected to the real user workflow.

### 7.3 Testing/Reviewer Agent

Allowed assistance:

- Review possible bugs and runtime risks.
- Design manual test cases.
- Check invalid input, enum conversion, data compatibility, and persistence recovery.
- Help document regression failures and fixes.

Human control:

- Run the program manually.
- Record actual results.
- Keep failed test cases when they show a real repair process.
- Confirm the final program compiles and starts correctly.

## 8. Prompt Strategy

The prompt strategy is to avoid one huge request such as "use AI to write the whole project." Instead, prompts are written as small, role-based, verifiable tasks.

High-quality prompts in this project follow these rules:

1. **State the agent role**
   - Example: Java Architect Agent, Java Implementation Agent, Testing/Reviewer Agent.

2. **Limit the task scope**
   - One prompt should focus on one class, one method, one feature, one test set, or one document section.

3. **Mention existing package names**
   - Prompts include package names such as `model`, `service`, and `util` so generated code fits the project.

4. **List exact method names or file names**
   - Examples include `FileStorageService`, `loadAllData()`, `saveAllData()`, `RecommendationEngine`, and `CombatSimulator`.

5. **Require complete code when code is needed**
   - Implementation prompts ask for complete Java source code or complete method code without placeholders.

6. **Ask for defensive handling**
   - Prompts explicitly mention invalid input, `try-catch`, `IOException`, enum conversion, and default data recovery.

7. **Verify AI output**
   - Every important AI-generated part is checked by compilation, source review, menu testing, data-file inspection, or manual test cases.

The actual prompt records are stored in `ai/prompts.md`. They are written in chronological order and linked to related Git commits where possible.

## 9. Development Timeline

1. **Stage 1: Requirement reading and project setup**
   - Read the coursework PDF.
   - Inspect the project directory.
   - Create the initial package structure.

2. **Stage 2: Model layer construction**
   - Build `Person`, `Admin`, `Player`, `Hero`, `Equipment`, `Team`, and `MatchRecord`.
   - Add encapsulation, constructors, getters, setters, validation, and basic domain methods.

3. **Stage 3: Interfaces and enums**
   - Add `Searchable` and `Reportable`.
   - Add `Role`, `HeroType`, `EquipmentType`, and `MatchResult`.

4. **Stage 4: Initial data setup**
   - Create `DataInitializer`.
   - Generate enough default data to satisfy the requirement.
   - Build relationships among players, teams, heroes, equipment, and matches.

5. **Stage 5: Core service layer**
   - Implement `GameDataManager`.
   - Implement search, query, add, edit, delete, and synchronization operations.

6. **Stage 6: Authentication and menu routing**
   - Implement `AuthenticationService`.
   - Add Admin and Player menus in `Main.java`.

7. **Stage 7: Persistence**
   - Implement `FileStorageService`.
   - Save and load all system data from text files.
   - Rebuild object references on startup.

8. **Stage 8: Ranking and report output**
   - Implement player leaderboard.
   - Implement equipment statistics and ranking.
   - Use `Reportable` where formatted report output is needed.

9. **Stage 9: Extra-credit features**
   - Implement `CombatSimulator`.
   - Implement `BattleReport`.
   - Implement `RecommendationEngine`.
   - Connect extra features to the console menu.

10. **Stage 10: GUI extension**
    - Implement `GuiMain.java`.
    - Add graphical login, tabs, recommendation, and combat simulation.

11. **Stage 11: Testing and regression repair**
    - Write manual test cases in `docs/test-cases.md`.
    - Record the RecommendationEngine routing defect as TC11.
    - Verify the repair as TC12.
    - Expand coverage to GUI startup and object-reference recovery.

12. **Stage 12: Final documentation and submission**
    - Write `README.md`.
    - Write `docs/design.md`.
    - Update `docs/plan.md`.
    - Provide UML in Markdown and PNG form.
    - Record AI prompts, agent log, reflection, and Git history.

## 10. Testing Plan

The testing plan is documented in `docs/test-cases.md`. The current test suite includes 21 manual test cases.

Core test coverage includes:

- User role authentication.
- Failed login rejection.
- Player permission boundary.
- Searchable interface polymorphism.
- Player detailed lookup.
- Team operational statistics.
- Hero details and compatible equipment.
- Equipment leaderboard sorting.
- Match history query.
- Admin data insertion.
- Match editing.
- Match result enum error recovery.
- Data persistence verification.
- Object reference recovery after restart.
- Empty or damaged data recovery.
- Invalid console input robustness.
- Delete-player relationship synchronization.

Extra-credit and regression test coverage includes:

- Turn-based combat simulation.
- Battle report generation.
- Intelligent equipment recommendation.
- RecommendationEngine routing failure recorded as TC11.
- RecommendationEngine routing repair verified as TC12.
- Console and GUI entry point regression verification.

The planned verification methods are:

- Compile all source files with `javac`.
- Run `java -cp out Main` for the console version.
- Run `java -cp out GuiMain` for the GUI version.
- Test both Admin and Player accounts.
- Inspect `data/*.txt` after add, edit, delete, and exit operations.
- Keep actual results in the test-case document.

## 11. Risk Analysis

1. **Risk: AI-generated code may contain hidden bugs**
   - Mitigation: Compile after integration, inspect source code, run manual test cases, and keep Git commits small.

2. **Risk: A service class may exist but not be connected to the menu**
   - Mitigation: Test real console and GUI workflows, not only individual classes. TC11 and TC12 record this exact regression and repair.

3. **Risk: Persistence files may be missing, empty, or corrupted**
   - Mitigation: `FileStorageService` checks required data and restores defaults through `DataInitializer` when needed.

4. **Risk: Console input may crash the program**
   - Mitigation: Use `InputHelper`, `try-catch`, and repeated prompts for numeric, enum, and date input.

5. **Risk: Object references may break after deletion**
   - Mitigation: Delete methods in `GameDataManager` clean related team, hero, equipment, and match references.

6. **Risk: Object references may not rebuild correctly after restart**
   - Mitigation: Store relationships by ID, rebuild them through ID maps, and test recovery after restarting the program.

7. **Risk: GUI duplicates business logic**
   - Mitigation: `GuiMain.java` uses the same model and service classes as `Main.java`.

8. **Risk: Documentation may drift away from implementation**
   - Mitigation: Update `plan.md`, `design.md`, `README.md`, `test-cases.md`, and UML after major implementation changes.

## 12. Final Reflection Placeholder

The final reflection is stored in `ai/reflection.md`. It answers the required reflection questions about AI usage, helpful prompts, incomplete AI output, verification methods, human-fixed bugs, Java concepts learned, remaining unclear concepts, project difficulty, independently written parts, and AI-assisted parts.

Key reflection points planned for final submission:

- AI was used through different roles: Architect Agent, Implementation Agent, and Testing/Reviewer Agent.
- AI helped with code generation, service design, testing documentation, and English documentation polishing.
- Human work included requirement understanding, project organization, manual debugging, menu testing, Git management, and final decision-making.
- Some bugs were discovered or fixed by human review, such as the `BattleReport` interface issue and the missing `RecommendationEngine` menu routing.
- The final project is a combination of human planning, manual testing, and AI-assisted implementation.

Final submission checklist:

- Source code compiles successfully with `javac`.
- `README.md` explains compile and run steps.
- `docs/design.md` explains the system design.
- `docs/plan.md` follows the required 12-section structure.
- `docs/test-cases.md` contains at least 10 test cases.
- `docs/uml-class-diagram.md` records the editable UML diagram.
- `docs/uml-class-diagram.png` provides the image version of the UML diagram.
- `ai/prompts.md` records AI prompt usage.
- `ai/agent-log.md` records multi-agent AI interaction evidence.
- `ai/reflection.md` records final reflection.
- `git-history.txt` exports commit history.
