package ui;

import model.Admin;
import service.GameDataManager;
import util.InputHelper;

public class AdminMenu {
    private final GameDataManager dataManager;
    private final CommonFeatureController commonFeatures;
    private final DataManagementController dataManagement;
    private final InputHelper input;

    public AdminMenu(GameDataManager dataManager, CommonFeatureController commonFeatures,
                     DataManagementController dataManagement, InputHelper input) {
        this.dataManager = dataManager;
        this.commonFeatures = commonFeatures;
        this.dataManagement = dataManagement;
        this.input = input;
    }

    public void show(Admin admin) {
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
                    commonFeatures.showPlayerLookup();
                    break;
                case 2:
                    commonFeatures.showTeamOverview();
                    break;
                case 3:
                    commonFeatures.showHeroDetails();
                    break;
                case 4:
                    commonFeatures.showEquipmentStatistics();
                    break;
                case 5:
                    commonFeatures.showMatchHistory();
                    break;
                case 6:
                    commonFeatures.showLeaderboard();
                    break;
                case 7:
                    commonFeatures.launchHeroCombatSimulator();
                    break;
                case 8:
                    commonFeatures.showEquipmentRecommendations();
                    break;
                case 9:
                    dataManagement.showMenu();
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
}
