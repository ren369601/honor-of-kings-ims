package ui;

import model.Admin;
import model.Person;
import model.Player;
import service.AuthenticationService;
import service.CombatSimulator;
import service.GameDataManager;
import service.RankingService;
import service.RecommendationEngine;
import util.InputHelper;

public class ConsoleApplication {
    private final GameDataManager dataManager;
    private final AuthenticationService authenticationService;
    private final AdminMenu adminMenu;
    private final PlayerMenu playerMenu;
    private final InputHelper input;

    public ConsoleApplication() {
        this.dataManager = new GameDataManager();
        this.authenticationService = new AuthenticationService(dataManager);
        RankingService rankingService = new RankingService(dataManager);
        CombatSimulator combatSimulator = new CombatSimulator();
        RecommendationEngine recommendationEngine = new RecommendationEngine();
        ConsolePrinter printer = new ConsolePrinter();
        this.input = new InputHelper();

        CommonFeatureController commonFeatures = new CommonFeatureController(dataManager, rankingService,
                combatSimulator, recommendationEngine, input, printer);
        DataManagementController dataManagement = new DataManagementController(dataManager, input);
        this.adminMenu = new AdminMenu(dataManager, commonFeatures, dataManagement, input);
        this.playerMenu = new PlayerMenu(dataManager, commonFeatures, printer, input);
    }

    public void run() {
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
            adminMenu.show((Admin) user);
        } else if (user instanceof Player) {
            System.out.println("Role verified: Player. Entering player menu.");
            playerMenu.show((Player) user);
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
}
