import model.Admin;
import model.BattleReport;
import model.Equipment;
import model.EquipmentType;
import model.Hero;
import model.HeroType;
import model.MatchRecord;
import model.MatchResult;
import model.Person;
import model.Player;
import model.Team;
import service.AuthenticationService;
import service.CombatSimulator;
import service.GameDataManager;
import service.RankingService;
import service.RecommendationEngine;
import util.InputHelper;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Main {
    private final GameDataManager dataManager;
    private final AuthenticationService authenticationService;
    private final RankingService rankingService;
    private final CombatSimulator combatSimulator;
    private final RecommendationEngine recommendationEngine;
    private final InputHelper input;

    public Main() {
        this.dataManager = new GameDataManager();
        this.authenticationService = new AuthenticationService(dataManager);
        this.rankingService = new RankingService(dataManager);
        this.combatSimulator = new CombatSimulator();
        this.recommendationEngine = new RecommendationEngine();
        this.input = new InputHelper();
    }

    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        System.out.println("Honor of Kings Information Management System");
        System.out.println("Default admin: A001 / admin123");
        System.out.println("Default player example: P001 / p001");

        while (true) {
            Person user = login();
            if (user == null) {
                dataManager.saveAllData();
                System.out.println("Exit system.");
                return;
            }
            routeToRoleMenu(user);
        }
    }

    private void routeToRoleMenu(Person user) {
        if (user instanceof Admin) {
            System.out.println("Role verified: Admin. Entering administrator menu.");
            showAdminMenu((Admin) user);
        } else if (user instanceof Player) {
            System.out.println("Role verified: Player. Entering player menu.");
            showPlayerMenu((Player) user);
        } else {
            System.out.println("Unknown role. Access denied.");
        }
    }

    private Person login() {
        while (true) {
            System.out.println();
            System.out.println("Login Required");
            System.out.println("Please enter account and password before using the system.");
            System.out.println("1. Login");
            System.out.println("0. Exit");
            int choice = input.readInt("Choose: ");
            if (choice == 0) {
                return null;
            }
            if (choice != 1) {
                System.out.println("Invalid option.");
                continue;
            }

            String userId = input.readText("User ID: ");
            String password = input.readText("Password: ");
            Person user = authenticationService.login(userId, password);
            if (user != null) {
                System.out.println("Login successful: " + user.getBasicInfo());
                return user;
            }
            System.out.println("Login failed. Please check ID and password.");
        }
    }

    private void showAdminMenu(Admin admin) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println();
            System.out.println("Admin Menu - " + admin.getName());
            printCommonOptions();
            System.out.println("9. Data management");
            System.out.println("0. Logout");

            int choice = input.readInt("Choose: ");
            switch (choice) {
                case 1:
                    showPlayerLookup();
                    break;
                case 2:
                    showTeamOverview();
                    break;
                case 3:
                    showHeroDetails();
                    break;
                case 4:
                    showEquipmentStatistics();
                    break;
                case 5:
                    showMatchHistory();
                    break;
                case 6:
                    showLeaderboard();
                    break;
                case 7:
                    launchHeroCombatSimulator();
                    break;
                case 8:
                    showEquipmentRecommendations();
                    break;
                case 9:
                    showDataManagementMenu();
                    break;
                case 0:
                    dataManager.saveAllData();
                    System.out.println("Admin logged out.");
                    loggedIn = false;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private void showPlayerMenu(Player player) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println();
            System.out.println("Player Menu - " + player.getName());
            System.out.println("1. View my profile");
            System.out.println("2. Edit my basic information");
            System.out.println("3. View my match history");
            System.out.println("4. Team overview");
            System.out.println("5. Hero details");
            System.out.println("6. Equipment statistics");
            System.out.println("7. Leaderboard");
            System.out.println("8. Launch Hero Combat Simulator");
            System.out.println("9. Intelligent Equipment Recommendation");
            System.out.println("0. Logout");

            int choice = input.readInt("Choose: ");
            switch (choice) {
                case 1:
                    printPlayerDetails(player);
                    break;
                case 2:
                    editOwnProfile(player);
                    break;
                case 3:
                    printMatches(dataManager.getLastMatchesForPlayer(player, input.readInt("Last N matches: ")), player);
                    break;
                case 4:
                    showTeamOverview();
                    break;
                case 5:
                    showHeroDetails();
                    break;
                case 6:
                    showEquipmentStatistics();
                    break;
                case 7:
                    showLeaderboard();
                    break;
                case 8:
                    launchHeroCombatSimulator();
                    break;
                case 9:
                    showEquipmentRecommendations();
                    break;
                case 0:
                    dataManager.saveAllData();
                    System.out.println("Player logged out.");
                    loggedIn = false;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private void printCommonOptions() {
        System.out.println("1. Player lookup");
        System.out.println("2. Team overview");
        System.out.println("3. Hero details");
        System.out.println("4. Equipment statistics");
        System.out.println("5. Match history");
        System.out.println("6. Leaderboard");
        System.out.println("7. Launch Hero Combat Simulator");
        System.out.println("8. Intelligent Equipment Recommendation");
    }

    private void showPlayerLookup() {
        Player player = dataManager.findPlayerByIdOrName(input.readText("Player ID or name: "));
        if (player == null) {
            System.out.println("Player not found.");
            return;
        }
        printPlayerDetails(player);
    }

    private void printPlayerDetails(Player player) {
        System.out.println(player.getProfileSummary());
        System.out.println("Owned heroes:");
        for (Hero hero : player.getOwnedHeroes()) {
            System.out.println("- " + hero.getDetailSummary());
            System.out.println("  Equipped items:");
            for (Equipment item : hero.getEquippedItems()) {
                System.out.println("  * " + item.getStatisticsSummary());
            }
        }
    }

    private void showTeamOverview() {
        Team team = dataManager.findTeamByIdOrName(input.readText("Team ID or name: "));
        if (team == null) {
            System.out.println("Team not found.");
            return;
        }
        System.out.println(team.getOverview());
        System.out.println("Members:");
        for (Player member : team.getMembers()) {
            System.out.printf("- %s | Level: %d | Win Rate: %.2f%%%n",
                    member.getName(), member.getLevel(), member.getWinRate());
        }
    }

    private void showHeroDetails() {
        Hero hero = dataManager.findHeroByIdOrName(input.readText("Hero ID or name: "));
        if (hero == null) {
            System.out.println("Hero not found.");
            return;
        }
        System.out.println(hero.getDetailSummary());
        System.out.println("Compatible equipment:");
        for (Equipment item : hero.getCompatibleEquipment()) {
            System.out.println("- " + item.getStatisticsSummary());
        }
        System.out.println("Players who own this hero:");
        for (Player player : dataManager.findPlayersOwningHero(hero)) {
            System.out.println("- " + player.getName() + " (" + player.getTeamName() + ")");
        }
        printRecommendedEquipment(hero);
        System.out.println("Hero pick count in match records: " + dataManager.countHeroPicks(hero));
    }

    private void showEquipmentStatistics() {
        int limit = input.readInt("Show top X equipment: ");
        System.out.println("Formula: power score + rating * 10 + usage count * 1.5");
        int rank = 1;
        for (Equipment item : rankingService.topEquipmentByScore(limit)) {
            System.out.println(rank + ". " + item.getStatisticsSummary());
            rank++;
        }
    }

    private void showEquipmentRecommendations() {
        if (dataManager.getHeroes().isEmpty()) {
            System.out.println("No heroes are available for recommendation.");
            return;
        }
        if (dataManager.getEquipment().isEmpty()) {
            System.out.println("No equipment is available for recommendation.");
            return;
        }

        System.out.println();
        System.out.println("Intelligent Equipment Recommendation");
        Hero hero = selectHeroForRecommendation();
        if (hero == null) {
            System.out.println("Equipment recommendation cancelled.");
            return;
        }
        printRecommendedEquipment(hero);
    }

    private Hero selectHeroForRecommendation() {
        while (true) {
            printHeroSelectionList();
            String keyword = input.readText("Hero ID or name, or 0 to cancel: ");
            if ("0".equals(keyword)) {
                return null;
            }
            Hero hero = dataManager.findHeroByIdOrName(keyword);
            if (hero != null) {
                System.out.println("Selected hero: " + hero.getDetailSummary());
                return hero;
            }
            System.out.println("Hero not found. Please try again.");
        }
    }

    private void printRecommendedEquipment(Hero hero) {
        List<Equipment> recommendations = recommendationEngine.recommendEquipment(hero, dataManager.getEquipment());
        System.out.println("Recommended equipment:");
        System.out.println("Formula: type-based attribute match score + rating * 5 + usage count * 0.5");
        if (recommendations.isEmpty()) {
            System.out.println("- No compatible equipment is available for this hero.");
            return;
        }
        int rank = 1;
        for (Equipment item : recommendations) {
            System.out.println(rank + ". " + item.getStatisticsSummary());
            rank++;
        }
    }

    private void showMatchHistory() {
        System.out.println("1. By player");
        System.out.println("2. By team");
        int type = input.readInt("Choose: ");
        int limit = input.readInt("Last N matches: ");
        if (type == 1) {
            Player player = dataManager.findPlayerByIdOrName(input.readText("Player ID or name: "));
            if (player == null) {
                System.out.println("Player not found.");
                return;
            }
            printMatches(dataManager.getLastMatchesForPlayer(player, limit), player);
        } else if (type == 2) {
            Team team = dataManager.findTeamByIdOrName(input.readText("Team ID or name: "));
            if (team == null) {
                System.out.println("Team not found.");
                return;
            }
            printMatches(dataManager.getLastMatchesForTeam(team, limit), team);
        } else {
            System.out.println("Invalid option.");
        }
    }

    private void printMatches(List<MatchRecord> matches, Player player) {
        if (matches.isEmpty()) {
            System.out.println("No match records.");
            return;
        }
        int wins = 0;
        int losses = 0;
        for (MatchRecord match : matches) {
            String result = match.getResultForPlayer(player);
            if ("Win".equals(result)) {
                wins++;
            } else if ("Loss".equals(result)) {
                losses++;
            }
            Hero picked = match.getHeroPickedBy(player);
            String heroName = picked == null ? "No pick" : picked.getName();
            System.out.printf("%s | Opponent: %s | Result: %s | Hero: %s%n",
                    match.getDate(), match.getOpponentNameForPlayer(player), result, heroName);
        }
        System.out.println("Win/Loss in listed matches: " + wins + "/" + losses);
        printHeroPickRateForPlayer(matches, player);
    }

    private void printMatches(List<MatchRecord> matches, Team team) {
        if (matches.isEmpty()) {
            System.out.println("No match records.");
            return;
        }
        int wins = 0;
        int losses = 0;
        for (MatchRecord match : matches) {
            String result = match.getResultForTeam(team);
            if ("Win".equals(result)) {
                wins++;
            } else if ("Loss".equals(result)) {
                losses++;
            }
            System.out.printf("%s | Opponent: %s | Result: %s | Heroes picked: %s%n",
                    match.getDate(), match.getOpponentNameForTeam(team), result, formatHeroPicksForTeam(match, team));
        }
        System.out.println("Win/Loss in listed matches: " + wins + "/" + losses);
        printHeroPickRateForTeam(matches, team);
    }

    private void printHeroPickRateForPlayer(List<MatchRecord> matches, Player player) {
        Map<String, Integer> heroPickCounts = new LinkedHashMap<>();
        int totalPicks = 0;
        for (MatchRecord match : matches) {
            Hero picked = match.getHeroPickedBy(player);
            if (picked != null) {
                heroPickCounts.put(picked.getName(), heroPickCounts.getOrDefault(picked.getName(), 0) + 1);
                totalPicks++;
            }
        }
        printHeroPickRate(heroPickCounts, totalPicks);
    }

    private void printHeroPickRateForTeam(List<MatchRecord> matches, Team team) {
        Map<String, Integer> heroPickCounts = new LinkedHashMap<>();
        int totalPicks = 0;
        for (MatchRecord match : matches) {
            for (Map.Entry<Player, Hero> entry : match.getHeroPicks().entrySet()) {
                Player player = entry.getKey();
                Hero hero = entry.getValue();
                if (hero != null && player.getTeam() != null && player.getTeam().equals(team)) {
                    heroPickCounts.put(hero.getName(), heroPickCounts.getOrDefault(hero.getName(), 0) + 1);
                    totalPicks++;
                }
            }
        }
        printHeroPickRate(heroPickCounts, totalPicks);
    }

    private void printHeroPickRate(Map<String, Integer> heroPickCounts, int totalPicks) {
        System.out.println("Hero pick rate in listed matches:");
        if (totalPicks == 0) {
            System.out.println("- No hero picks available.");
            return;
        }
        for (Map.Entry<String, Integer> entry : heroPickCounts.entrySet()) {
            double rate = entry.getValue() * 100.0 / totalPicks;
            System.out.printf("- %s: %d/%d (%.2f%%)%n",
                    entry.getKey(), entry.getValue(), totalPicks, rate);
        }
    }

    private String formatHeroPicksForTeam(MatchRecord match, Team team) {
        List<String> heroNames = new ArrayList<>();
        for (Map.Entry<Player, Hero> entry : match.getHeroPicks().entrySet()) {
            Player player = entry.getKey();
            Hero hero = entry.getValue();
            if (hero != null && player.getTeam() != null && player.getTeam().equals(team)) {
                heroNames.add(player.getName() + " -> " + hero.getName());
            }
        }
        if (heroNames.isEmpty()) {
            return "No picks";
        }
        return String.join(", ", heroNames);
    }

    private void showLeaderboard() {
        System.out.println("1. Top players by win rate");
        System.out.println("2. Top players by level");
        System.out.println("3. Top players by number of matches");
        int type = input.readInt("Choose: ");
        int limit = input.readInt("Show top X players: ");
        List<Player> players;
        if (type == 1) {
            players = rankingService.topPlayersByWinRate(limit);
            System.out.println("Tie rule: win rate, then level, then total matches, then name.");
        } else if (type == 2) {
            players = rankingService.topPlayersByLevel(limit);
            System.out.println("Tie rule: level, then win rate, then name.");
        } else if (type == 3) {
            players = rankingService.topPlayersByMatches(limit);
            System.out.println("Tie rule: total matches, then win rate, then name.");
        } else {
            System.out.println("Invalid option.");
            return;
        }
        int rank = 1;
        for (Player player : players) {
            System.out.printf("%d. %s | Team: %s | Level: %d | Matches: %d | Win Rate: %.2f%%%n",
                    rank, player.getName(), player.getTeamName(), player.getLevel(),
                    player.getTotalMatches(), player.getWinRate());
            rank++;
        }
    }

    private void launchHeroCombatSimulator() {
        if (dataManager.getHeroes().isEmpty()) {
            System.out.println("No heroes are available for combat simulation.");
            return;
        }
        if (dataManager.getEquipment().isEmpty()) {
            System.out.println("No equipment is available for combat simulation.");
            return;
        }

        System.out.println();
        System.out.println("Launch Hero Combat Simulator");
        Hero firstHero = selectHeroForCombat("Select first hero");
        if (firstHero == null) {
            System.out.println("Combat simulation cancelled.");
            return;
        }
        List<Equipment> firstItems = selectEquipmentForCombat(firstHero.getName());

        Hero secondHero = selectHeroForCombat("Select second hero");
        if (secondHero == null) {
            System.out.println("Combat simulation cancelled.");
            return;
        }
        List<Equipment> secondItems = selectEquipmentForCombat(secondHero.getName());

        BattleReport report = combatSimulator.simulate(firstHero, firstItems, secondHero, secondItems);
        System.out.println();
        System.out.println(report.generateReport());
    }

    private Hero selectHeroForCombat(String title) {
        while (true) {
            System.out.println();
            System.out.println(title);
            printHeroSelectionList();
            String keyword = input.readText("Hero ID or name, or 0 to cancel: ");
            if ("0".equals(keyword)) {
                return null;
            }
            Hero hero = dataManager.findHeroByIdOrName(keyword);
            if (hero != null) {
                System.out.println("Selected hero: " + hero.getDetailSummary());
                return hero;
            }
            System.out.println("Hero not found. Please try again.");
        }
    }

    private List<Equipment> selectEquipmentForCombat(String heroName) {
        List<Equipment> selectedItems = new ArrayList<>();
        while (true) {
            System.out.println();
            System.out.println("Select equipment for " + heroName);
            System.out.println("Current selected items: " + selectedItems.size());
            printEquipmentSelectionList();
            String keyword = input.readText("Equipment ID or name, 0 to finish: ");
            if ("0".equals(keyword)) {
                return selectedItems;
            }
            Equipment item = dataManager.findEquipmentByIdOrName(keyword);
            if (item == null) {
                System.out.println("Equipment not found. Please try again.");
                continue;
            }
            if (selectedItems.contains(item)) {
                System.out.println("This equipment has already been selected.");
                continue;
            }
            selectedItems.add(item);
            System.out.println("Added equipment: " + item.getStatisticsSummary());
        }
    }

    private void printHeroSelectionList() {
        for (Hero hero : dataManager.getHeroes()) {
            System.out.println("- " + hero.getId() + " | " + hero.getName() + " | " + hero.getType()
                    + " | ATK " + hero.getAttack() + " | DEF " + hero.getDefense() + " | HP " + hero.getHealth());
        }
    }

    private void printEquipmentSelectionList() {
        for (Equipment item : dataManager.getEquipment()) {
            System.out.println("- " + item.getId() + " | " + item.getName() + " | " + item.getType()
                    + " | ATK +" + item.getAttackBonus()
                    + " | MAG +" + item.getMagicBonus()
                    + " | DEF +" + item.getDefenseBonus()
                    + " | HP +" + item.getHpBonus()
                    + " | SPD +" + item.getSpeedBonus()
                    + " | CRIT +" + String.format("%.1f%%", item.getCritRate() * 100)
                    + " | DODGE +" + String.format("%.1f%%", item.getDodgeRate() * 100));
        }
    }

    private void editOwnProfile(Player player) {
        String name = input.readText("New name: ");
        String password = input.readText("New password: ");
        try {
            player.setName(name);
            player.setPassword(password);
            dataManager.saveAllData();
            System.out.println("Profile updated.");
        } catch (IllegalArgumentException e) {
            System.out.println("Update failed: " + e.getMessage());
        }
    }

    private void showDataManagementMenu() {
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
