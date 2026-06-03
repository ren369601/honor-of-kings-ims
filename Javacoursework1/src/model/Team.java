package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Team implements Searchable, Reportable {
    private String id;
    private String name;
    private final List<Player> members;
    private int wins;
    private int losses;

    public Team(String id, String name) {
        setId(id);
        setName(name);
        this.members = new ArrayList<>();
    }

    public Team(String id, String name, int wins, int losses) {
        this(id, name);
        setMatchRecord(wins, losses);
    }

    public void addMember(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("player cannot be null");
        }
        if (!members.contains(player)) {
            if (player.getTeam() != null && player.getTeam() != this) {
                player.getTeam().removeMemberById(player.getId());
            }
            members.add(player);
            player.setTeam(this);
        }
    }

    public boolean removeMemberById(String playerId) {
        if (playerId == null) {
            return false;
        }
        for (int i = 0; i < members.size(); i++) {
            Player player = members.get(i);
            if (player.getId().equalsIgnoreCase(playerId.trim())) {
                members.remove(i);
                player.setTeam(null);
                return true;
            }
        }
        return false;
    }

    public Player findMemberByName(String playerName) {
        if (playerName == null) {
            return null;
        }
        for (Player player : members) {
            if (player.getName().equalsIgnoreCase(playerName.trim())) {
                return player;
            }
        }
        return null;
    }

    public double getAverageLevel() {
        if (members.isEmpty()) {
            return 0.0;
        }
        int totalLevel = 0;
        for (Player player : members) {
            totalLevel += player.getLevel();
        }
        return totalLevel * 1.0 / members.size();
    }

    public double getWinRate() {
        int totalMatches = getTotalMatches();
        if (totalMatches == 0) {
            return 0.0;
        }
        return wins * 100.0 / totalMatches;
    }

    public int getTotalMatches() {
        return wins + losses;
    }

    public Player getTopPlayer() {
        return members.stream()
                .max(Comparator.comparingDouble(Player::getWinRate)
                        .thenComparingInt(Player::getLevel)
                        .thenComparing(Player::getName))
                .orElse(null);
    }

    public String getOverview() {
        Player topPlayer = getTopPlayer();
        String topPlayerName = topPlayer == null ? "None" : topPlayer.getName();
        return String.format(
                "%s | Members: %d | Average Level: %.2f | Matches: %d | Win Rate: %.2f%% | Top Player: %s",
                name,
                members.size(),
                getAverageLevel(),
                getTotalMatches(),
                getWinRate(),
                topPlayerName
        );
    }

    @Override
    public boolean matches(String keyword) {
        if (keyword == null) {
            return false;
        }
        String normalizedKeyword = keyword.trim().toLowerCase();
        return id.toLowerCase().contains(normalizedKeyword)
                || name.toLowerCase().contains(normalizedKeyword);
    }

    @Override
    public String generateReport() {
        return getOverview();
    }

    public void recordWin() {
        wins++;
    }

    public void recordLoss() {
        losses++;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = Person.requireText(id, "id");
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Person.requireText(name, "name");
    }

    public List<Player> getMembers() {
        return Collections.unmodifiableList(members);
    }

    public int getWins() {
        return wins;
    }

    public int getLosses() {
        return losses;
    }

    public void setMatchRecord(int wins, int losses) {
        if (wins < 0 || losses < 0) {
            throw new IllegalArgumentException("wins and losses cannot be negative");
        }
        this.wins = wins;
        this.losses = losses;
    }

    @Override
    public String toString() {
        return "Team{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", members=" + members.size() +
                ", wins=" + wins +
                ", losses=" + losses +
                '}';
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Team)) {
            return false;
        }
        Team team = (Team) other;
        return id.equalsIgnoreCase(team.id);
    }

    @Override
    public int hashCode() {
        return id.toLowerCase().hashCode();
    }
}
