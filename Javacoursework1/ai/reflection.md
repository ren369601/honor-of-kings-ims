# AI Use Reflection

## 1. Which AI tools or large language models did you use?

In this project, I mainly used **Codex** and **Gemini**.

Codex was used as the main programming assistant. I used it to help me understand the coursework framework, split the work into smaller tasks, generate Java code, improve service-layer functions, write documentation, and check possible bugs.

Gemini was used more as an explanation assistant. When I did not fully understand some code generated or modified during the project, I sent the code or the concept to Gemini and asked it to explain the relationship between classes. This was especially useful when the `model` and `service` packages became more complicated.

I did not use AI as a one-click generator for the whole project. I used different prompts to make the AI act as an architect agent, implementation agent, and testing/reviewer agent at different stages.

## 2. Which prompt helped you the most? Why?

The most helpful prompt was the one where I asked Codex to first explain the coursework framework, the relationship between different tasks, and what needed to be implemented according to the requirement PDF.

This prompt helped me the most because at the beginning I did not have a clear full picture of the whole project. The system needed many related parts: model classes, service classes, data initialization, login, menus, file persistence, testing, and documentation. After asking Codex to analyze the framework, I had a clearer idea of how to divide the project into packages such as `model`, `service`, `util`, `docs`, `data`, and `ai`.

This prompt also helped me avoid putting everything into `Main.java`. Instead, I gradually understood that `Main.java` should mainly handle user interaction, while real business logic should be placed in the service layer.

## 3. Which AI suggestion or generated code was wrong, incomplete, or misleading?

One important incomplete part was that AI helped generate the `RecommendationEngine` service, but at first this feature was not connected to the menu in `Main.java`.

The service itself existed, but users could not access it from either the Admin menu or the Player menu. At the beginning, I did not immediately notice this problem because the class had already been generated. Later, when I was testing another feature and walking through the menu, I found that there was no recommendation option. This showed me that generated service code is not enough; it must also be connected to the real user workflow.

There were also some compatibility problems when adding the `CombatSimulator`. The simulator needed fields and methods from `Hero` and `Equipment`, but the older model classes did not fully match that contract. For example, the simulator needed hero speed, magic power, equipment critical rate, dodge rate, and compatible getter methods.

These examples were not completely useless AI output, but they were incomplete for the existing project. I had to inspect the code and adjust the project manually.

## 4. How did you verify whether the AI-generated code was correct?

I verified AI-generated code in several ways.

First, I compiled the project frequently. The final full compile command was:

```powershell
javac -encoding UTF-8 -d out src\Main.java src\GuiMain.java src\model\*.java src\service\*.java src\util\*.java
```

Second, I tested the actual menu workflow instead of only reading the code. For example, I logged in as Admin and Player, checked whether the menus appeared correctly, searched players and teams, viewed hero details, tested equipment ranking, opened match history, launched the combat simulator, and checked equipment recommendation.

Third, I checked whether data files were updated correctly after changes. Since the project uses `.txt` persistence files in the `data/` folder, I inspected whether saving and loading worked after editing data.

Fourth, I wrote and expanded manual test cases in `docs/test-cases.md`. When I found the missing `RecommendationEngine` menu option, I recorded it as TC11 Fail. After fixing the routing, I added TC12 Pass to verify the repaired feature.

Finally, after adding the GUI, I tested both entry points:

```powershell
java -cp out Main
java -cp out GuiMain
```

This helped confirm that both the console version and Swing GUI version could start successfully.

## 5. Which bugs did you solve yourself instead of asking AI to fix them?

Several bugs or integration problems were solved or discovered by myself.

First, I manually fixed the `BattleReport` interface implementation problem. After checking the `Reportable.generateReport()` requirement, I changed `BattleReport` so it correctly implemented the interface and returned a formatted combat report.

Related Git commit:

```text
dedfa61 [Human] fix interface implementation in BattleReport and manually resolve override binding errors
```

Second, I expanded `Equipment` myself when I found that it did not match the `CombatSimulator` contract. The simulator needed equipment speed bonus, critical rate, dodge rate, and getter aliases such as `getHpBonus()`. I added those fields and methods so the simulator could call the model correctly.

Related Git commit:

```text
051e303 [Human] expand Equipment fields and implement getter aliases to align with CombatSimulator contract
```

Third, I expanded `Hero` myself because the simulator needed extra properties such as `magicPower`, `speed`, and getter aliases such as `getHp()`. I updated the hero model to support the combat module while keeping compatibility with existing constructors.

Related Git commit:

```text
5e0e7ae [Human] enrich Hero fields and map getter aliases to seamlessly support CombatSimulator contract
```

Fourth, I discovered the missing `RecommendationEngine` menu routing during regression testing. This was a presentation-layer bug. The service was already implemented, but the feature was not visible in the menu. I recorded it as TC11 Fail and later verified the fix as TC12 Pass.

Related Git commit:

```text
26c806a [Human] discover missing RecommendationEngine menu options during regression walk-through and log as TC11 failure
```

These bugs show that I was not only asking AI to write code. I also tested the system, compared different modules, found missing connections, and repaired integration problems.

## 6. Through AI assistance, which Java concept did you understand more deeply?

Through this project, I gained a deeper understanding of **interfaces** and **enums**.

