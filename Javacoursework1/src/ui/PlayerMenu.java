package ui;

import model.Player;
import service.GameDataManager;
import util.InputHelper;

public class PlayerMenu {
    private final GameDataManager dataManager;
    private final CommonFeatureController commonFeatures;
    private final ConsolePrinter printer;
    private final InputHelper input;

    public PlayerMenu(GameDataManager dataManager, CommonFeatureController commonFeatures,
                      ConsolePrinter printer, InputHelper input) {
        this.dataManager = dataManager;
        this.commonFeatures = commonFeatures;
        this.printer = printer;
        this.input = input;
    }

    public void show(Player player) {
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
                    printer.printPlayerDetails(player);
                    break;
                case 2:
                    editOwnProfile(player);
                    break;
                case 3:
                    printer.printMatches(dataManager.getLastMatchesForPlayer(player, input.readInt("Last N matches: ")), player);
                    break;
                case 4:
                    commonFeatures.showTeamOverview();
                    break;
                case 5:
                    commonFeatures.showHeroDetails();
                    break;
                case 6:
                    commonFeatures.showEquipmentStatistics();
                    break;
                case 7:
                    commonFeatures.showLeaderboard();
                    break;
                case 8:
                    commonFeatures.launchHeroCombatSimulator();
                    break;
                case 9:
                    commonFeatures.showEquipmentRecommendations();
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
}
