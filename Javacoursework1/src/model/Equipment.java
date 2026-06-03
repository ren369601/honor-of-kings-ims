package model;

public class Equipment implements Comparable<Equipment>, Searchable, Reportable {
    private String id;
    private String name;
    private EquipmentType type;
    private int attackBonus;
    private int magicBonus;
    private int defenseBonus;
    private int healthBonus;
    private int price;
    private int usageCount;
    private double rating;

    public Equipment(String id, String name, EquipmentType type, int attackBonus, int magicBonus,
                     int defenseBonus, int healthBonus, int price, double rating) {
        setId(id);
        setName(name);
        setType(type);
        setAttackBonus(attackBonus);
        setMagicBonus(magicBonus);
        setDefenseBonus(defenseBonus);
        setHealthBonus(healthBonus);
        setPrice(price);
        setRating(rating);
    }

    public int getPowerScore() {
        return attackBonus * 2 + magicBonus * 2 + defenseBonus + healthBonus / 20;
    }

    public double getRankingScore() {
        return getPowerScore() + rating * 10 + usageCount * 1.5;
    }

    public void increaseUsageCount() {
        usageCount++;
    }

    public String getStatisticsSummary() {
        return String.format(
                "%s (%s) | Power: %d | Rating: %.1f | Usage: %d | Score: %.2f",
                name,
                type,
                getPowerScore(),
                rating,
                usageCount,
                getRankingScore()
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
        return getStatisticsSummary();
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

    public EquipmentType getType() {
        return type;
    }

    public void setType(EquipmentType type) {
        if (type == null) {
            throw new IllegalArgumentException("equipment type cannot be null");
        }
        this.type = type;
    }

    public int getAttackBonus() {
        return attackBonus;
    }

    public void setAttackBonus(int attackBonus) {
        this.attackBonus = requireNonNegative(attackBonus, "attack bonus");
    }

    public int getMagicBonus() {
        return magicBonus;
    }

    public void setMagicBonus(int magicBonus) {
        this.magicBonus = requireNonNegative(magicBonus, "magic bonus");
    }

    public int getDefenseBonus() {
        return defenseBonus;
    }

    public void setDefenseBonus(int defenseBonus) {
        this.defenseBonus = requireNonNegative(defenseBonus, "defense bonus");
    }

    public int getHealthBonus() {
        return healthBonus;
    }

    public void setHealthBonus(int healthBonus) {
        this.healthBonus = requireNonNegative(healthBonus, "health bonus");
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = requireNonNegative(price, "price");
    }

    public int getUsageCount() {
        return usageCount;
    }

    public void setUsageCount(int usageCount) {
        this.usageCount = requireNonNegative(usageCount, "usage count");
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        if (rating < 0 || rating > 5) {
            throw new IllegalArgumentException("rating must be from 0 to 5");
        }
        this.rating = rating;
    }

    private int requireNonNegative(int value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative");
        }
        return value;
    }

    @Override
    public int compareTo(Equipment other) {
        return Double.compare(getRankingScore(), other.getRankingScore());
    }

    @Override
    public String toString() {
        return "Equipment{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", type=" + type +
                ", price=" + price +
                ", rating=" + rating +
                ", usageCount=" + usageCount +
                '}';
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Equipment)) {
            return false;
        }
        Equipment equipment = (Equipment) other;
        return id.equalsIgnoreCase(equipment.id);
    }

    @Override
    public int hashCode() {
        return id.toLowerCase().hashCode();
    }
}
