package service;

import model.Admin;
import model.Equipment;
import model.EquipmentType;
import model.Hero;
import model.HeroType;
import model.MatchRecord;
import model.MatchResult;
import model.Player;
import model.Team;
import util.DataInitializer;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

public class FileStorageService {
    private static final String DELIMITER = "\\|";
    private static final String OUTPUT_DELIMITER = "|";
    private static final String LIST_DELIMITER = ",";
    private static final String PAIR_DELIMITER = ":";

    private final Path dataDirectory;
    private final Path adminsFile;
    private final Path playersFile;
    private final Path heroesFile;
    private final Path equipmentFile;
    private final Path teamsFile;
    private final Path matchesFile;

    public FileStorageService() {
        this.dataDirectory = Paths.get("data");
        this.adminsFile = dataDirectory.resolve("admins.txt");
        this.playersFile = dataDirectory.resolve("players.txt");
        this.heroesFile = dataDirectory.resolve("heroes.txt");
        this.equipmentFile = dataDirectory.resolve("equipment.txt");
        this.teamsFile = dataDirectory.resolve("teams.txt");
        this.matchesFile = dataDirectory.resolve("matches.txt");
    }

    public DataInitializer.InitialData loadAllData() {
        try {
            ensureDataDirectory();
            if (hasMissingDataFile()) {
                DataInitializer.InitialData defaultData = new DataInitializer().createInitialData();
                saveAllData(defaultData.getAdmins(), defaultData.getPlayers(), defaultData.getTeams(),
                        defaultData.getHeroes(), defaultData.getEquipment(), defaultData.getMatches());
                return defaultData;
            }

            List<Admin> admins = loadAdmins();
            List<Equipment> equipment = loadEquipment();
            Map<String, Equipment> equipmentById = mapEquipmentById(equipment);
            List<Hero> heroes = loadHeroes(equipmentById);
            Map<String, Hero> heroById = mapHeroesById(heroes);
            List<Player> players = loadPlayers(heroById);
            Map<String, Player> playerById = mapPlayersById(players);
            List<Team> teams = loadTeams(playerById);
            Map<String, Team> teamById = mapTeamsById(teams);
            List<MatchRecord> matches = loadMatches(teamById, playerById, heroById);
            DataInitializer.InitialData loadedData = new DataInitializer.InitialData(
                    admins, players, teams, heroes, equipment, matches
            );
            if (!hasRequiredMinimumData(loadedData)) {
                System.out.println("Persistent data is incomplete. Default data will be restored.");
                DataInitializer.InitialData defaultData = new DataInitializer().createInitialData();
                saveAllData(defaultData.getAdmins(), defaultData.getPlayers(), defaultData.getTeams(),
                        defaultData.getHeroes(), defaultData.getEquipment(), defaultData.getMatches());
                return defaultData;
            }

            return loadedData;
        } catch (IOException e) {
            System.out.println("File loading failed: " + e.getMessage());
            DataInitializer.InitialData defaultData = new DataInitializer().createInitialData();
            saveAllData(defaultData.getAdmins(), defaultData.getPlayers(), defaultData.getTeams(),
                    defaultData.getHeroes(), defaultData.getEquipment(), defaultData.getMatches());
            return defaultData;
        }
    }

    public void saveAllData(List<Admin> admins, List<Player> players, List<Team> teams,
                            List<Hero> heroes, List<Equipment> equipment, List<MatchRecord> matches) {
        try {
            ensureDataDirectory();
            saveAdmins(admins);
            saveEquipment(equipment);
            saveHeroes(heroes);
            savePlayers(players);
            saveTeams(teams);
            saveMatches(matches);
        } catch (IOException e) {
            System.out.println("File saving failed: " + e.getMessage());
        }
    }

    private void ensureDataDirectory() throws IOException {
        if (!Files.exists(dataDirectory)) {
            Files.createDirectories(dataDirectory);
        }
    }

    private boolean hasMissingDataFile() {
        return !Files.exists(adminsFile)
                || !Files.exists(playersFile)
                || !Files.exists(heroesFile)
                || !Files.exists(equipmentFile)
                || !Files.exists(teamsFile)
                || !Files.exists(matchesFile);
    }

