package ui;

import model.Equipment;
import model.Hero;
import model.MatchRecord;
import model.Player;
import model.Team;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ConsolePrinter {
    public void printPlayerDetails(Player player) {
        System.out.println(player.getProfileSummary());
        System.out.println("Owned heroes:");
        for (Hero hero : player.getOwnedHeroes()) {
            System.out.println("- " + hero.getDetailSummary());
            System.out.println("  Equipped items:");
            for (Equipment item : hero.getEquippedItems()) {
                System.out.println("  * " + item.getStatisticsSummary());
            }
        }
    }

    public void printTeamOverview(Team team) {
        System.out.println(team.getOverview());
        System.out.println("Members:");
        for (Player member : team.getMembers()) {
            System.out.printf("- %s | Level: %d | Win Rate: %.2f%%%n",
                    member.getName(), member.getLevel(), member.getWinRate());
        }
    }

    public void printRecommendedEquipment(List<Equipment> recommendations) {
        System.out.println("Recommended equipment:");
        System.out.println("Formula: type-based attribute match score + rating * 5 + usage count * 0.5");
        if (recommendations.isEmpty()) {
            System.out.println("- No compatible equipment is available for this hero.");
            return;
        }
        int rank = 1;
        for (Equipment item : recommendations) {
            System.out.println(rank + ". " + item.getStatisticsSummary());
            rank++;
        }
    }

    public void printMatches(List<MatchRecord> matches, Player player) {
        if (matches.isEmpty()) {
            System.out.println("No match records.");
            return;
        }
        int wins = 0;
        int losses = 0;
        for (MatchRecord match : matches) {
            String result = match.getResultForPlayer(player);
            if ("Win".equals(result)) {
                wins++;
            } else if ("Loss".equals(result)) {
                losses++;
            }
            Hero picked = match.getHeroPickedBy(player);
            String heroName = picked == null ? "No pick" : picked.getName();
            System.out.printf("%s | Opponent: %s | Result: %s | Hero: %s%n",
                    match.getDate(), match.getOpponentNameForPlayer(player), result, heroName);
        }
        System.out.println("Win/Loss in listed matches: " + wins + "/" + losses);
        printHeroPickRateForPlayer(matches, player);
    }

    public void printMatches(List<MatchRecord> matches, Team team) {
        if (matches.isEmpty()) {
            System.out.println("No match records.");
            return;
        }
        int wins = 0;
        int losses = 0;
        for (MatchRecord match : matches) {
            String result = match.getResultForTeam(team);
            if ("Win".equals(result)) {
                wins++;
            } else if ("Loss".equals(result)) {
                losses++;
            }
            System.out.printf("%s | Opponent: %s | Result: %s | Heroes picked: %s%n",
                    match.getDate(), match.getOpponentNameForTeam(team), result, formatHeroPicksForTeam(match, team));
        }
        System.out.println("Win/Loss in listed matches: " + wins + "/" + losses);
        printHeroPickRateForTeam(matches, team);
    }

    public void printHeroSelectionList(List<Hero> heroes) {
        for (Hero hero : heroes) {
            System.out.println("- " + hero.getId() + " | " + hero.getName() + " | " + hero.getType()
                    + " | ATK " + hero.getAttack() + " | DEF " + hero.getDefense() + " | HP " + hero.getHealth());
        }
    }

    public void printEquipmentSelectionList(List<Equipment> equipment) {
        for (Equipment item : equipment) {
            System.out.println("- " + item.getId() + " | " + item.getName() + " | " + item.getType()
                    + " | ATK +" + item.getAttackBonus()
                    + " | MAG +" + item.getMagicBonus()
                    + " | DEF +" + item.getDefenseBonus()
                    + " | HP +" + item.getHpBonus()
                    + " | SPD +" + item.getSpeedBonus()
                    + " | CRIT +" + String.format("%.1f%%", item.getCritRate() * 100)
                    + " | DODGE +" + String.format("%.1f%%", item.getDodgeRate() * 100));
        }
    }

    private void printHeroPickRateForPlayer(List<MatchRecord> matches, Player player) {
        Map<String, Integer> heroPickCounts = new LinkedHashMap<>();
        int totalPicks = 0;
        for (MatchRecord match : matches) {
            Hero picked = match.getHeroPickedBy(player);
            if (picked != null) {
                heroPickCounts.put(picked.getName(), heroPickCounts.getOrDefault(picked.getName(), 0) + 1);
                totalPicks++;
            }
        }
        printHeroPickRate(heroPickCounts, totalPicks);
    }

    private void printHeroPickRateForTeam(List<MatchRecord> matches, Team team) {
        Map<String, Integer> heroPickCounts = new LinkedHashMap<>();
        int totalPicks = 0;
        for (MatchRecord match : matches) {
            for (Map.Entry<Player, Hero> entry : match.getHeroPicks().entrySet()) {
                Player player = entry.getKey();
                Hero hero = entry.getValue();
                if (hero != null && player.getTeam() != null && player.getTeam().equals(team)) {
                    heroPickCounts.put(hero.getName(), heroPickCounts.getOrDefault(hero.getName(), 0) + 1);
                    totalPicks++;
                }
            }
        }
        printHeroPickRate(heroPickCounts, totalPicks);
    }

    private void printHeroPickRate(Map<String, Integer> heroPickCounts, int totalPicks) {
        System.out.println("Hero pick rate in listed matches:");
        if (totalPicks == 0) {
            System.out.println("- No hero picks available.");
            return;
        }
        for (Map.Entry<String, Integer> entry : heroPickCounts.entrySet()) {
            double rate = entry.getValue() * 100.0 / totalPicks;
            System.out.printf("- %s: %d/%d (%.2f%%)%n",
                    entry.getKey(), entry.getValue(), totalPicks, rate);
        }
    }

    private String formatHeroPicksForTeam(MatchRecord match, Team team) {
        List<String> heroNames = new ArrayList<>();
        for (Map.Entry<Player, Hero> entry : match.getHeroPicks().entrySet()) {
            Player player = entry.getKey();
            Hero hero = entry.getValue();
            if (hero != null && player.getTeam() != null && player.getTeam().equals(team)) {
                heroNames.add(player.getName() + " -> " + hero.getName());
            }
        }
        if (heroNames.isEmpty()) {
            return "No picks";
        }
        return String.join(", ", heroNames);
    }
}
