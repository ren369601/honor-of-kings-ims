

# plan.md (AI-Assisted Information Management System for Honor of Kings - Project Plan)

## 1. Project Goal
[cite_start]This project aims to design and implement an "AI-Assisted Information Management System (IMS) for Honor of Kings" based on Java Object-Oriented Programming (OOP) technologies[cite: 30, 41]. [cite_start]The system serves two core user roles[cite: 149]:
* [cite_start]**Player**: Can log in to view and edit personal assets/profiles, and browse match histories, public leaderboards, and team statistics[cite: 143, 144, 145, 146, 147].
* [cite_start]**Admin**: Has maximum management permissions over all data, and is responsible for maintaining and updating teams, players, heroes, equipment, and match records[cite: 137, 153].

This project will be completed with the assistance of CODEX (AI Agent) through human-led architecture planning, iterative step-by-step coding, and strict code review and testing. [cite_start]The goal is to balance high-quality Java software engineering design with responsible AI academic practice[cite: 12, 16].

---

## 2. Requirement Analysis
[cite_start]To achieve the highest grade band (Grade A, 16-20 marks), the system will fully implement 8 core functions and include 4 high-quality extra credit features[cite: 360, 426, 431]:

### 2.1 Core Functions and Implementation Solutions
1. [cite_start]**Authentication**: Implement an `AuthenticationService`[cite: 68, 69]. [cite_start]It features built-in login and logout logic and returns an `Admin` or `Player` reference based on the user type (demonstrating Polymorphism)[cite: 75, 149].
2. [cite_start]**Player Lookup**: Supports searching players by ID or name[cite: 87]. [cite_start]Through composition/association relationships, it prints cascading data: Player -> Corresponding Team -> Owned Heroes -> Currently equipped items (at least 2 items per hero)[cite: 72, 75, 88, 89, 93, 94].
3. [cite_start]**Team Overview**: Supports searching teams by ID or name[cite: 96]. [cite_start]It dynamically calculates and displays the team name, all members, average level, total matches played, overall win rate, and identifies the top player within the team[cite: 97, 98, 99, 100, 101, 102].
4. **Hero Details**: Search heroes by name to display hero name, type, base stats, and compatible equipment lists. [cite_start]It will also link with the smart recommendation engine feature[cite: 104, 105, 106, 107, 108, 109].
5. [cite_start]**Equipment Statistics**: Rank and score items based on a custom scoring formula[cite: 111, 116]. [cite_start]The formula design is: $Score = (UsageCount \times 0.4) + (WinRateContribution \times 100 \times 0.6)$, dynamically displayed using `TreeMap` or `Collections.sort()`[cite: 75, 112, 115].
6. [cite_start]**Match History**: Retrieve the last N matches for a specific player or team, displaying the opponent, date, result, and heroes picked, while calculating the pick rate and win rate of those heroes[cite: 119, 120, 121, 122, 123, 127, 128].
7. [cite_start]**Leaderboard**: Supports ranking top players by win rate, level, or number of matches[cite: 130, 131, 132, 133]. [cite_start]**Tie-breaking strategy**: If scores are identical, players are prioritized by level in descending order; if levels are also identical, they are sorted by registered ID in ascending order[cite: 135].
8. [cite_start]**Data Management**: Use permission control to intercept write operations from non-admin users[cite: 153]. [cite_start]Throw a custom `DuplicateKeyException` when adding a duplicate ID, and a `RecordNotFoundException` when deleting non-existent data[cite: 75].

### 2.2 Extra Credit Features (High Score Guarantee)
1. [cite_start]**Data Persistence (Feature 10.4)**: Instead of using pure hard-coding, system data will be saved in `JSON` or `CSV` files[cite: 75, 371]. [cite_start]Data will be auto-loaded during program startup and auto-saved upon exit via a `FileStorageService`, fully handling `IOException`[cite: 69, 75].
2. [cite_start]**Recommendation Engine (Feature 10.2)**: Based on item win-rate statistics and hero types (e.g., recommending high-defense items for Tanks), a `RecommendationEngine` will be implemented to dynamically generate build recommendations[cite: 69, 365, 366].
3. [cite_start]**Turn-Based Combat Simulator (Feature 10.1)**: Implement a `CombatSimulator`[cite: 69, 362]. [cite_start]Given two heroes and their current equipment, it will execute a turn-based battle based on base attack, defense, and critical hit rate (using random numbers), generating a detailed text combat report in the console[cite: 363, 364].
4. **Advanced AI Reflection (Feature 10.5)**: When developing leaderboard sorting, CODEX will separately play the roles of the Implementation Agent (using traditional Comparators) and the Refactoring Agent (using Java 8 Stream sorting). [cite_start]A horizontal comparison of readability and performance will be documented in `reflection.md`[cite: 377, 378].

