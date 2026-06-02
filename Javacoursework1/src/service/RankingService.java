package service;

import model.Equipment;
import model.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RankingService {
    private final GameDataManager dataManager;

    public RankingService(GameDataManager dataManager) {
        this.dataManager = dataManager;
    }

    public List<Player> topPlayersByWinRate(int limit) {
        List<Player> result = new ArrayList<>(dataManager.getPlayers());
        result.sort(Comparator.comparingDouble(Player::getWinRate)
                .thenComparingInt(Player::getLevel)
                .thenComparingInt(Player::getTotalMatches)
                .reversed()
                .thenComparing(Player::getName));
        return limit(result, limit);
    }

    public List<Player> topPlayersByLevel(int limit) {
        List<Player> result = new ArrayList<>(dataManager.getPlayers());
        result.sort(Comparator.comparingInt(Player::getLevel)
                .thenComparingDouble(Player::getWinRate)
                .reversed()
                .thenComparing(Player::getName));
        return limit(result, limit);
    }

    public List<Player> topPlayersByMatches(int limit) {
        List<Player> result = new ArrayList<>(dataManager.getPlayers());
        result.sort(Comparator.comparingInt(Player::getTotalMatches)
                .thenComparingDouble(Player::getWinRate)
                .reversed()
                .thenComparing(Player::getName));
        return limit(result, limit);
    }

    public List<Equipment> topEquipmentByScore(int limit) {
        List<Equipment> result = new ArrayList<>(dataManager.getEquipment());
        result.sort(Comparator.comparingDouble(Equipment::getRankingScore)
                .reversed()
                .thenComparing(Equipment::getName));
        return limit(result, limit);
    }

    private <T> List<T> limit(List<T> source, int limit) {
        if (limit < source.size()) {
            return new ArrayList<>(source.subList(0, Math.max(limit, 0)));
        }
        return source;
    }
}
