package service;

import model.Equipment;
import model.Hero;
import model.HeroType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RecommendationEngine {
    private static final int MAX_RECOMMENDATIONS = 3;
    private static final double MAGE_MAGIC_WEIGHT = 2.5;
    private static final double TANK_DEFENSE_WEIGHT = 2.0;
    private static final double TANK_HEALTH_WEIGHT = 2.0;
    private static final double ATTACKER_ATTACK_WEIGHT = 2.0;
    private static final double ATTACKER_SPEED_WEIGHT = 1.5;
    private static final double ATTACKER_CRIT_WEIGHT = 1.5;
    private static final double RATING_WEIGHT = 5.0;
    private static final double USAGE_WEIGHT = 0.5;
    private static final double HEALTH_SCALE = 0.05;
    private static final double CRIT_SCALE = 100.0;

    public List<Equipment> recommendEquipment(Hero hero, List<Equipment> allAvailableEquipment) {
        if (hero == null) {
            throw new IllegalArgumentException("hero cannot be null");
        }
        if (allAvailableEquipment == null) {
            throw new IllegalArgumentException("allAvailableEquipment cannot be null");
        }

        List<ScoredEquipment> scoredEquipment = new ArrayList<>();
        for (Equipment item : allAvailableEquipment) {
            if (item == null || !hero.canEquip(item)) {
                continue;
            }
            scoredEquipment.add(new ScoredEquipment(item, calculateRecommendationScore(hero, item)));
        }

        scoredEquipment.sort(Comparator
                .comparingDouble(ScoredEquipment::getScore)
                .reversed()
                .thenComparing(scored -> scored.getEquipment().getName()));

        List<Equipment> recommendations = new ArrayList<>();
        int limit = Math.min(MAX_RECOMMENDATIONS, scoredEquipment.size());
        for (int i = 0; i < limit; i++) {
            recommendations.add(scoredEquipment.get(i).getEquipment());
        }
        return recommendations;
    }

    private double calculateRecommendationScore(Hero hero, Equipment item) {
        double baseAttributeMatchScore = calculateBaseAttributeMatchScore(hero.getType(), item);
        return baseAttributeMatchScore
                + item.getRating() * RATING_WEIGHT
                + item.getUsageCount() * USAGE_WEIGHT;
    }

    private double calculateBaseAttributeMatchScore(HeroType heroType, Equipment item) {
        double attackScore = item.getAttackBonus();
        double magicScore = item.getMagicBonus();
        double defenseScore = item.getDefenseBonus();
        double healthScore = item.getHealthBonus() * HEALTH_SCALE;
        double speedScore = item.getSpeedBonus();
        double critScore = item.getCritRate() * CRIT_SCALE;

        switch (heroType) {
            case MAGE:
                magicScore *= MAGE_MAGIC_WEIGHT;
                break;
            case TANK:
            case SUPPORT:
                defenseScore *= TANK_DEFENSE_WEIGHT;
                healthScore *= TANK_HEALTH_WEIGHT;
                break;
            case ASSASSIN:
            case ARCHER:
                attackScore *= ATTACKER_ATTACK_WEIGHT;
                speedScore *= ATTACKER_SPEED_WEIGHT;
                critScore *= ATTACKER_CRIT_WEIGHT;
                break;
            case WARRIOR:
                attackScore *= 1.4;
                defenseScore *= 1.2;
                healthScore *= 1.1;
                break;
            default:
                break;
        }

        return attackScore + magicScore + defenseScore + healthScore + speedScore + critScore;
    }

    private static class ScoredEquipment {
        private final Equipment equipment;
        private final double score;

        private ScoredEquipment(Equipment equipment, double score) {
            this.equipment = equipment;
            this.score = score;
        }

        private Equipment getEquipment() {
            return equipment;
        }

        private double getScore() {
            return score;
        }
    }
}
