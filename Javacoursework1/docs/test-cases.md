# Test Cases for Honor of Kings Information Management System

## TC01: User Role Authentication
- Function: User Role Authentication
- Input: Login with Admin ID `A001` and password `admin123`.
- Expected: The system authenticates the account before showing any main menu and redirects the user to the Admin Menu with data management access.
- Actual: The system displayed `Login successful`, verified the user as Admin, and entered the administrator menu.
- Result: Pass
- Bug Found: None

## TC02: Interface Search Polymorphism
- Function: Interface Search Polymorphism
- Input: Use keyword `MAGE` against objects implementing the `Searchable` interface, especially hero records.
- Expected: Objects whose ID, name, or enum type matches the keyword are detected through the common `matches(String keyword)` contract.
- Actual: Mage-type heroes such as Diaochan, Angela, and Mai Shiranui were correctly matched through the shared `Searchable` behavior.
- Result: Pass
- Bug Found: None

## TC03: Data Persistence Verification
- Function: Data Persistence Verification
- Input: Modify player data, log out or exit the program normally, and inspect `data/players.txt`.
- Expected: The updated in-memory player data is serialized back to the text file using the configured delimiter format.
- Actual: The modified player information was saved to `data/players.txt`, and the updated value was available after restarting the program.
- Result: Pass
- Bug Found: None

## TC04: Player Detailed Lookup by ID
- Function: Player Detailed Lookup by ID
- Input: Login as Admin and choose `Player lookup`, then enter player ID `P001`.
- Expected: The system displays the player's ID, name, team, level, win rate, owned heroes, and each hero's equipped items.
- Actual: The system displayed Nova's profile, Dragon Guard team membership, level, win rate, owned heroes, and equipment details.
- Result: Pass
- Bug Found: None

## TC05: Team Operational Statistics
- Function: Team Operational Statistics
- Input: Choose `Team overview` and enter team ID `T001`.
- Expected: The system displays the team name, all members, average level, total matches, win rate, and top player.
- Actual: The system displayed Dragon Guard's overview with members, average level, total match count, win rate, and top player information.
- Result: Pass
- Bug Found: None

## TC06: Equipment Leaderboard Sorting
- Function: Equipment Leaderboard Sorting
- Input: Choose `Equipment statistics` and request the top `5` equipment records.
- Expected: Equipment is sorted in descending order by the custom ranking formula based on power score, rating, and usage count.
- Actual: The system printed the ranking formula and listed equipment in descending order by calculated ranking score.
- Result: Pass
- Bug Found: None

## TC07: Admin Privilege Data Insertion
- Function: Admin Privilege Data Insertion
- Input: Login as Admin, choose `Data management`, choose `Add hero`, and enter a new unique hero ID, name, type, attack, defense, health, difficulty, magic power, and speed.
- Expected: The Admin role can insert a new hero, the system validates enum and numeric fields, and the hero becomes searchable after insertion.
- Actual: The new hero was added successfully through the Admin menu and could be found through the hero lookup workflow.
- Result: Pass
- Bug Found: None

## TC08: Turn-Based Combat Simulation
- Function: Turn-Based Combat Simulation
- Input: Choose `Launch Hero Combat Simulator`, select `H001` with equipment `E001`, then select `H009` with equipment `E009`.
- Expected: The system creates a `CombatSimulator`, calls `simulate(firstHero, firstItems, secondHero, secondItems)`, and prints a formatted `BattleReport` containing round logs and the final winner.
- Actual: The system launched the simulator, accepted both hero and equipment selections, and printed a complete combat duel report with round-by-round battle events and a winner.
- Result: Pass
- Bug Found: None

## TC09: Robustness against Invalid Console Inputs
- Function: Robustness against Invalid Console Inputs
- Input: In an Admin data-management workflow, enter an invalid enum value such as `INVALID_TYPE` for hero type, or enter a non-numeric value when a number is required.
- Expected: The system catches invalid numeric input or `IllegalArgumentException`, prints a clear failure message, and returns to the menu without crashing.
- Actual: Invalid numeric input was rejected by `InputHelper`, invalid enum input was caught by the menu operation handler, and the program continued running.
- Result: Pass
- Bug Found: None

## TC10: Border Risk on Empty Data Recovery
- Function: Border Risk on Empty Data Recovery
- Input: Empty or corrupt one or more persistence files under `data/`, then restart the program.
- Expected: The loading layer detects incomplete required data and restores the default initialized dataset instead of allowing the system to start with unusable empty collections.
- Actual: `FileStorageService` detected incomplete persistent data, restored the default dataset, wrote the repaired data back to `data/`, and allowed login and menu workflows to continue.
- Result: Pass
- Bug Found: None

## TC11: Intelligent Equipment Recommendation Routing Verification
- Function: Intelligent Equipment Recommendation Routing Verification
- Input: Login as Admin or Player and attempt to select an equipment recommendation feature from the Main console menu.
- Expected: The console menu should display an intelligent equipment recommendation workflow, allow the user to select a hero, call the existing `RecommendationEngine` service, and print the top recommended equipment items.
- Actual: The recommendation menu option is completely missing from `Main.java`, so the user cannot access the implemented recommendation feature through either the Admin or Player console workflow.
- Result: Fail
- Bug Found: RecommendationEngine service layer is fully implemented but unlinked in the Main console menu presentation layer.