---

## 3. Java Concepts Used
* [cite_start]**Inheritance**: `Player` and `Admin` extend the abstract class `model.Person` to share common user attributes[cite: 66, 72].
* [cite_start]**Interface**: Design `Searchable<T>` (for standardized fuzzy searches) and `Persistable` (for standard `save/load` operations)[cite: 75].
* [cite_start]**Polymorphism**: System users are stored universally using `Map<String, model.Person>`[cite: 75]. [cite_start]Upon successful login, console menu access permissions are distributed based on the actual dynamic type of `model.Person`[cite: 75, 153].
* [cite_start]**Encapsulation**: All attributes in Model classes are set to `private`, with access strictly controlled via appropriate Getter/Setter methods[cite: 75].
* **Collections**: `HashMap` is used for efficient O(1) lookups; `ArrayList` stores match records; [cite_start]`TreeSet` handles dynamic tie-breaking for leaderboards[cite: 75].
* [cite_start]**Exception Handling**: Use `try-with-resources` to guarantee file stream closure [cite: 75][cite_start], and use `Scanner.hasNextInt()` to gracefully intercept and retry invalid console inputs[cite: 75].
* [cite_start]**Enums**: Design `HeroType`, `EquipmentType`, and `MatchResult` to standardize state data[cite: 75].

---

## 4. Class Design
[cite_start]The project will strictly adopt a clean package structure to prevent code bloating in a single class[cite: 78, 296, 298]:
* [cite_start]**`model/` (Data Models)**: `model.Person`, `Player`, `Admin`, `Hero`, `Equipment`, `Team`, `MatchRecord`[cite: 306, 307, 308, 309, 310, 311, 312, 313].
* [cite_start]**`service/` (Business Logic)**: `GameDataManager`, `AuthenticationService`, `SearchService`, `RankingService`, `FileStorageService`[cite: 314, 315, 316, 317, 318, 319].
* [cite_start]**`util/` (Utility Helpers)**: `InputHelper`, `DataInitializer`[cite: 320, 321, 322].

---

## 5. UML Relationship Layout
* [cite_start]`Player` and `Admin` ───► Inheritance ───► `model.Person` [cite: 72]
* [cite_start]`Team` ───* Aggregation (1-to-Many) ───► `Player` [cite: 75]
* [cite_start]`Player` ───* Association (1-to-Many) ───► `Hero` [cite: 72]
* [cite_start]`Hero` ───* Association (1-to-Many) ───► `Equipment` [cite: 72]
* [cite_start]`MatchRecord` ───► Association ───► `Team` and `Hero` [cite: 66]

---

## 6. Data Design
[cite_start]System initial data will be stored in CSV format within the `data/` directory, strictly exceeding the minimum assignment requirements[cite: 75, 81]:
* [cite_start]**Teams**: 3 teams, each containing 5 players[cite: 81].
* [cite_start]**Players**: 15 players total (exceeds the minimum of 10), each owning at least 3 heroes[cite: 81].
* [cite_start]**Heroes**: 18 heroes total (exceeds the minimum of 15), covering 5 enum types[cite: 81].
* [cite_start]**Equipment**: 22 items total (exceeds the minimum of 20)[cite: 81].
* [cite_start]**Match Records**: 12 match records total (exceeds the minimum of 10)[cite: 81].

---

## 7. AI Usage Plan
I will divide CODEX into three independent agent roles. [cite_start]Full-project single-prompt black-box code generation is strictly forbidden[cite: 195, 196]:
1. [cite_start]**Architect Agent**: Responsible for verifying class designs, offering decoupling suggestions, and reviewing UML, outputting concepts and pseudocode only[cite: 198].
2. [cite_start]**Implementation Agent**: Provides precise code snippets for highly specific, atomic methods (e.g., CSV single-line parsing, double-condition sorting Comparators)[cite: 199, 473].
3. [cite_start]**Testing/Reviewer Agent**: Conducts defensive reviews, specifically looking for `NullPointerException`, unclosed file streams, and memory consistency bugs during cascading deletions[cite: 200, 473].

---

