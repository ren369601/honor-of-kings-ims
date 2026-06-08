# AI Prompt Record

This document records the main prompts used during the development of the Honor of Kings Information Management System. The prompts were written by the student and used to guide the AI assistant in small, reviewable steps. The final code was manually checked, integrated, compiled, and tested by the student.

## P01: Requirement Context Setup

```text
All following conversations and development tasks are based on the Java coursework requirements in requirement.pdf.
```

Purpose:

- Establish the coursework requirement document as the main development context.
- Make sure later prompts are aligned with the assignment rubric.

## P02: Project Directory Inspection

```text
Show the current directory structure of this file/project.
```

Purpose:

- Understand the current project layout.
- Confirm where `src`, `model`, `service`, `util`, `docs`, and `data` folders should be placed.

## P03: Complete Model Classes

```text
Please help me complete the seven Java classes under the model package and implement their basic functions.
```

Purpose:

- Build the first version of the object model.
- Cover entities such as players, admins, heroes, equipment, teams, match records, and shared person behavior.

## P04: Debug Player.java Error

```text
Why is there an error in Player.java?
```

Purpose:

- Diagnose unresolved method references caused by missing methods in related classes.
- Fix class dependencies such as missing `getName()` methods on `Hero` or `Team`.

## P05: Create DataInitializer

```text
Under the util package, define a DataInitializer.java class to initialize all data. The required quantity and types are in the requirement PDF.
```

Purpose:

- Generate default coursework data.
- Ensure the system contains enough teams, players, heroes, equipment, and match records.

## P06: Complete Basic Program Features

```text
Please continue improving this program, create the basic classes, and implement the basic functions from the PDF.
```

Purpose:

- Expand from model classes to the full console IMS.
- Implement lookup, statistics, ranking, data management, and service-layer structure.

## P07: File Storage Service

```text
To implement data persistence and follow the teacher's sample style, please write or complete service.FileStorageService. It should persist system data from memory into .txt files under the project root data folder.

Technical requirements:
- Use relative paths: data/players.txt, data/heroes.txt, data/equipment.txt, data/teams.txt, data/matches.txt, data/admins.txt.
- Use a custom delimiter between fields.
- loadAllData should read all text files and rebuild object references, such as player-owned heroes.
- saveAllData should overwrite the text files with the newest in-memory data.
- Use try-with-resources, catch IOException, generate default data if files are missing, and skip or handle bad lines safely.
```

Purpose:

- Add persistent storage.
- Rebuild object relationships after loading.
- Improve robustness against missing or damaged files.

## P08: Login and Role-Based Menus

```text
The system must implement a simple login/logout system with two roles: Admin and Player. Before entering the main menu, the system must show a login interface. After successful authentication, it should route Admin and Player users to different menu interfaces with role verification and separate permissions.
```

Purpose:

- Add authentication.
- Separate administrator and player workflows.
- Prevent users from accessing the system before login.

## P09: Enums and Interfaces

```text
Please continue writing:

1. Create four standard enum classes under the model package:
- model.HeroType: MAGE, TANK, ASSASSIN, WARRIOR, ARCHER, SUPPORT
- model.MatchResult: WIN, LOSS
- model.Role: ADMIN, PLAYER
- model.EquipmentType: ATTACK, DEFENSE, MAGIC, MOVEMENT, JUNGLE

2. Create two core architecture interfaces under the model package:
- model.Searchable: defines common search behavior
- model.Reportable: defines common report generation behavior
```

Purpose:

- Remove hard-coded strings.
- Improve type safety.
- Add polymorphic search and report behavior.

## P10: Robustness and Data Compatibility Review

```text
Will this program crash on illegal input now? Is the data compatible?
```

Purpose:

- Review exception handling.
- Check compatibility between existing data files and new model structures.
- Improve defensive programming.

## P11: CombatSimulator Service

```text
Task: Write and complete the service-layer business class service.CombatSimulator for the Honor of Kings IMS.
I manually modified Equipment and added BattleReport, and you can adjust them if needed.

Generate the complete English Java source code.

Requirements:
- package service;
- Import model.BattleReport, model.Equipment, model.Hero, ArrayList, List, Random.
- Provide simulate(Hero firstHero, List<Equipment> firstItems, Hero secondHero, List<Equipment> secondItems).
- Use a Random-based turn-based loop until one temporary HP reaches 0 or 20 rounds are reached.
- The faster hero attacks first.
- Use power = attack + magicPower * 0.72 + speed * 0.24.
- Damage uses random variation from 0.85 to 1.15, subtracts defense * 0.42, and has a minimum of 18.
- Add critRate and dodgeRate from hero and equipment, capped at 65% and 45%.
- Append detailed battle events each round.
- Return new BattleReport(firstHero.getName(), secondHero.getName(), winner, rounds, events).
```

Purpose:

- Implement an extra-credit turn-based battle simulator.
- Produce a detailed `BattleReport`.

## P12: Feature Gap Analysis

```text
Based on this coursework requirement document, to satisfy all basic functions and extra-credit functions for the best score, what have I already completed and what still needs to be done?
```

Purpose:

- Compare the project against the PDF rubric.
- Identify remaining functional and documentation gaps.

## P13: Integrate CombatSimulator into Console Menu

```text
Integrate the existing service.CombatSimulator module into the system console entry class, usually Main.java or the menu layer.

Generate an English Java code block or a complete menu handling method:
- Add a menu option such as "Launch Hero Combat Simulator".
- Let the user choose the first hero by ID or name.
- Let the user choose equipment for that hero.
- Repeat for the second hero.
- Call combatSimulator.simulate(firstHero, firstItems, secondHero, secondItems).
- Print report.generateReport() using System.out.println.
```

