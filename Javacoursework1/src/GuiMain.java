import model.Admin;
import model.BattleReport;
import model.Equipment;
import model.Hero;
import model.MatchRecord;
import model.Person;
import model.Player;
import model.Team;
import service.AuthenticationService;
import service.CombatSimulator;
import service.GameDataManager;
import service.RankingService;
import service.RecommendationEngine;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GuiMain extends JFrame {
    private final GameDataManager dataManager;
    private final AuthenticationService authenticationService;
    private final RankingService rankingService;
    private final CombatSimulator combatSimulator;
    private final RecommendationEngine recommendationEngine;

    private final CardLayout cardLayout;
    private final JPanel rootPanel;
    private JTextField userIdField;
    private JPasswordField passwordField;
    private JTextArea outputArea;
    private Person currentUser;

    public GuiMain() {
        this.dataManager = new GameDataManager();
        this.authenticationService = new AuthenticationService(dataManager);
        this.rankingService = new RankingService(dataManager);
        this.combatSimulator = new CombatSimulator();
        this.recommendationEngine = new RecommendationEngine();
        this.cardLayout = new CardLayout();
        this.rootPanel = new JPanel(cardLayout);

        setTitle("Honor of Kings IMS - GUI Extension");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 720);
        setLocationRelativeTo(null);

        rootPanel.add(createLoginPanel(), "login");
        rootPanel.add(createMainPanel(), "main");
        add(rootPanel);
        cardLayout.show(rootPanel, "login");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GuiMain().setVisible(true));
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Honor of Kings Information Management System");
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);

        JLabel hint = new JLabel("Default admin: A001 / admin123");
        gbc.gridy = 1;
        panel.add(hint, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(new JLabel("User ID:"), gbc);

        userIdField = new JTextField("A001", 20);
        gbc.gridx = 1;
        panel.add(userIdField, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        panel.add(new JLabel("Password:"), gbc);

        passwordField = new JPasswordField("admin123", 20);
        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(event -> login());
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(loginButton, gbc);

        return panel;
    }

    private JPanel createMainPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel title = new JLabel("GUI Dashboard");
        JButton logoutButton = new JButton("Logout and Save");
        logoutButton.addActionListener(event -> logout());
        topPanel.add(title, BorderLayout.WEST);
        topPanel.add(logoutButton, BorderLayout.EAST);

        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Players", createPlayersPanel());
        tabs.addTab("Teams", createTeamsPanel());
        tabs.addTab("Heroes", createHeroesPanel());
        tabs.addTab("Equipment", createEquipmentPanel());
        tabs.addTab("Matches", createMatchesPanel());
        tabs.addTab("Leaderboard", createLeaderboardPanel());
        tabs.addTab("Recommendation", createRecommendationPanel());
        tabs.addTab("Combat Simulator", createCombatPanel());

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(tabs, BorderLayout.WEST);
        panel.add(new JScrollPane(outputArea), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createPlayersPanel() {
        JPanel panel = createVerticalPanel();
        JButton listButton = new JButton("List Players");
        JButton searchButton = new JButton("Search Player");
        JButton addButton = new JButton("Add Player");

        listButton.addActionListener(event -> showAllPlayers());
        searchButton.addActionListener(event -> searchPlayer());
        addButton.addActionListener(event -> addPlayerFromGui());

        panel.add(listButton);
        panel.add(searchButton);
        panel.add(addButton);
        return panel;
    }

    private JPanel createTeamsPanel() {
        JPanel panel = createVerticalPanel();
        JButton listButton = new JButton("List Teams");
        JButton searchButton = new JButton("Search Team");

        listButton.addActionListener(event -> showAllTeams());
        searchButton.addActionListener(event -> searchTeam());

        panel.add(listButton);
        panel.add(searchButton);
        return panel;
    }

    private JPanel createHeroesPanel() {
        JPanel panel = createVerticalPanel();
        JButton listButton = new JButton("List Heroes");
        JButton searchButton = new JButton("Search Hero");

        listButton.addActionListener(event -> showAllHeroes());
        searchButton.addActionListener(event -> searchHero());

        panel.add(listButton);
        panel.add(searchButton);
        return panel;
    }

    private JPanel createEquipmentPanel() {
        JPanel panel = createVerticalPanel();
        JButton listButton = new JButton("List Equipment");
        JButton topButton = new JButton("Top Equipment");

        listButton.addActionListener(event -> showAllEquipment());
        topButton.addActionListener(event -> showTopEquipment());

        panel.add(listButton);
        panel.add(topButton);
        return panel;
    }

    private JPanel createMatchesPanel() {
        JPanel panel = createVerticalPanel();
        JButton listButton = new JButton("List Matches");
        JButton playerButton = new JButton("Player Match History");
        JButton teamButton = new JButton("Team Match History");

        listButton.addActionListener(event -> showAllMatches());
        playerButton.addActionListener(event -> showPlayerMatches());
        teamButton.addActionListener(event -> showTeamMatches());

        panel.add(listButton);
        panel.add(playerButton);
        panel.add(teamButton);
        return panel;
    }

    private JPanel createLeaderboardPanel() {
        JPanel panel = createVerticalPanel();
        JButton winRateButton = new JButton("Top Win Rate");
        JButton levelButton = new JButton("Top Level");
        JButton matchesButton = new JButton("Top Matches");

        winRateButton.addActionListener(event -> printPlayers("Top Players by Win Rate", rankingService.topPlayersByWinRate(10)));
        levelButton.addActionListener(event -> printPlayers("Top Players by Level", rankingService.topPlayersByLevel(10)));
        matchesButton.addActionListener(event -> printPlayers("Top Players by Matches", rankingService.topPlayersByMatches(10)));

        panel.add(winRateButton);
        panel.add(levelButton);
        panel.add(matchesButton);
        return panel;
    }

    private JPanel createRecommendationPanel() {
        JPanel panel = createVerticalPanel();
        JButton recommendButton = new JButton("Recommend Equipment");
        recommendButton.addActionListener(event -> recommendEquipment());
        panel.add(recommendButton);
        return panel;
    }

    private JPanel createCombatPanel() {
        JPanel panel = createVerticalPanel();
        JButton launchButton = new JButton("Launch Battle");
        launchButton.addActionListener(event -> launchCombatSimulation());
        panel.add(launchButton);
        return panel;
    }

    private JPanel createVerticalPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return panel;
    }

    private void login() {
        String userId = userIdField.getText().trim();
        String password = new String(passwordField.getPassword());
        Person user = authenticationService.login(userId, password);
        if (user == null) {
            JOptionPane.showMessageDialog(this, "Login failed. Please check ID and password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        currentUser = user;
        outputArea.setText("Login successful: " + user.getBasicInfo() + "\n");
        cardLayout.show(rootPanel, "main");
    }

    private void logout() {
        dataManager.saveAllData();
        currentUser = null;
        userIdField.setText("");
        passwordField.setText("");
        cardLayout.show(rootPanel, "login");
    }

    private void showAllPlayers() {
        StringBuilder sb = new StringBuilder("All Players\n\n");
        for (Player player : dataManager.getPlayers()) {
            sb.append(player.getProfileSummary()).append("\n");
        }
        outputArea.setText(sb.toString());
    }

    private void searchPlayer() {
        String keyword = askText("Player ID or name:");
        if (keyword == null) {
            return;
        }
        Player player = dataManager.findPlayerByIdOrName(keyword);
        if (player == null) {
            outputArea.setText("Player not found.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append(player.getProfileSummary()).append("\n\nOwned heroes:\n");
        for (Hero hero : player.getOwnedHeroes()) {
            sb.append("- ").append(hero.getDetailSummary()).append("\n");
            for (Equipment item : hero.getEquippedItems()) {
                sb.append("  * ").append(item.getStatisticsSummary()).append("\n");
            }
        }
        outputArea.setText(sb.toString());
    }

    private void addPlayerFromGui() {
        if (!(currentUser instanceof Admin)) {
            JOptionPane.showMessageDialog(this, "Only Admin users can add players.", "Access Denied", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField passwordField = new JTextField();
        JTextField levelField = new JTextField();
        JTextField winsField = new JTextField();
        JTextField lossesField = new JTextField();
        JTextField teamField = new JTextField();
        JPanel form = new JPanel(new GridBagLayout());
        addFormRow(form, 0, "Player ID:", idField);
        addFormRow(form, 1, "Name:", nameField);
        addFormRow(form, 2, "Password:", passwordField);
        addFormRow(form, 3, "Level:", levelField);
        addFormRow(form, 4, "Wins:", winsField);
        addFormRow(form, 5, "Losses:", lossesField);
        addFormRow(form, 6, "Team ID:", teamField);

        int result = JOptionPane.showConfirmDialog(this, form, "Add Player", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            Player player = new Player(
                    idField.getText(),
                    nameField.getText(),
                    passwordField.getText(),
                    Integer.parseInt(levelField.getText().trim()),
                    Integer.parseInt(winsField.getText().trim()),
                    Integer.parseInt(lossesField.getText().trim())
            );
            dataManager.addPlayer(player, teamField.getText());
            outputArea.setText("Player added successfully:\n" + player.getProfileSummary());
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, "Add player failed: " + e.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showAllTeams() {
        StringBuilder sb = new StringBuilder("All Teams\n\n");
        for (Team team : dataManager.getTeams()) {
            sb.append(team.getOverview()).append("\n");
            for (Player member : team.getMembers()) {
                sb.append("  - ").append(member.getName()).append(" | Level: ").append(member.getLevel()).append("\n");
            }
            sb.append("\n");
        }
        outputArea.setText(sb.toString());
    }

    private void searchTeam() {
        String keyword = askText("Team ID or name:");
        if (keyword == null) {
            return;
        }
        Team team = dataManager.findTeamByIdOrName(keyword);
        if (team == null) {
            outputArea.setText("Team not found.");
            return;
        }
        StringBuilder sb = new StringBuilder(team.getOverview()).append("\n\nMembers:\n");
        for (Player member : team.getMembers()) {
            sb.append("- ").append(member.getProfileSummary()).append("\n");
        }
        outputArea.setText(sb.toString());
    }

    private void showAllHeroes() {
        StringBuilder sb = new StringBuilder("All Heroes\n\n");
        for (Hero hero : dataManager.getHeroes()) {
            sb.append(hero.getId()).append(" | ").append(hero.getDetailSummary()).append("\n");
        }
        outputArea.setText(sb.toString());
    }

    private void searchHero() {
        String keyword = askText("Hero ID or name:");
        if (keyword == null) {
            return;
        }
        Hero hero = dataManager.findHeroByIdOrName(keyword);
        if (hero == null) {
            outputArea.setText("Hero not found.");
            return;
        }
        StringBuilder sb = new StringBuilder(hero.getDetailSummary()).append("\n\nCompatible equipment:\n");
        for (Equipment item : hero.getCompatibleEquipment()) {
            sb.append("- ").append(item.getStatisticsSummary()).append("\n");
        }
        sb.append("\nRecommended equipment:\n");
        for (Equipment item : recommendationEngine.recommendEquipment(hero, dataManager.getEquipment())) {
            sb.append("- ").append(item.getStatisticsSummary()).append("\n");
        }
        outputArea.setText(sb.toString());
    }

    private void showAllEquipment() {
        StringBuilder sb = new StringBuilder("All Equipment\n\n");
        for (Equipment item : dataManager.getEquipment()) {
            sb.append(item.getId()).append(" | ").append(item.getStatisticsSummary()).append("\n");
        }
        outputArea.setText(sb.toString());
    }

    private void showTopEquipment() {
        StringBuilder sb = new StringBuilder("Top Equipment by Ranking Score\n\n");
        int rank = 1;
        for (Equipment item : rankingService.topEquipmentByScore(10)) {
            sb.append(rank).append(". ").append(item.getStatisticsSummary()).append("\n");
            rank++;
        }
        outputArea.setText(sb.toString());
    }

    private void showAllMatches() {
        StringBuilder sb = new StringBuilder("All Match Records\n\n");
        for (MatchRecord match : dataManager.getMatches()) {
            sb.append(match.getSummary()).append("\n");
            appendHeroPicks(sb, match);
            sb.append("\n");
        }
        outputArea.setText(sb.toString());
    }

    private void showPlayerMatches() {
        String keyword = askText("Player ID or name:");
        if (keyword == null) {
            return;
        }
        Player player = dataManager.findPlayerByIdOrName(keyword);
        if (player == null) {
            outputArea.setText("Player not found.");
            return;
        }
        StringBuilder sb = new StringBuilder("Match history for ").append(player.getName()).append("\n\n");
        for (MatchRecord match : dataManager.getLastMatchesForPlayer(player, 10)) {
            Hero picked = match.getHeroPickedBy(player);
            String heroName = picked == null ? "No pick" : picked.getName();
            sb.append(match.getDate()).append(" | Opponent: ")
                    .append(match.getOpponentNameForPlayer(player)).append(" | Result: ")
                    .append(match.getResultForPlayer(player)).append(" | Hero: ")
                    .append(heroName).append("\n");
        }
        outputArea.setText(sb.toString());
    }

    private void showTeamMatches() {
        String keyword = askText("Team ID or name:");
        if (keyword == null) {
            return;
        }
        Team team = dataManager.findTeamByIdOrName(keyword);
        if (team == null) {
            outputArea.setText("Team not found.");
            return;
        }
        StringBuilder sb = new StringBuilder("Match history for ").append(team.getName()).append("\n\n");
        for (MatchRecord match : dataManager.getLastMatchesForTeam(team, 10)) {
            sb.append(match.getDate()).append(" | Opponent: ")
                    .append(match.getOpponentNameForTeam(team)).append(" | Result: ")
                    .append(match.getResultForTeam(team)).append("\n");
        }
        outputArea.setText(sb.toString());
    }

    private void printPlayers(String title, List<Player> players) {
        StringBuilder sb = new StringBuilder(title).append("\n\n");
        int rank = 1;
        for (Player player : players) {
            sb.append(rank).append(". ").append(player.getProfileSummary())
                    .append(" | Matches: ").append(player.getTotalMatches()).append("\n");
            rank++;
        }
        outputArea.setText(sb.toString());
    }

    private void recommendEquipment() {
        Hero hero = chooseHero("Choose a hero for equipment recommendation");
        if (hero == null) {
            return;
        }
        List<Equipment> recommendations = recommendationEngine.recommendEquipment(hero, dataManager.getEquipment());
        StringBuilder sb = new StringBuilder("Recommended equipment for ")
                .append(hero.getName()).append("\n\n");
        if (recommendations.isEmpty()) {
            sb.append("No compatible equipment is available.");
        } else {
            int rank = 1;
            for (Equipment item : recommendations) {
                sb.append(rank).append(". ").append(item.getStatisticsSummary()).append("\n");
                rank++;
            }
        }
        outputArea.setText(sb.toString());
    }

    private void launchCombatSimulation() {
        Hero firstHero = chooseHero("Choose the first hero");
        if (firstHero == null) {
            return;
        }
        List<Equipment> firstItems = chooseEquipment("Choose equipment for " + firstHero.getName());

        Hero secondHero = chooseHero("Choose the second hero");
        if (secondHero == null) {
            return;
        }
        List<Equipment> secondItems = chooseEquipment("Choose equipment for " + secondHero.getName());

        BattleReport report = combatSimulator.simulate(firstHero, firstItems, secondHero, secondItems);
        outputArea.setText(report.generateReport());
    }

    private Hero chooseHero(String title) {
        DefaultListModel<Hero> model = new DefaultListModel<>();
        for (Hero hero : dataManager.getHeroes()) {
            model.addElement(hero);
        }
        JList<Hero> list = new JList<>(model);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setCellRenderer((jList, value, index, isSelected, cellHasFocus) -> {
            JLabel label = new JLabel(value.getId() + " | " + value.getDetailSummary());
            if (isSelected) {
                label.setOpaque(true);
                label.setBackground(jList.getSelectionBackground());
                label.setForeground(jList.getSelectionForeground());
            }
            return label;
        });

        int result = JOptionPane.showConfirmDialog(this, new JScrollPane(list), title, JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) {
            return null;
        }
        return list.getSelectedValue();
    }

    private List<Equipment> chooseEquipment(String title) {
        DefaultListModel<Equipment> model = new DefaultListModel<>();
        for (Equipment item : dataManager.getEquipment()) {
            model.addElement(item);
        }
        JList<Equipment> list = new JList<>(model);
        list.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        list.setCellRenderer((jList, value, index, isSelected, cellHasFocus) -> {
            JLabel label = new JLabel(value.getId() + " | " + value.getStatisticsSummary());
            if (isSelected) {
                label.setOpaque(true);
                label.setBackground(jList.getSelectionBackground());
                label.setForeground(jList.getSelectionForeground());
            }
            return label;
        });

        int result = JOptionPane.showConfirmDialog(this, new JScrollPane(list), title, JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) {
            return new ArrayList<>();
        }
        return new ArrayList<>(list.getSelectedValuesList());
    }

    private void appendHeroPicks(StringBuilder sb, MatchRecord match) {
        for (Map.Entry<Player, Hero> entry : match.getHeroPicks().entrySet()) {
            sb.append("  - ").append(entry.getKey().getName())
                    .append(" picked ").append(entry.getValue().getName()).append("\n");
        }
    }

    private void addFormRow(JPanel panel, int row, String labelText, JTextField field) {
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.insets = new Insets(4, 4, 4, 4);
        labelConstraints.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel(labelText), labelConstraints);

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.insets = new Insets(4, 4, 4, 4);
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.weightx = 1.0;
        panel.add(field, fieldConstraints);
    }

    private String askText(String message) {
        String value = JOptionPane.showInputDialog(this, message);
        if (value == null) {
            return null;
        }
        return value.trim();
    }
}
