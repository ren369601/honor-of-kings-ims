package model;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class MatchRecord implements Searchable, Reportable {
    private String id;
    private LocalDate date;
    private Team teamA;
    private Team teamB;
    private MatchResult result;
    private final Map<Player, Hero> heroPicks;

    public MatchRecord(String id, LocalDate date, Team teamA, Team teamB, MatchResult result) {
        setId(id);
        setDate(date);
        setTeamA(teamA);
        setTeamB(teamB);
        setResult(result);
        this.heroPicks = new LinkedHashMap<>();
    }

    public void addHeroPick(Player player, Hero hero) {
        if (player == null) {
            throw new IllegalArgumentException("player cannot be null");
        }
        if (hero == null) {
            throw new IllegalArgumentException("hero cannot be null");
        }
        if (!involvesPlayer(player)) {
            throw new IllegalArgumentException("player is not in either match team");
        }
        heroPicks.put(player, hero);
    }

    public boolean involvesPlayer(Player player) {
        if (player == null) {
            return false;
        }
        return teamA.getMembers().contains(player) || teamB.getMembers().contains(player);
    }

    public boolean involvesTeam(Team team) {
        if (team == null) {
            return false;
        }
        return teamA.equals(team) || teamB.equals(team);
    }

    public String getOpponentNameForTeam(Team team) {
        if (team == null) {
            return "Unknown";
        }
        if (teamA.equals(team)) {
            return teamB.getName();
        }
        if (teamB.equals(team)) {
            return teamA.getName();
        }
        return "Not in match";
    }

    public String getResultForTeam(Team team) {
        if (!involvesTeam(team)) {
            return "Not in match";
        }
        boolean teamAWon = result == MatchResult.WIN;
        boolean requestedTeamIsA = teamA.equals(team);
        return teamAWon == requestedTeamIsA ? "Win" : "Loss";
    }

    public String getOpponentNameForPlayer(Player player) {
        if (!involvesPlayer(player)) {
            return "Not in match";
        }
        return getOpponentNameForTeam(player.getTeam());
    }

    public String getResultForPlayer(Player player) {
        if (!involvesPlayer(player)) {
            return "Not in match";
        }
        return getResultForTeam(player.getTeam());
    }

    public Hero getHeroPickedBy(Player player) {
        return heroPicks.get(player);
    }

    public String getSummary() {
        return String.format(
                "%s | %s vs %s | %s | %s",
                date,
                teamA.getName(),
                teamB.getName(),
                result,
                id
        );
    }

    @Override
    public boolean matches(String keyword) {
        if (keyword == null) {
            return false;
        }
        String normalizedKeyword = keyword.trim().toLowerCase();
        return id.toLowerCase().contains(normalizedKeyword)
                || date.toString().contains(normalizedKeyword)
                || teamA.getName().toLowerCase().contains(normalizedKeyword)
                || teamB.getName().toLowerCase().contains(normalizedKeyword)
                || result.name().toLowerCase().contains(normalizedKeyword);
    }

    @Override
    public String generateReport() {
        return getSummary();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = Person.requireText(id, "id");
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("date cannot be null");
        }
        this.date = date;
    }

    public Team getTeamA() {
        return teamA;
    }

    public void setTeamA(Team teamA) {
        if (teamA == null) {
            throw new IllegalArgumentException("team A cannot be null");
        }
        this.teamA = teamA;
    }

    public Team getTeamB() {
        return teamB;
    }

    public void setTeamB(Team teamB) {
        if (teamB == null) {
            throw new IllegalArgumentException("team B cannot be null");
        }
        this.teamB = teamB;
    }

    public MatchResult getResult() {
        return result;
    }

    public void setResult(MatchResult result) {
        if (result == null) {
            throw new IllegalArgumentException("result cannot be null");
        }
        this.result = result;
    }

    public Map<Player, Hero> getHeroPicks() {
        return Collections.unmodifiableMap(heroPicks);
    }

    @Override
    public String toString() {
        return "MatchRecord{" +
                "id='" + id + '\'' +
                ", date=" + date +
                ", teamA=" + teamA.getName() +
                ", teamB=" + teamB.getName() +
                ", result=" + result +
                ", heroPicks=" + heroPicks.size() +
                '}';
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof MatchRecord)) {
            return false;
        }
        MatchRecord matchRecord = (MatchRecord) other;
        return id.equalsIgnoreCase(matchRecord.id);
    }

    @Override
    public int hashCode() {
        return id.toLowerCase().hashCode();
    }
}
