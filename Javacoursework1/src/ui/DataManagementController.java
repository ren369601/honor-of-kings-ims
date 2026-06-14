package ui;

import model.Equipment;
import model.EquipmentType;
import model.Hero;
import model.HeroType;
import model.MatchRecord;
import model.MatchResult;
import model.Player;
import model.Team;
import service.GameDataManager;
import util.InputHelper;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class DataManagementController {
    private final GameDataManager dataManager;
    private final InputHelper input;

    public DataManagementController(GameDataManager dataManager, InputHelper input) {
        this.dataManager = dataManager;
        this.input = input;
    }

    public void showMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("Data Management");
            System.out.println("1. Add player");
            System.out.println("2. Edit player");
            System.out.println("3. Delete player");
            System.out.println("4. Add hero");
            System.out.println("5. Edit hero");
            System.out.println("6. Delete hero");
            System.out.println("7. Add equipment");
            System.out.println("8. Edit equipment");
            System.out.println("9. Delete equipment");
            System.out.println("10. Add team");
            System.out.println("11. Edit team");
            System.out.println("12. Delete team");
            System.out.println("13. Add match record");
            System.out.println("14. Edit match record");
            System.out.println("15. Delete match record");
            System.out.println("0. Back");

            int choice = input.readInt("Choose: ");
            try {
                switch (choice) {
                    case 1:
                        addPlayer();
                        break;
                    case 2:
                        editPlayer();
                        break;
                    case 3:
                        deletePlayer();
                        break;
                    case 4:
                        addHero();
                        break;
                    case 5:
                        editHero();
                        break;
                    case 6:
                        deleteHero();
                        break;
                    case 7:
                        addEquipment();
                        break;
                    case 8:
                        editEquipment();
                        break;
                    case 9:
                        deleteEquipment();
                        break;
                    case 10:
                        addTeam();
                        break;
                    case 11:
                        editTeam();
                        break;
                    case 12:
                        deleteTeam();
                        break;
                    case 13:
                        addMatch();
                        break;
                    case 14:
                        editMatch();
                        break;
                    case 15:
                        deleteMatch();
                        break;
                    case 0:
                        back = true;
                        break;
                    default:
                        System.out.println("Invalid option.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    private void addPlayer() {
        Player player = new Player(
                input.readText("Player ID: "),
                input.readText("Name: "),
                input.readText("Password: "),
                input.readInt("Level: "),
                input.readInt("Wins: "),
                input.readInt("Losses: ")
        );
        dataManager.addPlayer(player, input.readText("Team ID (blank for no team): "));
        System.out.println("Player added.");
    }

    private void editPlayer() {
        Player player = dataManager.findPlayerByIdOrName(input.readText("Player ID or name: "));
        if (player == null) {
            System.out.println("Player not found.");
            return;
        }
        player.setName(input.readText("New name: "));
        player.setLevel(input.readInt("New level: "));
        player.setMatchRecord(input.readInt("New wins: "), input.readInt("New losses: "));
        dataManager.saveAllData();
        System.out.println("Player updated.");
    }

    private void deletePlayer() {
        String id = input.readText("Player ID: ");
        if (input.confirm("Delete player " + id + "?") && dataManager.deletePlayer(id)) {
            System.out.println("Player deleted.");
        } else {
            System.out.println("Player not deleted.");
        }
    }

    private void addHero() {
        Hero hero = new Hero(
                input.readText("Hero ID: "),
                input.readText("Name: "),
                readHeroType(),
                input.readInt("Attack: "),
                input.readInt("Defense: "),
                input.readInt("Health: "),
                input.readInt("Difficulty 1-10: "),
                input.readInt("Magic power: "),
                input.readInt("Speed: ")
        );
        dataManager.addHero(hero);
        System.out.println("Hero added.");
    }

    private void editHero() {
        Hero hero = dataManager.findHeroByIdOrName(input.readText("Hero ID or name: "));
        if (hero == null) {
            System.out.println("Hero not found.");
            return;
        }
        hero.setName(input.readText("New name: "));
        hero.setType(readHeroType());
        hero.setAttack(input.readInt("New attack: "));
        hero.setDefense(input.readInt("New defense: "));
        hero.setHealth(input.readInt("New health: "));
        hero.setDifficulty(input.readInt("New difficulty 1-10: "));
        hero.setMagicPower(input.readInt("New magic power: "));
        hero.setSpeed(input.readInt("New speed: "));
        dataManager.saveAllData();
        System.out.println("Hero updated.");
    }

    private void deleteHero() {
        String keyword = input.readText("Hero ID or name: ");
        if (input.confirm("Delete hero " + keyword + "?") && dataManager.deleteHero(keyword)) {
            System.out.println("Hero deleted.");
        } else {
            System.out.println("Hero not deleted.");
        }
    }

    private void addEquipment() {
        Equipment item = new Equipment(
                input.readText("Equipment ID: "),
                input.readText("Name: "),
                readEquipmentType(),
                input.readInt("Attack bonus: "),
                input.readInt("Magic bonus: "),
                input.readInt("Defense bonus: "),
                input.readInt("Health bonus: "),
                input.readInt("Speed bonus: "),
                input.readDouble("Crit rate 0-1: "),
                input.readDouble("Dodge rate 0-1: "),
                input.readInt("Price: "),
                input.readDouble("Rating 0-5: ")
        );
        dataManager.addEquipment(item);
        System.out.println("Equipment added.");
    }

    private void editEquipment() {
        Equipment item = dataManager.findEquipmentByIdOrName(input.readText("Equipment ID or name: "));
        if (item == null) {
            System.out.println("Equipment not found.");
            return;
        }
        item.setName(input.readText("New name: "));
        item.setType(readEquipmentType());
        item.setAttackBonus(input.readInt("New attack bonus: "));
        item.setMagicBonus(input.readInt("New magic bonus: "));
        item.setDefenseBonus(input.readInt("New defense bonus: "));
        item.setHealthBonus(input.readInt("New health bonus: "));
        item.setSpeedBonus(input.readInt("New speed bonus: "));
        item.setCritRate(input.readDouble("New crit rate 0-1: "));
        item.setDodgeRate(input.readDouble("New dodge rate 0-1: "));
        item.setPrice(input.readInt("New price: "));
        item.setRating(input.readDouble("New rating 0-5: "));
        dataManager.saveAllData();
        System.out.println("Equipment updated.");
    }

    private void deleteEquipment() {
        String keyword = input.readText("Equipment ID or name: ");
        if (input.confirm("Delete equipment " + keyword + "?") && dataManager.deleteEquipment(keyword)) {
            System.out.println("Equipment deleted.");
        } else {
            System.out.println("Equipment not deleted.");
        }
    }

    private void addTeam() {
        Team team = new Team(
                input.readText("Team ID: "),
                input.readText("Name: "),
                input.readInt("Wins: "),
                input.readInt("Losses: ")
        );
        dataManager.addTeam(team);
        System.out.println("Team added.");
    }

    private void editTeam() {
        Team team = dataManager.findTeamByIdOrName(input.readText("Team ID or name: "));
        if (team == null) {
            System.out.println("Team not found.");
            return;
        }
        team.setName(input.readText("New name: "));
        team.setMatchRecord(input.readInt("New wins: "), input.readInt("New losses: "));
        dataManager.saveAllData();
        System.out.println("Team updated.");
    }

    private void deleteTeam() {
        String keyword = input.readText("Team ID or name: ");
        if (input.confirm("Delete team " + keyword + "?") && dataManager.deleteTeam(keyword)) {
            System.out.println("Team deleted.");
        } else {
            System.out.println("Team not deleted.");
        }
    }

    private void addMatch() {
        String id = input.readText("Match ID: ");
        LocalDate date = readDate();
        Team teamA = dataManager.findTeamByIdOrName(input.readText("Team A ID or name: "));
        Team teamB = dataManager.findTeamByIdOrName(input.readText("Team B ID or name: "));
        if (teamA == null || teamB == null) {
            System.out.println("Team not found.");
            return;
        }
        MatchRecord match = dataManager.createSimpleMatch(id, date, teamA, teamB, readMatchResult());
        dataManager.addMatch(match);
        System.out.println("Match record added.");
    }

    private void editMatch() {
        String matchId = input.readText("Match ID to edit: ");
        MatchRecord match = dataManager.findMatchById(matchId);
        if (match == null) {
            System.out.println("Match record not found. Returning to menu.");
            return;
        }

        System.out.println("Current match: " + match.getSummary());
        String dateInput = input.readText("New date yyyy-MM-dd, or press Enter to keep " + match.getDate() + ": ");
        if (!dateInput.isEmpty()) {
            try {
                match.setDate(LocalDate.parse(dateInput));
                System.out.println("Match date updated.");
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Original date was kept.");
            }
        }

        MatchResult updatedResult = readOptionalMatchResult(match.getResult());
        match.setResult(updatedResult);

        if (input.confirm("Edit hero picks for this match?")) {
            editHeroPicksForMatch(match);
        }

        dataManager.saveAllData();
        System.out.println("Match record updated successfully.");
    }

    private MatchResult readOptionalMatchResult(MatchResult currentResult) {
        while (true) {
            String resultInput = input.readText("New result WIN/LOSS, or press Enter to keep " + currentResult + ": ");
            if (resultInput.isEmpty()) {
                return currentResult;
            }
            try {
                return MatchResult.valueOf(resultInput.toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid match result. Please enter WIN or LOSS.");
            }
        }
    }

    private void editHeroPicksForMatch(MatchRecord match) {
        System.out.println("Team A: " + match.getTeamA().getName());
        editHeroPicksForTeam(match, match.getTeamA());
        System.out.println("Team B: " + match.getTeamB().getName());
        editHeroPicksForTeam(match, match.getTeamB());
    }

    private void editHeroPicksForTeam(MatchRecord match, Team team) {
        for (Player player : team.getMembers()) {
            Hero currentHero = match.getHeroPickedBy(player);
            String currentHeroName = currentHero == null ? "No current hero" : currentHero.getName();
            String heroInput = input.readText(
                    "New hero ID or name for " + player.getName() + ", or press Enter to keep " + currentHeroName + ": "
            );
            if (heroInput.isEmpty()) {
                continue;
            }
            Hero newHero = dataManager.findHeroByIdOrName(heroInput);
            if (newHero == null) {
                System.out.println("Hero not found. The original hero pick was kept for " + player.getName() + ".");
                continue;
            }
            match.addHeroPick(player, newHero);
            System.out.println(player.getName() + " now uses " + newHero.getName() + ".");
        }
    }

    private void deleteMatch() {
        String id = input.readText("Match ID: ");
        if (input.confirm("Delete match " + id + "?") && dataManager.deleteMatch(id)) {
            System.out.println("Match record deleted.");
        } else {
            System.out.println("Match record not deleted.");
        }
    }

    private HeroType readHeroType() {
        System.out.println("Hero types: MAGE, TANK, ASSASSIN, WARRIOR, ARCHER, SUPPORT");
        return HeroType.valueOf(input.readText("Hero type: ").toUpperCase());
    }

    private EquipmentType readEquipmentType() {
        System.out.println("Equipment types: ATTACK, DEFENSE, MAGIC, MOVEMENT, JUNGLE");
        return EquipmentType.valueOf(input.readText("Equipment type: ").toUpperCase());
    }

    private MatchResult readMatchResult() {
        System.out.println("Results from Team A perspective: WIN, LOSS");
        return MatchResult.valueOf(input.readText("Result: ").toUpperCase());
    }

    private LocalDate readDate() {
        while (true) {
            try {
                return LocalDate.parse(input.readText("Date yyyy-MM-dd: "));
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format.");
            }
        }
    }
}