Before this project, I understood interfaces only in a basic way. After using `Searchable` and `Reportable`, I understood more clearly why interfaces are useful. `Searchable` allows different classes such as `Hero`, `Equipment`, `Team`, `MatchRecord`, and `Person` to share the same search behavior. `Reportable` allows different classes to generate report-style output through the same method name.

I also understood enums more deeply. In this project, `HeroType`, `EquipmentType`, `MatchResult`, and `Role` replaced many hard-coded strings. This made the code safer because the program can restrict values to fixed options. At the same time, I learned that enum conversion must be handled carefully. For example, when editing match results, invalid strings must be caught with `try-catch` to avoid crashing the program.

## 7. Which Java concept do you still feel is unclear or uncertain?

I still feel that some relationships between many classes are difficult to understand when the program becomes large.

For example, when there are many model classes, service classes, interfaces, and object references, I sometimes find it hard to clearly organize how everything works together. The relationships between `GameDataManager`, `FileStorageService`, `Main`, `GuiMain`, and the model classes are especially complex.

I understand the general idea now: model classes store data, service classes process logic, and `Main` or `GuiMain` provide the user interface. However, when object references are rebuilt from files, such as players pointing to teams, heroes pointing to equipment, and match records pointing to players and heroes, I still need to spend time tracing the code carefully.

So the concept I am still not fully confident with is the management of complex object relationships in a larger Java system.

## 8. Did AI make your project development easier, harder, or both? Explain with your actual process.

AI made the project both easier and harder.

It made the project easier because it could quickly generate code. For example, AI helped complete many basic classes, service-layer functions, file persistence, combat simulation, recommendation logic, test cases, and documentation. Without AI, writing all of these parts would have taken much longer.

However, it also made the project harder in some ways. Some generated code used knowledge or structure that I had not fully learned yet. When the program became complex, I could not immediately understand every relationship between the classes. For example, the `service` package and `model` package had many connections, and I had to ask Gemini to help me understand them step by step.

Another difficulty was that AI-generated code sometimes looked complete but was not fully connected. The `RecommendationEngine` example is the clearest one: the algorithm existed, but the menu did not include it at first.

So AI improved efficiency, but it also required more careful testing and learning. In the end, it was both helpful and challenging.

## 9. In the final submitted project, which parts were mainly written independently by yourself?

The parts mainly written or led by myself include:

- The initial project structure, including `src/model`, `src/service`, `src/util`, `docs`, `data`, and `ai`.
- The early core model class creation, especially the `Person` base class and the initial domain entity structure.
- Understanding the requirement PDF and deciding to build the main system as a console-based IMS.
- Manually checking and adjusting AI-generated code so class names, package names, fields, and methods matched the existing project.
- Continuously testing the program and filling in test cases.
- Manually discovering that `RecommendationEngine` had been implemented but was not connected to the menu.
- Recording that problem as TC11 Fail.
- Writing the initial design idea, including package structure, inheritance, and object associations.
- Managing Git commits and keeping staged development records.
- Final runtime testing, including compiling and starting both `Main` and `GuiMain`.

Related Git examples:

```text
f45e481 [Human] create base class Person with basic encapsulation getters and setters
8a196d3 [Human] initialize core model classes and package structure for domain entities
26c806a [Human] discover missing RecommendationEngine menu options during regression walk-through and log as TC11 failure
d20045d [Human] create initial simple design blueprint detailing package layout and oop associations
```

## 10. Which parts were mainly generated by AI or completed with deep AI assistance?

The parts mainly generated or deeply assisted by AI include:

- `DataInitializer` default data initialization.
- `GameDataManager`, `AuthenticationService`, and `RankingService` service-layer logic.
- `FileStorageService` file persistence, including `.txt` file reading and writing, object reference recovery, and default data recovery.
- Large parts of the `Main.java` console menu workflow, including Admin and Player menus, data management, searching, and statistics.
- `CombatSimulator`, the turn-based battle simulator.
- `RecommendationEngine`, the intelligent equipment recommendation algorithm.
- `editMatch()`, including robust editing flow and enum exception handling.
- `GuiMain.java`, the Swing GUI extension.
- English documentation polishing, including `docs/design.md`, `docs/plan.md`, `docs/uml-class-diagram.md`, and `README.md`.
- Formatting and organizing `ai/prompts.md` and `ai/agent-log.md`.

Even for these AI-assisted parts, I still reviewed the generated code, compiled the project, tested the related functions, and fixed integration issues when necessary.

Related Git examples:

```text
7f81e51 [AI-Implementation] fully implement fields, constructors, and encapsulation for all model classes and enums
5d281cf [AI-Implementation] implement DataInitializer to prepopulate players, teams, heroes, and equipment
2175f9c [AI-Implementation] implement service layer, input utility, and full interactive CLI Main menu with searching and sorting
5bb7996 [AI-Implementation] implement FileStorageService and integrate data persistence pipeline with automatic save/load
2de4b0b [AI-Implementation] refactor Main menu to support role-based authentication and separate Admin/Player workflows
2e3d1f8 [AI-Implementation] integrate CombatSimulator duel engine and bind combat attribute synchronization to Main workflow
0825a9d [AI-Implementation] develop RecommendationEngine featuring multi-criteria equipment matrix for adaptive hero builds
5d04426 [AI-Implementation] implement Swing-based MainGUI tabs to satisfy section 10.3 extra credit requirements
```

Overall, the final project is a combination of my own requirement understanding, project organization, manual debugging, testing, and AI-assisted implementation.

