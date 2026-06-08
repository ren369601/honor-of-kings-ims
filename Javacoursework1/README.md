# Honor of Kings Information Management System (IMS)

This is a Java coursework project for managing Honor of Kings players, heroes, equipment, teams, match records, rankings, data persistence, login permissions, combat simulation, intelligent equipment recommendation, and a Swing GUI extension.

## 1. Project Structure

```text
Javacoursework1/
  README.md
  data/
    admins.txt
    players.txt
    heroes.txt
    equipment.txt
    teams.txt
    matches.txt
  docs/
    design.md
    plan.md
    test-cases.md
  src/
    Main.java
    GuiMain.java
    model/
      Admin.java
      BattleReport.java
      Equipment.java
      EquipmentType.java
      Hero.java
      HeroType.java
      MatchRecord.java
      MatchResult.java
      Person.java
      Player.java
      Reportable.java
      Role.java
      Searchable.java
      Team.java
    service/
      AuthenticationService.java
      CombatSimulator.java
      FileStorageService.java
      GameDataManager.java
      RankingService.java
      RecommendationEngine.java
    util/
      DataInitializer.java
      InputHelper.java
```

## 2. Requirements

To compile and run this program, install:

- JDK 8 or later
- A terminal such as Windows PowerShell, Command Prompt, Git Bash, or the terminal inside IntelliJ IDEA

The project does not require Maven, Gradle, or any third-party library.

Check whether Java is installed:

```powershell
java -version
javac -version
```

If both commands print version information, the environment is ready.

## 3. Open the Correct Folder

The main project folder is:

```text
C:\Users\任博宇\Desktop\honor-of-kings-ims\Javacoursework1
```

In PowerShell, enter the project folder:

```powershell
cd "C:\Users\任博宇\Desktop\honor-of-kings-ims\Javacoursework1"
```

The compile and run commands below should be executed from this `Javacoursework1` folder.

## 4. Compile the Program

The compiled `.class` files should be placed into the `out/` folder.

On Windows PowerShell:

```powershell
javac -encoding UTF-8 -d out src\Main.java src\GuiMain.java src\model\*.java src\service\*.java src\util\*.java
```

On macOS, Linux, or Git Bash:

```bash
javac -encoding UTF-8 -d out src/Main.java src/GuiMain.java src/model/*.java src/service/*.java src/util/*.java
```

If the command finishes without printing errors, compilation is successful.

## 5. Run the Program

After successful compilation, run the console version:

```powershell
java -cp out Main
```

For macOS, Linux, or Git Bash, the same command can be used:

```bash
java -cp out Main
```

The console program will first display a login screen. Users must log in before entering any menu.

To run the Swing GUI extension, use:

```powershell
java -cp out GuiMain
```

For macOS, Linux, or Git Bash:

```bash
java -cp out GuiMain
```

The GUI version opens a login window and provides tabbed pages for players, teams, heroes, equipment, matches, leaderboards, recommendation, and combat simulation.

## 6. Default Login Accounts

Administrator accounts:

```text
ID: A001
Password: admin123
Role: Admin
```

```text
ID: A002
Password: manager123
Role: Admin
```

Example player accounts are stored in `data/players.txt`. The default player password created by the initializer is:

```text
Password: player123
```

For example, if `P001` exists in `data/players.txt`, login can be tested with:

```text
ID: P001
Password: player123
Role: Player
```

## 7. Main Features

Admin users can:

- Search and view player details
- View team overview and team statistics
- View hero details
- View equipment statistics
- View match history
- View ranking leaderboards
- Launch the hero combat simulator
- Use intelligent equipment recommendation
- Add, edit, and delete players, heroes, equipment, teams, and match records
- Persist all updated data to text files

Player users can:

- View personal profile information
- Edit basic personal information
- View personal match history
- View teams, heroes, equipment, and leaderboards
- Launch the hero combat simulator
- Use intelligent equipment recommendation

GUI users can:

- Log in through a Swing login window
- Browse players, teams, heroes, equipment, matches, and leaderboards through tabs
- Search key records through dialog input
- Use intelligent equipment recommendation
- Launch the combat simulator from the GUI
- Add players from the GUI when logged in as Admin

## 8. Data Persistence

All persistent data is stored under the project root `data/` folder:

```text
data/admins.txt
data/players.txt
data/heroes.txt
data/equipment.txt
data/teams.txt
data/matches.txt
```

Each line represents one record. Fields are separated by the custom delimiter `|`.

When the program starts, `FileStorageService` loads all data from these files and rebuilds object relationships, such as:

- Player to Team
- Player to owned Heroes
- Hero to compatible Equipment
- MatchRecord to Teams
- MatchRecord to Player-Hero picks

When data is added, edited, deleted, or when the program exits normally, the latest in-memory data is saved back to the `data/` folder.

If data files are missing, empty, or seriously incomplete, the system uses `DataInitializer` to generate default data and writes it back to the `data/` folder.

## 9. Run in IntelliJ IDEA

You can also run the project in IntelliJ IDEA:

1. Open the `Javacoursework1` folder as a project.
2. Make sure the `src` folder is marked as `Sources Root`.
3. Open `src/Main.java`.
4. Click the run button next to the `main` method.
5. If IntelliJ asks for a working directory, set it to the project root:

```text
C:\Users\任博宇\Desktop\honor-of-kings-ims\Javacoursework1
```

Using the project root as the working directory is important because the program reads and writes relative paths such as `data/players.txt`.

## 10. Common Problems and Fixes

### Problem: `javac` is not recognized

This means the JDK is not installed or the Java `bin` folder is not added to the system PATH.

Install the JDK, then reopen the terminal and check:

```powershell
javac -version
```

### Problem: `Error: Could not find or load main class Main`

Make sure the program has been compiled into the `out/` folder:

```powershell
javac -encoding UTF-8 -d out src\Main.java src\GuiMain.java src\model\*.java src\service\*.java src\util\*.java
```

Then run:

```powershell
java -cp out Main
```

For the GUI version, run:

```powershell
java -cp out GuiMain
```

### Problem: Data is not loaded correctly

Make sure the current terminal is inside the `Javacoursework1` folder before running the program.

Correct:

```text
...\honor-of-kings-ims\Javacoursework1
```

Incorrect:

```text
...\honor-of-kings-ims
```

The program uses relative paths, so running it from the wrong directory may cause it to create or search for a different `data/` folder.

### Problem: Console input crashes or invalid text is entered

The system uses `InputHelper` and try-catch handling for invalid numeric and enum input. If an invalid value is entered, the program should print a warning and continue instead of crashing.

## 11. Quick Verification Checklist

After running the program, use this checklist to confirm that the system works:

- Login with `A001/admin123`.
- Enter the Admin Menu.
- Search player `P001`.
- View team `T001`.
- View hero `H001`.
- View equipment statistics.
- Launch the combat simulator with two heroes.
- Use intelligent equipment recommendation for `H001`.
- Launch the GUI with `java -cp out GuiMain`.
- Add or edit one data record.
- Exit normally and confirm that the related file under `data/` is updated.