Purpose:

- Connect the simulator service to the actual user interface.
- Make the extra-credit feature accessible from the console menu.

## P14: Expand Test Cases

```text
Role: Senior QA automation testing expert / Testing Agent.
Task: Based on the current Honor of Kings IMS system functions, standardize and expand docs/test-cases.md to at least 10 test cases.

Each test case must include:
- Function
- Input
- Expected
- Actual
- Result: Pass
- Bug Found: None

The test cases must cover authentication, Searchable polymorphism, persistence, player lookup, team statistics, equipment leaderboard, admin insertion, combat simulation, invalid input robustness, and empty data recovery.
```

Purpose:

- Produce formal manual test cases.
- Cover normal, abnormal, and boundary workflows.

## P15: Complete editMatch()

```text
Write and complete the console interaction method editMatch() for match data editing.

Requirements:
- Ask the user for Match ID.
- If the match does not exist, print an error and return to the menu.
- Allow editing hero picks, match date, and Match Result.
- Blank input keeps the original value.
- Use try-catch around Enum.valueOf() for MatchResult.
- Invalid enum input must not crash the program and should allow re-entry.
- Save or synchronize the updated match data after editing.
```

Purpose:

- Improve admin editing workflow.
- Add robust enum parsing and blank-input preservation.

## P16: RecommendationEngine Service

```text
Design and add an independent business service class service.RecommendationEngine.

Generate complete English Java source code.

Requirements:
- package service;
- Method: public List<model.Equipment> recommendEquipment(model.Hero hero, List<model.Equipment> allAvailableEquipment)
- Calculate a multi-criteria recommendation score.
- MAGE: magicBonus weight 2.5.
- TANK/SUPPORT: healthBonus and defenseBonus weight 2.0.
- ASSASSIN/ARCHER: attackBonus weight 2.0, speedBonus and critRate weight 1.5.
- Final score = base attribute match score + item.getRating() * 5 + item.getUsageCount() * 0.5.
- Filter equipment the hero cannot equip using hero.canEquip(item).
- Sort by score descending and return the top 3 items.
```

Purpose:

- Implement intelligent equipment recommendation.
- Add another extra-credit feature.

## P17: Recommendation Routing Bug Test

```text
During regression testing of extra-credit features, I verified the leaderboard and statistics modules. However, I found that although service.RecommendationEngine has already been implemented, the feature entry is not mounted in the Admin or Player console flow in Main.java.

Generate a Markdown test case entry for docs/test-cases.md:
TC11: Intelligent Equipment Recommendation Routing Verification
- Input: choose the recommendation feature
- Expected: recommendation workflow should appear
- Actual: menu option is missing in Main.java
- Result: Fail
- Bug Found: RecommendationEngine service layer is fully implemented but unlinked in the Main console menu presentation layer.
```

Purpose:

- Record a real regression defect.
- Show the process of discovering missing presentation-layer routing.

## P18: Record TC11 in Test Documentation

```text
Record the above content in docs/test-cases.md.
```

Purpose:

- Preserve the failed test case as evidence of the testing and repair process.

## P19: Integrate RecommendationEngine

```text
Modify the code to connect RecommendationEngine to the menu or hero detail workflow.
```

Purpose:

- Fix the TC11 routing defect.
- Make equipment recommendation available to Admin and Player users.

## P20: Preserve TC11 and Add TC12

```text
Do not change the previous TC11. It is a good example of the repair process. Restore TC11 to the failed mode and add TC12 for the same feature, but mark TC12 as passing. This shows the repair process.
```

Purpose:

- Keep TC11 as defect evidence.
- Add TC12 as fix verification.

## P21: Final Gap Review

```text
Based on this coursework document, to get full marks and extra credit, what else do I need to do?
```

Purpose:

- Review final missing items before submission.
- Focus on documentation, AI evidence, Git history, and final polish.

## P22: Design Document Draft

```text
Role: Senior software architect / AI-Review Agent.
Task: Write a brief English design document draft docs/design.md for the Honor of Kings IMS.

The document should clearly explain the design idea, package structure, inheritance, file relationships, and OOP relationships. It should look like a first draft written by a human and must not contain placeholders.
```

Purpose:

- Create an initial architecture document.
- Explain package responsibilities and class relationships.

## P23: Translate and Improve Design Document

```text
Translate the given Chinese simple design document into English and write it into design.md.
Then improve the design document based on the existing program, making the logic clear and the folder relationships clear.
```

Purpose:

- Convert a human-style Chinese draft into a formal English document.
- Align the document with the actual codebase.

## P24: Add More Tests

```text
Can we add several more tests and supplement the test document?
```

Purpose:

- Expand the test matrix beyond the minimum requirement.
- Add security, permission, editing, deletion, compatibility, and object reference recovery cases.

## P25: Create README

```text
Create a README.md containing detailed instructions on how to successfully compile and run the program.
```

Purpose:

- Provide submission-ready run instructions.
- Include compile commands, run commands, default accounts, data folder explanation, and common troubleshooting.

## P26: Remaining Work Check

```text
What functions are still unfinished now?
```

Purpose:

- Re-check the project status after implementation.
- Separate functional gaps from documentation and delivery gaps.

## P27: UML Diagram Support

```text
I have StarUML on my computer. Can I use this software to draw the UML diagram?
Can you directly help me draw it?
```

Purpose:

- Prepare a UML class diagram for the design deliverable.
- Generate a Mermaid UML class diagram that can be submitted directly or redrawn in StarUML.