    private boolean hasRequiredMinimumData(DataInitializer.InitialData data) {
        return !data.getAdmins().isEmpty()
                && data.getPlayers().size() >= 10
                && data.getHeroes().size() >= 15
                && data.getEquipment().size() >= 20
                && data.getTeams().size() >= 3
                && data.getMatches().size() >= 10;
    }

    private List<Admin> loadAdmins() throws IOException {
        List<Admin> admins = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(adminsFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (isSkippable(line)) {
                    continue;
                }
                try {
                    String[] parts = line.split(DELIMITER, -1);
                    admins.add(new Admin(decode(parts[0]), decode(parts[1]), decode(parts[2])));
                } catch (RuntimeException e) {
                    reportBadLine(adminsFile, line, e);
                }
            }
        }
        return admins;
    }

    private List<Equipment> loadEquipment() throws IOException {
        List<Equipment> equipment = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(equipmentFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (isSkippable(line)) {
                    continue;
                }
                try {
                    String[] parts = line.split(DELIMITER, -1);
                    Equipment item;
                    if (parts.length >= 13) {
                        item = new Equipment(
                                decode(parts[0]),
                                decode(parts[1]),
                                parseEquipmentType(parts[2]),
                                parseInt(parts[3]),
                                parseInt(parts[4]),
                                parseInt(parts[5]),
                                parseInt(parts[6]),
                                parseInt(parts[7]),
                                parseDouble(parts[8]),
                                parseDouble(parts[9]),
                                parseInt(parts[10]),
                                parseDouble(parts[11])
                        );
                        item.setUsageCount(parseInt(parts[12]));
                    } else {
                        item = new Equipment(
                                decode(parts[0]),
                                decode(parts[1]),
                                parseEquipmentType(parts[2]),
                                parseInt(parts[3]),
                                parseInt(parts[4]),
                                parseInt(parts[5]),
                                parseInt(parts[6]),
                                parseInt(parts[7]),
                                parseDouble(parts[8])
                        );
                        item.setUsageCount(parseInt(parts[9]));
                    }
                    equipment.add(item);
                } catch (RuntimeException e) {
                    reportBadLine(equipmentFile, line, e);
                }
            }
        }
        return equipment;
    }

    private List<Hero> loadHeroes(Map<String, Equipment> equipmentById) throws IOException {
        List<Hero> heroes = new ArrayList<>();
        Map<String, Integer> usageCountByEquipmentId = snapshotUsageCounts(equipmentById);
        try (BufferedReader reader = Files.newBufferedReader(heroesFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (isSkippable(line)) {
                    continue;
                }
                try {
                    String[] parts = line.split(DELIMITER, -1);
                    Hero hero;
                    if (parts.length >= 11) {
                        hero = new Hero(
                                decode(parts[0]),
                                decode(parts[1]),
                                parseHeroType(parts[2]),
                                parseInt(parts[3]),
                                parseInt(parts[4]),
                                parseInt(parts[5]),
                                parseInt(parts[6]),
                                parseInt(parts[7]),
                                parseInt(parts[8])
                        );
                        addCompatibleEquipment(hero, parts[9], equipmentById);
                        equipHeroItems(hero, parts[10], equipmentById);
                    } else {
                        hero = new Hero(
                                decode(parts[0]),
                                decode(parts[1]),
                                parseHeroType(parts[2]),
                                parseInt(parts[3]),
                                parseInt(parts[4]),
                                parseInt(parts[5]),
                                parseInt(parts[6])
                        );
                        addCompatibleEquipment(hero, parts[7], equipmentById);
                        equipHeroItems(hero, parts[8], equipmentById);
                    }
                    heroes.add(hero);
                } catch (RuntimeException e) {
                    reportBadLine(heroesFile, line, e);
                }
            }
        }
        restoreUsageCounts(equipmentById, usageCountByEquipmentId);
        return heroes;
    }

    private List<Player> loadPlayers(Map<String, Hero> heroById) throws IOException {
        List<Player> players = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(playersFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (isSkippable(line)) {
                    continue;
                }
                try {
                    String[] parts = line.split(DELIMITER, -1);
                    Player player = new Player(
                            decode(parts[0]),
                            decode(parts[1]),
                            decode(parts[2]),
                            parseInt(parts[3]),
                            parseInt(parts[4]),
                            parseInt(parts[5])
                    );
                    addOwnedHeroes(player, parts[7], heroById);
                    players.add(player);
                } catch (RuntimeException e) {
                    reportBadLine(playersFile, line, e);
                }
            }
        }
        return players;
    }

    private List<Team> loadTeams(Map<String, Player> playerById) throws IOException {
        List<Team> teams = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(teamsFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (isSkippable(line)) {
                    continue;
                }
                try {
                    String[] parts = line.split(DELIMITER, -1);
                    Team team = new Team(decode(parts[0]), decode(parts[1]), parseInt(parts[2]), parseInt(parts[3]));
                    addTeamMembers(team, parts[4], playerById);
                    teams.add(team);
                } catch (RuntimeException e) {
                    reportBadLine(teamsFile, line, e);
                }
            }
        }
        return teams;
    }

    private List<MatchRecord> loadMatches(Map<String, Team> teamById, Map<String, Player> playerById,
                                          Map<String, Hero> heroById) throws IOException {
        List<MatchRecord> matches = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(matchesFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (isSkippable(line)) {
                    continue;
                }
                try {
                    String[] parts = line.split(DELIMITER, -1);
                    Team teamA = requireMapValue(teamById, parts[2], "team A");
                    Team teamB = requireMapValue(teamById, parts[3], "team B");
                    MatchRecord match = new MatchRecord(
                            decode(parts[0]),
                            LocalDate.parse(parts[1]),
                            teamA,
                            teamB,
                            parseMatchResult(parts[4])
                    );
                    addHeroPicks(match, parts[5], playerById, heroById);
                    matches.add(match);
                } catch (RuntimeException e) {
                    reportBadLine(matchesFile, line, e);
                }
            }
        }
        return matches;
    }

    private void saveAdmins(List<Admin> admins) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(adminsFile, StandardCharsets.UTF_8)) {
            for (Admin admin : admins) {
                writer.write(join(admin.getId(), admin.getName(), admin.getPassword()));
                writer.newLine();
            }
        }
    }

    private void saveEquipment(List<Equipment> equipment) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(equipmentFile, StandardCharsets.UTF_8)) {
            for (Equipment item : equipment) {
                writer.write(join(
                        item.getId(),
                        item.getName(),
                        item.getType().name(),
                        String.valueOf(item.getAttackBonus()),
                        String.valueOf(item.getMagicBonus()),
                        String.valueOf(item.getDefenseBonus()),
                        String.valueOf(item.getHealthBonus()),
                        String.valueOf(item.getSpeedBonus()),
                        String.valueOf(item.getCritRate()),
                        String.valueOf(item.getDodgeRate()),
                        String.valueOf(item.getPrice()),
                        String.valueOf(item.getRating()),
                        String.valueOf(item.getUsageCount())
                ));
                writer.newLine();
            }
        }
    }

    private void saveHeroes(List<Hero> heroes) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(heroesFile, StandardCharsets.UTF_8)) {
            for (Hero hero : heroes) {
                writer.write(join(
                        hero.getId(),
                        hero.getName(),
                        hero.getType().name(),
                        String.valueOf(hero.getAttack()),
                        String.valueOf(hero.getDefense()),
                        String.valueOf(hero.getHealth()),
                        String.valueOf(hero.getDifficulty()),
                        String.valueOf(hero.getMagicPower()),
                        String.valueOf(hero.getSpeed()),
                        equipmentIds(hero.getCompatibleEquipment()),
                        equipmentIds(hero.getEquippedItems())
                ));
                writer.newLine();
            }
        }
    }

    private void savePlayers(List<Player> players) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(playersFile, StandardCharsets.UTF_8)) {
            for (Player player : players) {
                String teamId = player.getTeam() == null ? "" : player.getTeam().getId();
                writer.write(join(
                        player.getId(),
                        player.getName(),
                        player.getPassword(),
                        String.valueOf(player.getLevel()),
                        String.valueOf(player.getWins()),
                        String.valueOf(player.getLosses()),
                        teamId,
                        heroIds(player.getOwnedHeroes())
                ));
                writer.newLine();
            }
        }
    }

    private void saveTeams(List<Team> teams) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(teamsFile, StandardCharsets.UTF_8)) {
            for (Team team : teams) {
                writer.write(join(
                        team.getId(),
                        team.getName(),
                        String.valueOf(team.getWins()),
                        String.valueOf(team.getLosses()),
                        playerIds(team.getMembers())
                ));
                writer.newLine();
            }
        }
    }

    private void saveMatches(List<MatchRecord> matches) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(matchesFile, StandardCharsets.UTF_8)) {
            for (MatchRecord match : matches) {
                writer.write(join(
                        match.getId(),
                        match.getDate().toString(),
                        match.getTeamA().getId(),
                        match.getTeamB().getId(),
                        match.getResult().name(),
                        heroPickPairs(match)
                ));
                writer.newLine();
            }
        }
    }

    private void addCompatibleEquipment(Hero hero, String ids, Map<String, Equipment> equipmentById) {
        for (String id : splitList(ids)) {
            Equipment item = equipmentById.get(id);
            if (item != null) {
                hero.addCompatibleEquipment(item);
            }
        }
    }

    private void equipHeroItems(Hero hero, String ids, Map<String, Equipment> equipmentById) {
        for (String id : splitList(ids)) {
            Equipment item = equipmentById.get(id);
            if (item != null && hero.canEquip(item)) {
                hero.equipItem(item);
            }
        }
    }

    private void addOwnedHeroes(Player player, String ids, Map<String, Hero> heroById) {
        for (String id : splitList(ids)) {
            Hero hero = heroById.get(id);
            if (hero != null) {
                player.addHero(hero);
            }
        }
    }

    private void addTeamMembers(Team team, String ids, Map<String, Player> playerById) {
        for (String id : splitList(ids)) {
            Player player = playerById.get(id);
            if (player != null) {
                team.addMember(player);
            }
        }
    }

    private void addHeroPicks(MatchRecord match, String pairs, Map<String, Player> playerById,
                              Map<String, Hero> heroById) {
        for (String pair : splitList(pairs)) {
            String[] parts = pair.split(PAIR_DELIMITER, -1);
            if (parts.length != 2) {
                continue;
            }
            Player player = playerById.get(parts[0]);
            Hero hero = heroById.get(parts[1]);
            if (player != null && hero != null && match.involvesPlayer(player)) {
                match.addHeroPick(player, hero);
            }
        }
    }

    private List<String> splitList(String value) {
        List<String> result = new ArrayList<>();
        if (value == null || value.trim().isEmpty()) {
            return result;
        }
        String[] parts = decode(value).split(LIST_DELIMITER);
        for (String part : parts) {
            if (!part.trim().isEmpty()) {
                result.add(part.trim());
            }
        }
        return result;
    }

    private Map<String, Integer> snapshotUsageCounts(Map<String, Equipment> equipmentById) {
        Map<String, Integer> snapshot = new HashMap<>();
        for (Map.Entry<String, Equipment> entry : equipmentById.entrySet()) {
            snapshot.put(entry.getKey(), entry.getValue().getUsageCount());
        }
        return snapshot;
    }

    private void restoreUsageCounts(Map<String, Equipment> equipmentById, Map<String, Integer> usageCountByEquipmentId) {
        for (Map.Entry<String, Integer> entry : usageCountByEquipmentId.entrySet()) {
            Equipment item = equipmentById.get(entry.getKey());
            if (item != null) {
                item.setUsageCount(entry.getValue());
            }
        }
    }

    private Map<String, Equipment> mapEquipmentById(List<Equipment> equipment) {
        Map<String, Equipment> result = new HashMap<>();
        for (Equipment item : equipment) {
            result.put(item.getId(), item);
        }
        return result;
    }

    private Map<String, Hero> mapHeroesById(List<Hero> heroes) {
        Map<String, Hero> result = new HashMap<>();
        for (Hero hero : heroes) {
            result.put(hero.getId(), hero);
        }
        return result;
    }

    private Map<String, Player> mapPlayersById(List<Player> players) {
        Map<String, Player> result = new HashMap<>();
        for (Player player : players) {
            result.put(player.getId(), player);
        }
        return result;
    }

    private Map<String, Team> mapTeamsById(List<Team> teams) {
        Map<String, Team> result = new HashMap<>();
        for (Team team : teams) {
            result.put(team.getId(), team);
        }
        return result;
    }

    private <T> T requireMapValue(Map<String, T> map, String id, String label) {
        T value = map.get(id);
        if (value == null) {
            throw new IllegalArgumentException("Missing " + label + " id: " + id);
        }
        return value;
    }

    private String heroIds(List<Hero> heroes) {
        StringJoiner joiner = new StringJoiner(LIST_DELIMITER);
        for (Hero hero : heroes) {
            joiner.add(encode(hero.getId()));
        }
        return joiner.toString();
    }

    private String equipmentIds(List<Equipment> equipment) {
        StringJoiner joiner = new StringJoiner(LIST_DELIMITER);
        for (Equipment item : equipment) {
            joiner.add(encode(item.getId()));
        }
        return joiner.toString();
    }

    private String playerIds(List<Player> players) {
        StringJoiner joiner = new StringJoiner(LIST_DELIMITER);
        for (Player player : players) {
            joiner.add(encode(player.getId()));
        }
        return joiner.toString();
    }

    private String heroPickPairs(MatchRecord match) {
        StringJoiner joiner = new StringJoiner(LIST_DELIMITER);
        for (Map.Entry<Player, Hero> entry : match.getHeroPicks().entrySet()) {
            joiner.add(encode(entry.getKey().getId()) + PAIR_DELIMITER + encode(entry.getValue().getId()));
        }
        return joiner.toString();
    }

    private String join(String... values) {
        StringJoiner joiner = new StringJoiner(OUTPUT_DELIMITER);
        for (String value : values) {
            joiner.add(encode(value));
        }
        return joiner.toString();
    }

    private boolean isSkippable(String line) {
        return line == null || line.trim().isEmpty() || line.trim().startsWith("#");
    }

    private int parseInt(String value) {
        return Integer.parseInt(value.trim());
    }

    private double parseDouble(String value) {
        return Double.parseDouble(value.trim());
    }

    private HeroType parseHeroType(String value) {
        String normalized = value.trim().toUpperCase();
        if ("FIGHTER".equals(normalized)) {
            return HeroType.WARRIOR;
        }
        if ("MARKSMAN".equals(normalized)) {
            return HeroType.ARCHER;
        }
        return HeroType.valueOf(normalized);
    }

    private EquipmentType parseEquipmentType(String value) {
        String normalized = value.trim().toUpperCase();
        if ("SUPPORT".equals(normalized)) {
            return EquipmentType.DEFENSE;
        }
        return EquipmentType.valueOf(normalized);
    }

    private MatchResult parseMatchResult(String value) {
        String normalized = value.trim().toUpperCase();
        if ("TEAM_A_WIN".equals(normalized) || "WIN".equals(normalized) || "DRAW".equals(normalized)) {
            return MatchResult.WIN;
        }
        if ("TEAM_B_WIN".equals(normalized) || "LOSS".equals(normalized)) {
            return MatchResult.LOSS;
        }
        return MatchResult.valueOf(normalized);
    }

    private String encode(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("%", "%25")
                .replace("|", "%7C");
    }

    private String decode(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("%3A", ":")
                .replace("%2C", ",")
                .replace("%7C", "|")
                .replace("%25", "%");
    }

    private void reportBadLine(Path file, String line, Exception e) {
        System.out.println("Skipping invalid line in " + file + ": " + line + " (" + e.getMessage() + ")");
    }
}