## 8. Prompt Strategy
[cite_start]To ensure CODEX outputs high-quality code matching the assignment rubric, I will follow these prompt-writing principles[cite: 472]:
1. [cite_start]**Define Context and Role**: Explicitly declare the AI role and project background constraints[cite: 168, 171].
2. **Small Steps, High Cohesion**: Never let AI generate massive feature blocks at once. [cite_start]Code requests are controlled at the single-method level[cite: 465, 473].
3. [cite_start]**Enforce Defensive Programming**: Prompts will require the AI to handle `null` inputs and extreme boundary conditions, throwing appropriate standard Java exceptions[cite: 75, 473].
4. [cite_start]**Human-AI Critical Verification**: Manually review all AI-generated code to ensure complete understanding before integrating it and writing unit tests[cite: 12, 62, 419].

---

## 9. Development Timeline
* [cite_start]**Stage 1**: Read requirements, create Git repository, write and commit this initial version of `plan.md`[cite: 288].
* [cite_start]**Stage 2**: Ask Architect Agent for design feedback; manually create local `model` base class structures[cite: 288].
* [cite_start]**Stage 3**: Implement model classes and initial CSV data setup, using CODEX to help write CSV text parsing loops[cite: 288].
* [cite_start]**Stage 4**: Implement the main console menu loop system and solve core lookup features for players and teams[cite: 288].
* [cite_start]**Stage 5**: Implement multi-role authentication and Admin/Player permission interceptors[cite: 288].
* [cite_start]**Stage 6**: Implement file data saving persistence, leaderboard tie-breaking logic, and advanced equipment ranking[cite: 288].
* **Stage 7**: Develop extra credit items (Combat Simulator, Build Recommendation Engine). [cite_start]Use Testing/Reviewer Agent to find and fix bugs[cite: 288].
* **Stage 8**: Complete 10+ manual test case forms, write `prompts.md`, `agent-log.md`, and `reflection.md`. [cite_start]Export Git history and pack for submission[cite: 288].

---

## 10. Testing Plan
[cite_start]The system must pass at least 10 key test cases covering normal, abnormal, and boundary scenarios before final submission[cite: 336, 338]:
1. [cite_start]**TC01: Authentication Success** — Input correct Admin credentials, expecting all management menus to unlock[cite: 149, 153].
2. [cite_start]**TC02: Authorization Interception** — A Player user attempts to execute data deletion methods, expecting the system to gracefully deny access[cite: 153].
3. [cite_start]**TC03: Player Lookup Boundary Test** — Search for a non-existent player ID, expecting the system to show a clean "Player not found" message instead of crashing[cite: 75, 87].
4. [cite_start]**TC04: Full Equipment Limit Test** — Attempt to equip a 7th item onto a hero, expecting system interception with an item slot full warning[cite: 81].
5. [cite_start]**TC05: Equipment Ranking Correctness** — View the equipment stats leaderboard, expecting sorted results to match manual formula calculations exactly[cite: 111, 117].
6. [cite_start]**TC06: Leaderboard Tie-Breaking Test** — Setup players with identical win rates, expecting stable sorted output based on level and ID[cite: 135].
7. [cite_start]**TC07: File Loading Exception Tolerance** — Purposefully corrupt a single row format in the CSV file, expecting the system to throw an exception, skip the broken line, and load the rest without crashing[cite: 75].
8. [cite_start]**TC08: Data Cascading Deletion Test** — Admin deletes an equipment item, expecting that item to disappear automatically from all hero equipment slots[cite: 137, 214].
9. [cite_start]**TC09: Combat Simulation Boundary Test** — Put two level-1 equipmentless heroes into combat, expecting stats calculations to add/subtract correctly and declare a winner[cite: 363, 364].
10. [cite_start]**TC10: Recommendation Type Match Test** — Click recommended items for a MAGE hero, expecting all recommended core items to belong to the spell/magic item enum types[cite: 75, 366].

---

## 11. Risk Analysis
* **Risk 1: CODEX code contains hidden bugs**: Never blindly trust AI. [cite_start]All Collection properties in model classes (e.g., `getOwnedHeroes()`) will return using `Collections.unmodifiableList()` to protect encapsulation[cite: 62, 75].
* **Risk 2: Single commit contains massive code changes, failing the minimum Git rubric criteria**: Enforce atomic commits strictly. [cite_start]As soon as CODEX helps write a single method or fix a bug, execute a local `git commit` with the corresponding prefix immediately[cite: 238, 243, 266].
* **Risk 3: Feature creep preventing project completion on time**: Focus heavily on the minimum passing checklist. [cite_start]Ensure all 8 basic console features work perfectly before touching any extra credit features[cite: 13, 432].

---

## 12. Final Reflection Placeholder
[cite_start]*(This section is left blank intentionally. After project development is fully finished, I will write my summary and thoughts here, keeping it corresponding with `ai/reflection.md`)[cite: 284].*
