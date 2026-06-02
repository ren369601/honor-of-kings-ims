

# Honor of Kings IMS - Project Plan

## 1. Project Goal
This project is an Information Management System (IMS) for Honor of Kings. The system has two types of users: Admin and Player. Admin can manage all the data, and Player can view personal and game data. It helps users look up players, heroes, equipment, teams, and match records.

## 2. Requirement Analysis
The system will have these main features:
- **Login and Logout**: Users can log in as Admin or Player with different permissions.
- **Data Search**: Users can search for player information, team overviews, and hero details.
- **Leaderboards**: Rank equipment by usage, and rank players by win rate or level.
- **Match History**: Show the last N matches for a player or a team.
- **Data CRUD**: Admin can add, delete, and edit all data. Player can only edit their own basic profile.

## 3. Java Concepts Used
I will use these core Java concepts in my code:
- **Inheritance**: `Player` and `Admin` classes will extend the `Person` abstract class.
- **Association & Aggregation**: A `Player` has many `Hero` objects. A `Team` has many `Player` objects.
- **Interface**: I will create and use an interface like `Searchable` or `Persistable`.
- **Encapsulation**: All fields will be `private`. I will use getters and setters to control access.
- **Collections**: I will use `ArrayList` and `HashMap` to store data.
- **Exception Handling**: I will use try-catch to handle wrong inputs and file reading errors.
- **File I/O**: I will save and load data using simple text files or CSV files.
- **Enums**: I will use enums for `HeroType` and `MatchResult`.

## 4. Class Design
The project will have these basic classes:
- `Person` (Abstract): The parent class for all users.
- `Player`: Extends `Person`, represents game players.
- `Admin`: Extends `Person`, represents system managers.
- `Hero`: Stores hero stats and type.
- `Equipment`: Stores item stats.
- `Team`: Contains a list of players.
- `MatchRecord`: Stores match results and dates.

## 5. UML Draft
*(Simple text description for now. I will add the image later)*
- `Person` (Parent) -> `Player` and `Admin` (Children)
- `Team` has many `Player`
- `Player` has many `Hero`
- `Hero` uses many `Equipment`

## 6. Data Design
The initial data will meet the minimum requirements: at least 3 teams (5+ players each), 10 players, 15 heroes, 20 equipment items, and 10 match records.
At first, I will hard-code the data in Java. Later, I will use files to save and load data.

## 7. AI Usage Plan
I will use AI in three different roles to help me:
- **Architect Agent**: Helps me design the class structure and interfaces.
- **Implementation Agent**: Helps me write some difficult methods or sorting logic.
- **Testing Agent**: Helps me find bugs and create test cases.

## 8. Prompt Strategy
- I will not use weak prompts like "write the code for me".
- I will give AI clear context, clear code snippets, and tell it what I need.
- I will check every AI response, test the code, and make sure it compiles before using it.

## 9. Development Timeline
- **Stage 1-2**: Read requirements, create repo, write `plan.md`, ask Architect Agent for help, and create basic classes.
- **Stage 3-4**: Implement model classes, main menu, and search features.
- **Stage 5-6**: Add login system, leaderboard sorting, and file saving/loading.
- **Stage 7-8**: Use Testing Agent to find bugs, fix them, write test cases, and export git history.

## 10. Testing Plan
I will write at least 10 test cases in `docs/test-cases.md`. I will test:
- Login with correct and wrong passwords.
- Search for a player by name (including names that do not exist).
- Delete a hero and check if data is still correct.

## 11. Risk Analysis
- **Risk 1**: Putting too much code into one single `Main` class because of copying AI code.
  - *Fix*: Keep the code in separate packages like `model` and `service`.
- **Risk 2**: Forgetting to commit or using wrong Git message prefixes.
  - *Fix*: Check the prefix requirements every time before I run `git commit`.

## 12. Final Reflection Placeholder