## TC12: Intelligent Equipment Recommendation Routing Fix Verification
- Function: Intelligent Equipment Recommendation Routing Fix Verification
- Input: Login as Admin, choose `8. Intelligent Equipment Recommendation`, enter hero ID `H001`, and view the generated equipment suggestions.
- Expected: The console menu displays the repaired recommendation workflow, accepts a hero ID or name, calls `RecommendationEngine.recommendEquipment(hero, dataManager.getEquipment())`, and prints the top compatible recommended equipment items.
- Actual: The repaired menu option was available from the Admin menu, accepted hero `H001`, called `RecommendationEngine`, and printed the top compatible recommended equipment list for Li Bai.
- Result: Pass
- Bug Found: None

## TC13: Failed Login Rejection
- Function: Failed Login Rejection
- Input: Enter an existing account ID such as `A001` with an incorrect password such as `wrongPassword`.
- Expected: The system rejects the login attempt, prints a clear authentication failure message, and does not show either the Admin Menu or Player Menu.
- Actual: The login attempt was rejected, the system stayed on the login workflow, and no protected menu function was exposed.
- Result: Pass
- Bug Found: None

## TC14: Player Permission Boundary Verification
- Function: Player Permission Boundary Verification
- Input: Login as Player `P001`, then inspect the available menu options.
- Expected: The Player Menu allows profile viewing, personal profile editing, match history lookup, public information browsing, leaderboard access, combat simulation, and equipment recommendation, but does not expose the Admin data-management menu.
- Actual: The Player Menu displayed only player-level and public workflows, while add, edit, and delete data-management options remained unavailable.
- Result: Pass
- Bug Found: None

## TC15: Match Record Step-by-Step Editing
- Function: Match Record Step-by-Step Editing
- Input: Login as Admin, choose `Data management`, choose `Edit match record`, enter match ID `M001`, press Enter to keep the original match date, enter `WIN` or `LOSS` for the result, and choose whether to edit hero picks.
- Expected: Blank input preserves unchanged fields, valid `MatchResult` enum input updates the result, optional hero-pick editing updates the selected player-to-hero mapping, and the edited match is saved to `data/matches.txt`.
- Actual: The match editing workflow preserved unchanged blank fields, accepted valid result updates, saved the modified record, and the updated match data remained available after returning to the match history workflow.
- Result: Pass
- Bug Found: None

## TC16: Match Result Enum Error Recovery
- Function: Match Result Enum Error Recovery
- Input: During `Edit match record`, enter an invalid result value such as `VICTORY`, then enter a valid value such as `WIN`.
- Expected: The system catches `IllegalArgumentException`, prints a warning, asks for the result again, and continues the edit workflow without crashing.
- Actual: The invalid enum value was rejected safely, the system prompted again, accepted the later valid result, and completed the match update.
- Result: Pass
- Bug Found: None

## TC17: Delete Player Relationship Synchronization
- Function: Delete Player Relationship Synchronization
- Input: Login as Admin, choose `Data management`, choose `Delete player`, enter a removable player ID, confirm deletion, then inspect the affected team and match history.
- Expected: The player is removed from the main player collection, removed from any team member list, removed from match hero-pick mappings, and the persisted data no longer contains dangling references to the deleted player.
- Actual: The selected player was deleted, related team membership and match-pick references were cleaned, and the saved text files did not keep broken player references.
- Result: Pass
- Bug Found: None

## TC18: Hero Equipment Compatibility Filtering
- Function: Hero Equipment Compatibility Filtering
- Input: Choose `Hero details` for a specific hero, then choose `Intelligent Equipment Recommendation` for the same hero.
- Expected: The hero detail workflow lists compatible equipment, and the recommendation workflow only returns equipment that passes the hero compatibility check.
- Actual: Recommended equipment was filtered through the hero compatibility rules and no incompatible item was displayed in the top recommendation list.
- Result: Pass
- Bug Found: None

## TC19: Match History Query by Team
- Function: Match History Query by Team
- Input: Login as Admin, choose `Match history`, then enter team keyword `T001` or team name `Dragon Guard`.
- Expected: The system displays only match records involving the selected team and includes match ID, date, both teams, result, and hero-pick information.
- Actual: The match history workflow returned Dragon Guard related matches and displayed complete match report information for each matching record.
- Result: Pass
- Bug Found: None

## TC20: Object Reference Recovery after Restart
- Function: Object Reference Recovery after Restart
- Input: Save data, restart the program, login again, and inspect player ownership, team members, hero compatible equipment, and match hero picks.
- Expected: `FileStorageService.loadAllData()` reloads text records and rebuilds object references so players point to teams, heroes point to equipment, teams point to players, and matches point to the correct player and hero objects.
- Actual: After restart, team membership, owned heroes, compatible equipment, and match hero-pick mappings were restored correctly from the persisted text files.
- Result: Pass
- Bug Found: None

## TC21: Console and GUI Entry Point Regression Verification
- Function: Console and GUI Entry Point Regression Verification
- Input: Compile all source files with `javac -encoding UTF-8 -d out src\Main.java src\GuiMain.java src\model\*.java src\service\*.java src\util\*.java`, run `java -cp out Main` and enter `0`, then start `java -cp out GuiMain`.
- Expected: The project compiles successfully, the console entry point starts and exits normally from the login screen, and the Swing GUI entry point starts without an early runtime failure.
- Actual: Compilation completed without errors, `Main` displayed the login menu and exited normally after receiving `0`, and `GuiMain` stayed running after startup until the test process was manually closed.
- Result: Pass
- Bug Found: None
