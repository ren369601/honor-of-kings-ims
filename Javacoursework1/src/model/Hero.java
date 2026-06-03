package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Hero implements Searchable, Reportable {
    private String id;
    private String name;
    private HeroType type;
    private int attack;
    private int defense;
    private int health;
    private int difficulty;
    private int magicPower;
    private int speed;
    private final List<Equipment> compatibleEquipment;
    private final List<Equipment> equippedItems;

    public Hero(String id, String name, HeroType type, int attack, int defense, int health, int difficulty, int magicPower, int speed) {
        setId(id);
        setName(name);
        setType(type);
        setAttack(attack);
        setDefense(defense);
        setHealth(health);
        setDifficulty(difficulty);
        setMagicPower(magicPower);
        setSpeed(speed);
        this.compatibleEquipment = new ArrayList<>();
        this.equippedItems = new ArrayList<>();
    }

    public Hero(String id, String name, HeroType type, int attack, int defense, int health, int difficulty) {
        this(id, name, type, attack, defense, health, difficulty,
                defaultMagicPower(type, attack), defaultSpeed(type, difficulty));
    }

    private static int defaultMagicPower(HeroType type, int attack) {
        if (type == HeroType.MAGE || type == HeroType.SUPPORT) {
            return Math.max(25, attack);
        }
        return Math.max(10, attack / 3);
    }

    private static int defaultSpeed(HeroType type, int difficulty) {
        int speed = 80 + difficulty * 3;
        if (type == HeroType.ASSASSIN || type == HeroType.ARCHER) {
            return speed + 14;
        }
        if (type == HeroType.TANK) {
            return speed - 8;
        }
        return speed;
    }

    public void addCompatibleEquipment(Equipment equipment) {
        if (equipment == null) {
            throw new IllegalArgumentException("equipment cannot be null");
        }
        if (!compatibleEquipment.contains(equipment)) {
            compatibleEquipment.add(equipment);
        }
    }

    public boolean removeCompatibleEquipment(String equipmentName) {
        if (equipmentName == null) {
            return false;
        }
        boolean removed = compatibleEquipment.removeIf(
                equipment -> equipment.getName().equalsIgnoreCase(equipmentName.trim())
        );
        equippedItems.removeIf(equipment -> equipment.getName().equalsIgnoreCase(equipmentName.trim()));
        return removed;
    }

    public boolean canEquip(Equipment equipment) {
        return compatibleEquipment.contains(equipment);
    }

    public void equipItem(Equipment equipment) {
        if (equipment == null) {
            throw new IllegalArgumentException("equipment cannot be null");
        }
        if (!canEquip(equipment)) {
            throw new IllegalArgumentException(equipment.getName() + " is not compatible with " + name);
        }
        if (!equippedItems.contains(equipment)) {
            equippedItems.add(equipment);
            equipment.increaseUsageCount();
        }
    }

    public boolean unequipItem(String equipmentName) {
        if (equipmentName == null) {
            return false;
        }
        return equippedItems.removeIf(equipment -> equipment.getName().equalsIgnoreCase(equipmentName.trim()));
    }

    public int getCombatPower() {
        int equipmentPower = 0;
        for (Equipment equipment : equippedItems) {
            equipmentPower += equipment.getPowerScore();
        }
        return attack * 2 + defense + health / 20 + magicPower + speed / 2 + equipmentPower;
    }

    public String getDetailSummary() {
        return String.format(
                "%s (%s) | ATK: %d | DEF: %d | HP: %d | MAG: %d | SPD: %d | Power: %d",
                name,
                type,
                attack,
                defense,
                health,
                magicPower,
                speed,
                getCombatPower()
        );
    }

    @Override
    public boolean matches(String keyword) {
        if (keyword == null) {
            return false;
        }
        String normalizedKeyword = keyword.trim().toLowerCase();
        return id.toLowerCase().contains(normalizedKeyword)
                || name.toLowerCase().contains(normalizedKeyword)
                || type.name().toLowerCase().contains(normalizedKeyword);
    }

    @Override
    public String generateReport() {
        return getDetailSummary();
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

    public HeroType getType() {
        return type;
    }

    public void setType(HeroType type) {
        if (type == null) {
            throw new IllegalArgumentException("hero type cannot be null");
        }
        this.type = type;
    }

    public int getAttack() {
        return attack;
    }

    public void setAttack(int attack) {
        this.attack = requireNonNegative(attack, "attack");
    }

    public int getDefense() {
        return defense;
    }

    public void setDefense(int defense) {
        this.defense = requireNonNegative(defense, "defense");
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        if (health <= 0) {
            throw new IllegalArgumentException("health must be positive");
        }
        this.health = health;
    }

    public int getHp() {
        return getHealth();
    }

    public int getMagicPower() {
        return magicPower;
    }

    public void setMagicPower(int magicPower) {
        this.magicPower = requireNonNegative(magicPower, "magic power");
    }

    public int getSpeed() {
        return speed;
    }

    public void setSpeed(int speed) {
        this.speed = requireNonNegative(speed, "speed");
    }

    public int getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(int difficulty) {
        if (difficulty < 1 || difficulty > 10) {
            throw new IllegalArgumentException("difficulty must be from 1 to 10");
        }
        this.difficulty = difficulty;
    }

    public List<Equipment> getCompatibleEquipment() {
        return Collections.unmodifiableList(compatibleEquipment);
    }

    public List<Equipment> getEquippedItems() {
        return Collections.unmodifiableList(equippedItems);
    }

    private int requireNonNegative(int value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative");
        }
        return value;
    }

    @Override
    public String toString() {
        return "Hero{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", type=" + type +
                ", attack=" + attack +
                ", defense=" + defense +
                ", health=" + health +
                ", magicPower=" + magicPower +
                ", speed=" + speed +
                ", difficulty=" + difficulty +
                '}';
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Hero)) {
            return false;
        }
        Hero hero = (Hero) other;
        return id.equalsIgnoreCase(hero.id);
    }

    @Override
    public int hashCode() {
        return id.toLowerCase().hashCode();
    }
}
