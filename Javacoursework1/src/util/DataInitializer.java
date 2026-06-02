package util;

import model.Admin;
import model.Equipment;
import model.Hero;
import model.MatchRecord;
import model.Player;
import model.Team;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DataInitializer {
    public InitialData createInitialData() {
        List<Admin> admins = createAdmins();
        List<Equipment> equipment = createEquipment();
        List<Hero> heroes = createHeroes();
        List<Player> players = createPlayers();
        List<Team> teams = createTeams();

        linkHeroEquipment(heroes, equipment);
        assignHeroesToPlayers(players, heroes);
        assignPlayersToTeams(players, teams);

        List<MatchRecord> matches = createMatches(teams);

        return new InitialData(admins, players, teams, heroes, equipment, matches);
    }

    private List<Admin> createAdmins() {
        List<Admin> admins = new ArrayList<>();
        admins.add(new Admin("A001", "System Admin", "admin123"));
        admins.add(new Admin("A002", "Data Manager", "manager123"));
        return admins;
    }

    private List<Equipment> createEquipment() {
        List<Equipment> equipment = new ArrayList<>();
        equipment.add(new Equipment("E001", "Shadow Blade", Equipment.EquipmentType.ATTACK, 85, 0, 0, 0, 2070, 4.7));
        equipment.add(new Equipment("E002", "Storm Bow", Equipment.EquipmentType.ATTACK, 70, 0, 0, 0, 1840, 4.4));
        equipment.add(new Equipment("E003", "Dawn Breaker", Equipment.EquipmentType.ATTACK, 90, 0, 0, 0, 3400, 4.8));
        equipment.add(new Equipment("E004", "Piercing Spear", Equipment.EquipmentType.ATTACK, 60, 0, 10, 0, 1940, 4.2));
        equipment.add(new Equipment("E005", "Arcane Staff", Equipment.EquipmentType.MAGIC, 0, 90, 0, 0, 2300, 4.6));
        equipment.add(new Equipment("E006", "Frozen Orb", Equipment.EquipmentType.MAGIC, 0, 70, 20, 300, 2100, 4.3));
        equipment.add(new Equipment("E007", "Void Tome", Equipment.EquipmentType.MAGIC, 0, 85, 0, 0, 2240, 4.5));
        equipment.add(new Equipment("E008", "Echo Wand", Equipment.EquipmentType.MAGIC, 0, 75, 0, 100, 2150, 4.1));
        equipment.add(new Equipment("E009", "Guardian Armor", Equipment.EquipmentType.DEFENSE, 0, 0, 90, 900, 2180, 4.5));
        equipment.add(new Equipment("E010", "Phoenix Shield", Equipment.EquipmentType.DEFENSE, 0, 0, 75, 1000, 2350, 4.6));
        equipment.add(new Equipment("E011", "Stone Mantle", Equipment.EquipmentType.DEFENSE, 0, 0, 100, 600, 1960, 4.0));
        equipment.add(new Equipment("E012", "Iron Heart", Equipment.EquipmentType.DEFENSE, 0, 0, 80, 800, 2050, 4.2));
        equipment.add(new Equipment("E013", "Swift Boots", Equipment.EquipmentType.MOVEMENT, 20, 0, 0, 0, 710, 4.1));
        equipment.add(new Equipment("E014", "Calm Boots", Equipment.EquipmentType.MOVEMENT, 0, 20, 10, 0, 710, 4.0));
        equipment.add(new Equipment("E015", "Hunter Knife", Equipment.EquipmentType.JUNGLE, 45, 0, 0, 0, 750, 4.2));
        equipment.add(new Equipment("E016", "Jungle Axe", Equipment.EquipmentType.JUNGLE, 55, 0, 20, 250, 1750, 4.4));
        equipment.add(new Equipment("E017", "Support Gem", Equipment.EquipmentType.SUPPORT, 0, 20, 20, 500, 1200, 4.3));
        equipment.add(new Equipment("E018", "Healing Bell", Equipment.EquipmentType.SUPPORT, 0, 30, 30, 600, 1800, 4.5));
        equipment.add(new Equipment("E019", "Blood Fang", Equipment.EquipmentType.ATTACK, 75, 0, 0, 200, 2000, 4.4));
        equipment.add(new Equipment("E020", "Sage Cloak", Equipment.EquipmentType.MAGIC, 0, 65, 40, 500, 2080, 4.2));
        return equipment;
    }

    private List<Hero> createHeroes() {
        List<Hero> heroes = new ArrayList<>();
        heroes.add(new Hero("H001", "Li Bai", Hero.HeroType.ASSASSIN, 92, 45, 3300, 8));
        heroes.add(new Hero("H002", "Han Xin", Hero.HeroType.ASSASSIN, 88, 42, 3400, 9));
        heroes.add(new Hero("H003", "Zhao Yun", Hero.HeroType.FIGHTER, 82, 65, 3900, 6));
        heroes.add(new Hero("H004", "Lu Bu", Hero.HeroType.FIGHTER, 90, 70, 4200, 7));
        heroes.add(new Hero("H005", "Diaochan", Hero.HeroType.MAGE, 55, 40, 3100, 8));
        heroes.add(new Hero("H006", "Angela", Hero.HeroType.MAGE, 50, 38, 3000, 5));
        heroes.add(new Hero("H007", "Hou Yi", Hero.HeroType.MARKSMAN, 86, 35, 3200, 4));
        heroes.add(new Hero("H008", "Sun Shangxiang", Hero.HeroType.MARKSMAN, 90, 36, 3150, 6));
        heroes.add(new Hero("H009", "Zhang Fei", Hero.HeroType.TANK, 58, 90, 5200, 5));
        heroes.add(new Hero("H010", "Lian Po", Hero.HeroType.TANK, 60, 95, 5400, 4));
        heroes.add(new Hero("H011", "Cai Wenji", Hero.HeroType.SUPPORT, 35, 45, 3600, 3));
        heroes.add(new Hero("H012", "Da Qiao", Hero.HeroType.SUPPORT, 42, 48, 3500, 6));
        heroes.add(new Hero("H013", "Mulan", Hero.HeroType.FIGHTER, 84, 60, 3800, 8));
        heroes.add(new Hero("H014", "Mai Shiranui", Hero.HeroType.MAGE, 62, 35, 3050, 9));
        heroes.add(new Hero("H015", "Marco Polo", Hero.HeroType.MARKSMAN, 83, 34, 3100, 7));
        return heroes;
    }

    private List<Player> createPlayers() {
        List<Player> players = new ArrayList<>();
        players.add(new Player("P001", "Nova", "p001", 30, 28, 12));
        players.add(new Player("P002", "Blade", "p002", 28, 24, 14));
        players.add(new Player("P003", "Echo", "p003", 26, 20, 16));
        players.add(new Player("P004", "Aegis", "p004", 27, 21, 15));
        players.add(new Player("P005", "Lotus", "p005", 25, 18, 16));
        players.add(new Player("P006", "Falcon", "p006", 29, 26, 13));
        players.add(new Player("P007", "Comet", "p007", 24, 16, 17));
        players.add(new Player("P008", "Ember", "p008", 27, 22, 12));
        players.add(new Player("P009", "Harbor", "p009", 23, 15, 18));
        players.add(new Player("P010", "Misty", "p010", 26, 19, 14));
        players.add(new Player("P011", "Orion", "p011", 31, 30, 11));
        players.add(new Player("P012", "Quartz", "p012", 22, 14, 17));
        players.add(new Player("P013", "Raven", "p013", 28, 23, 13));
        players.add(new Player("P014", "Saber", "p014", 25, 18, 18));
        players.add(new Player("P015", "Violet", "p015", 27, 21, 13));
        return players;
    }

    private List<Team> createTeams() {
        List<Team> teams = new ArrayList<>();
        teams.add(new Team("T001", "Dragon Guard", 18, 8));
        teams.add(new Team("T002", "Phoenix Wing", 16, 10));
        teams.add(new Team("T003", "Tiger Roar", 15, 11));
        return teams;
    }

    private void linkHeroEquipment(List<Hero> heroes, List<Equipment> equipment) {
        for (int i = 0; i < heroes.size(); i++) {
            Hero hero = heroes.get(i);
            Equipment first = equipment.get(i % equipment.size());
            Equipment second = equipment.get((i + 5) % equipment.size());
            Equipment third = equipment.get((i + 10) % equipment.size());
            Equipment fourth = equipment.get((i + 15) % equipment.size());

            hero.addCompatibleEquipment(first);
            hero.addCompatibleEquipment(second);
            hero.addCompatibleEquipment(third);
            hero.addCompatibleEquipment(fourth);
            hero.equipItem(first);
            hero.equipItem(second);
        }
    }

    private void assignHeroesToPlayers(List<Player> players, List<Hero> heroes) {
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            player.addHero(heroes.get(i % heroes.size()));
            player.addHero(heroes.get((i + 3) % heroes.size()));
            player.addHero(heroes.get((i + 6) % heroes.size()));
        }
    }

    private void assignPlayersToTeams(List<Player> players, List<Team> teams) {
        for (int teamIndex = 0; teamIndex < teams.size(); teamIndex++) {
            Team team = teams.get(teamIndex);
            int start = teamIndex * 5;
            int end = start + 5;
            for (int playerIndex = start; playerIndex < end; playerIndex++) {
                team.addMember(players.get(playerIndex));
            }
        }
    }

    private List<MatchRecord> createMatches(List<Team> teams) {
        List<MatchRecord> matches = new ArrayList<>();
        Team dragon = teams.get(0);
        Team phoenix = teams.get(1);
        Team tiger = teams.get(2);

        matches.add(createMatch("M001", LocalDate.of(2026, 5, 1), dragon, phoenix, MatchRecord.MatchResult.TEAM_A_WIN));
        matches.add(createMatch("M002", LocalDate.of(2026, 5, 3), phoenix, tiger, MatchRecord.MatchResult.TEAM_B_WIN));
        matches.add(createMatch("M003", LocalDate.of(2026, 5, 5), tiger, dragon, MatchRecord.MatchResult.TEAM_A_WIN));
        matches.add(createMatch("M004", LocalDate.of(2026, 5, 8), dragon, tiger, MatchRecord.MatchResult.TEAM_B_WIN));
        matches.add(createMatch("M005", LocalDate.of(2026, 5, 10), phoenix, dragon, MatchRecord.MatchResult.TEAM_A_WIN));
        matches.add(createMatch("M006", LocalDate.of(2026, 5, 12), tiger, phoenix, MatchRecord.MatchResult.TEAM_B_WIN));
        matches.add(createMatch("M007", LocalDate.of(2026, 5, 15), dragon, phoenix, MatchRecord.MatchResult.DRAW));
        matches.add(createMatch("M008", LocalDate.of(2026, 5, 18), phoenix, tiger, MatchRecord.MatchResult.TEAM_A_WIN));
        matches.add(createMatch("M009", LocalDate.of(2026, 5, 21), tiger, dragon, MatchRecord.MatchResult.TEAM_B_WIN));
        matches.add(createMatch("M010", LocalDate.of(2026, 5, 25), dragon, tiger, MatchRecord.MatchResult.TEAM_A_WIN));
        return matches;
    }

    private MatchRecord createMatch(String id, LocalDate date, Team teamA, Team teamB, MatchRecord.MatchResult result) {
        MatchRecord match = new MatchRecord(id, date, teamA, teamB, result);
        addTeamHeroPicks(match, teamA);
        addTeamHeroPicks(match, teamB);
        return match;
    }

    private void addTeamHeroPicks(MatchRecord match, Team team) {
        for (Player player : team.getMembers()) {
            List<Hero> ownedHeroes = player.getOwnedHeroes();
            if (!ownedHeroes.isEmpty()) {
                int pickIndex = Math.abs(match.getId().hashCode() + player.getId().hashCode()) % ownedHeroes.size();
                match.addHeroPick(player, ownedHeroes.get(pickIndex));
            }
        }
    }

    public static class InitialData {
        private final List<Admin> admins;
        private final List<Player> players;
        private final List<Team> teams;
        private final List<Hero> heroes;
        private final List<Equipment> equipment;
        private final List<MatchRecord> matches;

        private InitialData(List<Admin> admins, List<Player> players, List<Team> teams,
                            List<Hero> heroes, List<Equipment> equipment, List<MatchRecord> matches) {
            this.admins = admins;
            this.players = players;
            this.teams = teams;
            this.heroes = heroes;
            this.equipment = equipment;
            this.matches = matches;
        }

        public List<Admin> getAdmins() {
            return Collections.unmodifiableList(admins);
        }

        public List<Player> getPlayers() {
            return Collections.unmodifiableList(players);
        }

        public List<Team> getTeams() {
            return Collections.unmodifiableList(teams);
        }

        public List<Hero> getHeroes() {
            return Collections.unmodifiableList(heroes);
        }

        public List<Equipment> getEquipment() {
            return Collections.unmodifiableList(equipment);
        }

        public List<MatchRecord> getMatches() {
            return Collections.unmodifiableList(matches);
        }
    }
}
