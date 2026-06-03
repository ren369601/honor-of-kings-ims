package service;

import model.Admin;
import model.Equipment;
import model.Hero;
import model.MatchRecord;
import model.MatchResult;
import model.Person;
import model.Player;
import model.Team;
import util.DataInitializer;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GameDataManager {
    private final FileStorageService fileStorageService;
    private final List<Admin> admins;
    private final List<Player> players;
    private final List<Team> teams;
    private final List<Hero> heroes;
    private final List<Equipment> equipment;
    private final List<MatchRecord> matches;

    public GameDataManager() {
        this.fileStorageService = new FileStorageService();
        DataInitializer.InitialData data = fileStorageService.loadAllData();
        this.admins = new ArrayList<>(data.getAdmins());
        this.players = new ArrayList<>(data.getPlayers());
        this.teams = new ArrayList<>(data.getTeams());
        this.heroes = new ArrayList<>(data.getHeroes());
        this.equipment = new ArrayList<>(data.getEquipment());
        this.matches = new ArrayList<>(data.getMatches());
    }

    public void saveAllData() {
        fileStorageService.saveAllData(admins, players, teams, heroes, equipment, matches);
    }

    public Person findUserById(String id) {
        Admin admin = findAdminById(id);
        if (admin != null) {
            return admin;
        }
        return findPlayerById(id);
    }

    public Admin findAdminById(String id) {
        if (id == null) {
            return null;
        }
        for (Admin admin : admins) {
            if (admin.getId().equalsIgnoreCase(id.trim())) {
                return admin;
            }
        }
        return null;
    }

    public Player findPlayerById(String id) {
        if (id == null) {
            return null;
        }
        for (Player player : players) {
            if (player.getId().equalsIgnoreCase(id.trim())) {
                return player;
            }
        }
        return null;
    }

    public Player findPlayerByIdOrName(String keyword) {
        if (keyword == null) {
            return null;
        }
        for (Player player : players) {
            if (player.getId().equalsIgnoreCase(keyword.trim())
                    || player.getName().equalsIgnoreCase(keyword.trim())) {
                return player;
            }
        }
        return null;
    }

    public Team findTeamByIdOrName(String keyword) {
        if (keyword == null) {
            return null;
        }
        for (Team team : teams) {
            if (team.getId().equalsIgnoreCase(keyword.trim())
                    || team.getName().equalsIgnoreCase(keyword.trim())) {
                return team;
            }
        }
        return null;
    }

    public Hero findHeroByIdOrName(String keyword) {
        if (keyword == null) {
            return null;
        }
        for (Hero hero : heroes) {
            if (hero.getId().equalsIgnoreCase(keyword.trim())
                    || hero.getName().equalsIgnoreCase(keyword.trim())) {
                return hero;
            }
        }
        return null;
    }

    public Equipment findEquipmentByIdOrName(String keyword) {
        if (keyword == null) {
            return null;
        }
        for (Equipment item : equipment) {
            if (item.getId().equalsIgnoreCase(keyword.trim())
                    || item.getName().equalsIgnoreCase(keyword.trim())) {
                return item;
            }
        }
        return null;
    }

    public MatchRecord findMatchById(String id) {
        if (id == null) {
            return null;
        }
        for (MatchRecord match : matches) {
            if (match.getId().equalsIgnoreCase(id.trim())) {
                return match;
            }
        }
        return null;
    }

    public void addPlayer(Player player, String teamId) {
        requireUniqueUserId(player.getId());
        players.add(player);
        Team team = findTeamByIdOrName(teamId);
        if (team != null) {
            team.addMember(player);
        }
        saveAllData();
    }

    public boolean deletePlayer(String id) {
        Player player = findPlayerById(id);
        if (player == null) {
            return false;
        }
        if (player.getTeam() != null) {
            player.getTeam().removeMemberById(player.getId());
        }
        matches.removeIf(match -> match.involvesPlayer(player));
        boolean removed = players.remove(player);
        if (removed) {
            saveAllData();
        }
        return removed;
    }

    public void addHero(Hero hero) {
        requireUniqueId(hero.getId(), heroes, "hero");
        heroes.add(hero);
        saveAllData();
    }

    public boolean deleteHero(String idOrName) {
        Hero hero = findHeroByIdOrName(idOrName);
        if (hero == null) {
            return false;
        }
        for (Player player : players) {
            player.removeHeroByName(hero.getName());
        }
        boolean removed = heroes.remove(hero);
        if (removed) {
            saveAllData();
        }
        return removed;
    }

    public void addEquipment(Equipment item) {
        requireUniqueId(item.getId(), equipment, "equipment");
        equipment.add(item);
        saveAllData();
    }

    public boolean deleteEquipment(String idOrName) {
        Equipment item = findEquipmentByIdOrName(idOrName);
        if (item == null) {
            return false;
        }
        for (Hero hero : heroes) {
            hero.removeCompatibleEquipment(item.getName());
        }
        boolean removed = equipment.remove(item);
        if (removed) {
            saveAllData();
        }
        return removed;
    }

    public void addTeam(Team team) {
        requireUniqueId(team.getId(), teams, "team");
        teams.add(team);
        saveAllData();
    }

    public boolean deleteTeam(String idOrName) {
        Team team = findTeamByIdOrName(idOrName);
        if (team == null) {
            return false;
        }
        for (Player player : new ArrayList<>(team.getMembers())) {
            team.removeMemberById(player.getId());
        }
        matches.removeIf(match -> match.involvesTeam(team));
        boolean removed = teams.remove(team);
        if (removed) {
            saveAllData();
        }
        return removed;
    }

    public void addMatch(MatchRecord match) {
        requireUniqueId(match.getId(), matches, "match");
        matches.add(match);
        saveAllData();
    }

    public boolean deleteMatch(String id) {
        MatchRecord match = findMatchById(id);
        boolean removed = match != null && matches.remove(match);
        if (removed) {
            saveAllData();
        }
        return removed;
    }

    public List<Player> findPlayersOwningHero(Hero hero) {
        List<Player> owners = new ArrayList<>();
        if (hero == null) {
            return owners;
        }
        for (Player player : players) {
            if (player.ownsHero(hero.getName())) {
                owners.add(player);
            }
        }
        return owners;
    }

    public List<MatchRecord> getLastMatchesForPlayer(Player player, int limit) {
        List<MatchRecord> result = new ArrayList<>();
        for (MatchRecord match : matches) {
            if (match.involvesPlayer(player)) {
                result.add(match);
            }
        }
        return lastMatches(result, limit);
    }

    public List<MatchRecord> getLastMatchesForTeam(Team team, int limit) {
        List<MatchRecord> result = new ArrayList<>();
        for (MatchRecord match : matches) {
            if (match.involvesTeam(team)) {
                result.add(match);
            }
        }
        return lastMatches(result, limit);
    }

    private List<MatchRecord> lastMatches(List<MatchRecord> source, int limit) {
        source.sort(Comparator.comparing(MatchRecord::getDate).reversed());
        if (limit < source.size()) {
            return new ArrayList<>(source.subList(0, Math.max(limit, 0)));
        }
        return source;
    }

    public int countHeroPicks(Hero hero) {
        int count = 0;
        for (MatchRecord match : matches) {
            for (Hero pickedHero : match.getHeroPicks().values()) {
                if (pickedHero.equals(hero)) {
                    count++;
                }
            }
        }
        return count;
    }

    public MatchRecord createSimpleMatch(String id, LocalDate date, Team teamA, Team teamB,
                                         MatchResult result) {
        MatchRecord match = new MatchRecord(id, date, teamA, teamB, result);
        addDefaultPicks(match, teamA);
        addDefaultPicks(match, teamB);
        return match;
    }

    private void addDefaultPicks(MatchRecord match, Team team) {
        for (Player player : team.getMembers()) {
            if (!player.getOwnedHeroes().isEmpty()) {
                match.addHeroPick(player, player.getOwnedHeroes().get(0));
            }
        }
    }

    private void requireUniqueUserId(String id) {
        if (findUserById(id) != null) {
            throw new IllegalArgumentException("duplicate user id: " + id);
        }
    }

    private <T> void requireUniqueId(String id, List<T> list, String type) {
        for (T item : list) {
            String existingId = "";
            if (item instanceof Hero) {
                existingId = ((Hero) item).getId();
            } else if (item instanceof Equipment) {
                existingId = ((Equipment) item).getId();
            } else if (item instanceof Team) {
                existingId = ((Team) item).getId();
            } else if (item instanceof MatchRecord) {
                existingId = ((MatchRecord) item).getId();
            }
            if (existingId.equalsIgnoreCase(id)) {
                throw new IllegalArgumentException("duplicate " + type + " id: " + id);
            }
        }
    }

    public List<Admin> getAdmins() {
        return admins;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public List<Team> getTeams() {
        return teams;
    }

    public List<Hero> getHeroes() {
        return heroes;
    }

    public List<Equipment> getEquipment() {
        return equipment;
    }

    public List<MatchRecord> getMatches() {
        return matches;
    }
}
