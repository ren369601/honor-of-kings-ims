package service;

import model.BattleReport;
import model.Equipment;
import model.Hero;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CombatSimulator {
    private static final int MAX_ROUNDS = 20;
    private static final int MINIMUM_DAMAGE = 18;
    private static final double MIN_VARIATION = 0.85;
    private static final double MAX_VARIATION = 1.15;
    private static final double MAGIC_POWER_WEIGHT = 0.72;
    private static final double SPEED_WEIGHT = 0.24;
    private static final double DEFENSE_REDUCTION_WEIGHT = 0.42;
    private static final double CRIT_RATE_CAP = 0.65;
    private static final double DODGE_RATE_CAP = 0.45;
    private static final double CRIT_DAMAGE_MULTIPLIER = 1.75;

    private final Random random;

    public CombatSimulator() {
        this.random = new Random();
    }

    public BattleReport simulate(Hero firstHero, List<Equipment> firstItems, Hero secondHero, List<Equipment> secondItems) {
        validateHero(firstHero, "firstHero");
        validateHero(secondHero, "secondHero");

        List<Equipment> safeFirstItems = safeItems(firstItems);
        List<Equipment> safeSecondItems = safeItems(secondItems);
        FighterStats firstStats = buildStats(firstHero, safeFirstItems);
        FighterStats secondStats = buildStats(secondHero, safeSecondItems);
        List<String> events = new ArrayList<>();

        int firstHp = firstStats.health;
        int secondHp = secondStats.health;
        int rounds = 0;

        events.add("Battle started: " + firstHero.getName() + " vs " + secondHero.getName() + ".");
        events.add(firstHero.getName() + " starts with " + firstHp + " HP and " + format(firstStats.power) + " power.");
        events.add(secondHero.getName() + " starts with " + secondHp + " HP and " + format(secondStats.power) + " power.");

        while (firstHp > 0 && secondHp > 0 && rounds < MAX_ROUNDS) {
            rounds++;
            events.add("Round " + rounds + " begins.");

            boolean firstActsFirst = firstStats.speed >= secondStats.speed;
            if (firstActsFirst) {
                AttackResult firstAttack = attack(firstHero, firstStats, secondHero, secondStats);
                secondHp = Math.max(0, secondHp - firstAttack.damage);
                events.add(firstAttack.event + " " + secondHero.getName() + " HP: " + secondHp + ".");

                if (secondHp > 0) {
                    AttackResult secondAttack = attack(secondHero, secondStats, firstHero, firstStats);
                    firstHp = Math.max(0, firstHp - secondAttack.damage);
                    events.add(secondAttack.event + " " + firstHero.getName() + " HP: " + firstHp + ".");
                }
            } else {
                AttackResult secondAttack = attack(secondHero, secondStats, firstHero, firstStats);
                firstHp = Math.max(0, firstHp - secondAttack.damage);
                events.add(secondAttack.event + " " + firstHero.getName() + " HP: " + firstHp + ".");

                if (firstHp > 0) {
                    AttackResult firstAttack = attack(firstHero, firstStats, secondHero, secondStats);
                    secondHp = Math.max(0, secondHp - firstAttack.damage);
                    events.add(firstAttack.event + " " + secondHero.getName() + " HP: " + secondHp + ".");
                }
            }
        }

        String winner = decideWinner(firstHero, firstHp, secondHero, secondHp);
        if (rounds >= MAX_ROUNDS && firstHp > 0 && secondHp > 0) {
            events.add("The battle reached the 20 round limit.");
        }
        events.add("Battle finished. Winner: " + winner + ".");

        return new BattleReport(firstHero.getName(), secondHero.getName(), winner, rounds, events);
    }

    private AttackResult attack(Hero attacker, FighterStats attackerStats, Hero defender, FighterStats defenderStats) {
        if (random.nextDouble() < defenderStats.dodgeRate) {
            return new AttackResult(0, defender.getName() + " dodged " + attacker.getName() + "'s attack.");
        }

        double variation = MIN_VARIATION + random.nextDouble() * (MAX_VARIATION - MIN_VARIATION);
        double rawDamage = attackerStats.power * variation - defenderStats.defense * DEFENSE_REDUCTION_WEIGHT;
        int damage = Math.max(MINIMUM_DAMAGE, (int) Math.round(rawDamage));
        boolean critical = random.nextDouble() < attackerStats.critRate;

        if (critical) {
            damage = Math.max(MINIMUM_DAMAGE, (int) Math.round(damage * CRIT_DAMAGE_MULTIPLIER));
        }

        String event = attacker.getName() + " dealt " + damage + " damage to " + defender.getName();
        if (critical) {
            event += " with a critical hit.";
        } else {
            event += ".";
        }
        return new AttackResult(damage, event);
    }

    private FighterStats buildStats(Hero hero, List<Equipment> items) {
        int attack = hero.getAttack();
        int magicPower = deriveBaseMagicPower(hero);
        int defense = hero.getDefense();
        int health = hero.getHealth();
        int speed = deriveBaseSpeed(hero);
        double critRate = deriveBaseCritRate(hero);
        double dodgeRate = deriveBaseDodgeRate(hero);

        for (Equipment item : items) {
            if (item == null) {
                continue;
            }
            attack += item.getAttackBonus();
            magicPower += item.getMagicBonus();
            defense += item.getDefenseBonus();
            health += item.getHpBonus();
            speed += item.getSpeedBonus();
            critRate += item.getCritRate();
            dodgeRate += item.getDodgeRate();
        }

        critRate = Math.min(CRIT_RATE_CAP, critRate);
        dodgeRate = Math.min(DODGE_RATE_CAP, dodgeRate);
        double power = attack + magicPower * MAGIC_POWER_WEIGHT + speed * SPEED_WEIGHT;

        return new FighterStats(attack, magicPower, defense, health, speed, critRate, dodgeRate, power);
    }

    private int deriveBaseMagicPower(Hero hero) {
        switch (hero.getType()) {
            case MAGE:
            case SUPPORT:
                return Math.max(25, hero.getAttack());
            default:
                return Math.max(10, hero.getAttack() / 3);
        }
    }

    private int deriveBaseSpeed(Hero hero) {
        int speed = 80 + hero.getDifficulty() * 3;
        switch (hero.getType()) {
            case ASSASSIN:
            case ARCHER:
                return speed + 14;
            case TANK:
                return speed - 8;
            default:
                return speed;
        }
    }

    private double deriveBaseCritRate(Hero hero) {
        switch (hero.getType()) {
            case ASSASSIN:
                return 0.12;
            case ARCHER:
                return 0.10;
            case WARRIOR:
                return 0.07;
            default:
                return 0.05;
        }
    }

    private double deriveBaseDodgeRate(Hero hero) {
        switch (hero.getType()) {
            case ASSASSIN:
                return 0.10;
            case ARCHER:
                return 0.07;
            case TANK:
                return 0.03;
            default:
                return 0.05;
        }
    }

    private String decideWinner(Hero firstHero, int firstHp, Hero secondHero, int secondHp) {
        if (firstHp <= 0 && secondHp <= 0) {
            return "Draw";
        }
        if (secondHp <= 0) {
            return firstHero.getName();
        }
        if (firstHp <= 0) {
            return secondHero.getName();
        }
        if (firstHp > secondHp) {
            return firstHero.getName();
        }
        if (secondHp > firstHp) {
            return secondHero.getName();
        }
        return "Draw";
    }

    private List<Equipment> safeItems(List<Equipment> items) {
        if (items == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(items);
    }

    private void validateHero(Hero hero, String parameterName) {
        if (hero == null) {
            throw new IllegalArgumentException(parameterName + " cannot be null");
        }
    }

    private String format(double value) {
        return String.format("%.2f", value);
    }

    private static class FighterStats {
        private final int attack;
        private final int magicPower;
        private final int defense;
        private final int health;
        private final int speed;
        private final double critRate;
        private final double dodgeRate;
        private final double power;

        private FighterStats(int attack, int magicPower, int defense, int health, int speed,
                             double critRate, double dodgeRate, double power) {
            this.attack = attack;
            this.magicPower = magicPower;
            this.defense = defense;
            this.health = health;
            this.speed = speed;
            this.critRate = critRate;
            this.dodgeRate = dodgeRate;
            this.power = power;
        }
    }

    private static class AttackResult {
        private final int damage;
        private final String event;

        private AttackResult(int damage, String event) {
            this.damage = damage;
            this.event = event;
        }
    }
}
