package ui;

import model.BattleReport;
import model.Equipment;
import model.Hero;
import model.Player;
import model.Team;
import service.CombatSimulator;
import service.GameDataManager;
import service.RankingService;
import service.RecommendationEngine;
import util.InputHelper;

import java.util.ArrayList;
import java.util.List;

public class CommonFeatureController {
    private final GameDataManager dataManager;
    private final RankingService rankingService;
    private final CombatSimulator combatSimulator;
    private final RecommendationEngine recommendationEngine;
    private final InputHelper input;
    private final ConsolePrinter printer;

    public CommonFeatureController(GameDataManager dataManager, RankingService rankingService,
                                   CombatSimulator combatSimulator, RecommendationEngine recommendationEngine,
                                   InputHelper input, ConsolePrinter printer) {
        this.dataManager = dataManager;
        this.rankingService = rankingService;
        this.combatSimulator = combatSimulator;
        this.recommendationEngine = recommendationEngine;
        this.input = input;
        this.printer = printer;
    }

    public void showPlayerLookup() {
        Player player = dataManager.findPlayerByIdOrName(input.readText("Player ID or name: "));
        if (player == null) {
            System.out.println("Player not found.");
            return;
        }
        printer.printPlayerDetails(player);
    }

    public void showTeamOverview() {
        Team team = dataManager.findTeamByIdOrName(input.readText("Team ID or name: "));
        if (team == null) {
            System.out.println("Team not found.");
            return;
        }
        printer.printTeamOverview(team);
    }

    public void showHeroDetails() {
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

    public void showEquipmentStatistics() {
        int limit = input.readInt("Show top X equipment: ");
        System.out.println("Formula: power score + rating * 10 + usage count * 1.5");
        int rank = 1;
        for (Equipment item : rankingService.topEquipmentByScore(limit)) {
            System.out.println(rank + ". " + item.getStatisticsSummary());
            rank++;
        }
    }

    public void showEquipmentRecommendations() {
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

    public void showMatchHistory() {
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
            printer.printMatches(dataManager.getLastMatchesForPlayer(player, limit), player);
        } else if (type == 2) {
            Team team = dataManager.findTeamByIdOrName(input.readText("Team ID or name: "));
            if (team == null) {
                System.out.println("Team not found.");
                return;
            }
            printer.printMatches(dataManager.getLastMatchesForTeam(team, limit), team);
        } else {
            System.out.println("Invalid option.");
        }
    }

    public void showLeaderboard() {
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

    public void launchHeroCombatSimulator() {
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

    private Hero selectHeroForRecommendation() {
        while (true) {
            printer.printHeroSelectionList(dataManager.getHeroes());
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
        printer.printRecommendedEquipment(recommendationEngine.recommendEquipment(hero, dataManager.getEquipment()));
    }

    private Hero selectHeroForCombat(String title) {
        while (true) {
            System.out.println();
            System.out.println(title);
            printer.printHeroSelectionList(dataManager.getHeroes());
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
            printer.printEquipmentSelectionList(dataManager.getEquipment());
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
}
