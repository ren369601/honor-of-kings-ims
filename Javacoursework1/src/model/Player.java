package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Player extends Person implements Comparable<Player> {
    private int level;
    private int wins;
    private int losses;
    private Team team;
    private final List<Hero> ownedHeroes;

    public Player(String id, String name, String password, int level) {
        super(id, name, password, Role.PLAYER);
        setLevel(level);
        this.ownedHeroes = new ArrayList<>();
    }

    public Player(String id, String name, String password, int level, int wins, int losses) {
        this(id, name, password, level);
        setMatchRecord(wins, losses);
    }

    public void addHero(Hero hero) {
        if (hero == null) {
            throw new IllegalArgumentException("hero cannot be null");
        }
        if (!ownsHero(hero.getName())) {
            ownedHeroes.add(hero);
        }
    }

    public boolean removeHeroByName(String heroName) {
        if (heroName == null) {
            return false;
        }
        return ownedHeroes.removeIf(hero -> hero.getName().equalsIgnoreCase(heroName.trim()));
    }

    public boolean ownsHero(String heroName) {
        if (heroName == null) {
            return false;
        }
        for (Hero hero : ownedHeroes) {
            if (hero.getName().equalsIgnoreCase(heroName.trim())) {
                return true;
            }
        }
        return false;
    }

    public Hero findHero(String heroName) {
        if (heroName == null) {
            return null;
        }
        for (Hero hero : ownedHeroes) {
            if (hero.getName().equalsIgnoreCase(heroName.trim())) {
                return hero;
            }
        }
        return null;
    }

    public void recordWin() {
        wins++;
    }

    public void recordLoss() {
        losses++;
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

    public String getTeamName() {
        return team == null ? "No Team" : team.getName();
    }

    public String getProfileSummary() {
        return String.format(
                "%s | Team: %s | Level: %d | Win Rate: %.2f%% | Heroes: %d",
                getBasicInfo(),
                getTeamName(),
                level,
                getWinRate(),
                ownedHeroes.size()
        );
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        if (level < 1) {
            throw new IllegalArgumentException("level must be at least 1");
        }
        this.level = level;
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

    public Team getTeam() {
        return team;
    }

    void setTeam(Team team) {
        this.team = team;
    }

    public List<Hero> getOwnedHeroes() {
        return Collections.unmodifiableList(ownedHeroes);
    }

    @Override
    public int compareTo(Player other) {
        return Comparator
                .comparingDouble(Player::getWinRate)
                .thenComparingInt(Player::getLevel)
                .thenComparing(Player::getName)
                .compare(this, other);
    }

    @Override
    public String toString() {
        return "Player{" +
                "id='" + getId() + '\'' +
                ", name='" + getName() + '\'' +
                ", level=" + level +
                ", wins=" + wins +
                ", losses=" + losses +
                ", team='" + getTeamName() + '\'' +
                '}';
    }
}
