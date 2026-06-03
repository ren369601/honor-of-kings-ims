package model;

import java.util.ArrayList;
import java.util.List;

public class BattleReport implements Reportable {
    private String matchId;
    private String heroAName;
    private String heroBName;
    private String winnerName;
    private List<String> combatLogs;
    private int totalRounds;

    public BattleReport(String matchId, String heroAName, String heroBName) {
        this.matchId = matchId;
        this.heroAName = heroAName;
        this.heroBName = heroBName;
        this.combatLogs = new ArrayList<>();
        this.totalRounds = 0;
    }

    public BattleReport(String heroAName, String heroBName, String winnerName, int totalRounds, List<String> combatLogs) {
        this.matchId = "SIM-" + System.currentTimeMillis();
        this.heroAName = heroAName;
        this.heroBName = heroBName;
        this.winnerName = winnerName;
        this.totalRounds = totalRounds;
        this.combatLogs = new ArrayList<>(combatLogs);
    }

    public void addLog(String log) {
        this.combatLogs.add(log);
    }

    public void setWinnerName(String winnerName) {
        this.winnerName = winnerName;
    }

    public void setTotalRounds(int totalRounds) {
        this.totalRounds = totalRounds;
    }

    @Override
    public String generateReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("========= COMBAT DUEL REPORT (ID: ").append(matchId).append(") =========\n");
        sb.append("Fighters: ").append(heroAName).append(" vs ").append(heroBName).append("\n");
        sb.append("Total Rounds: ").append(totalRounds).append("\n");
        sb.append("----------------- Battle Logs -----------------\n");
        for (String log : combatLogs) {
            sb.append(log).append("\n");
        }
        sb.append("-----------------------------------------------\n");
        sb.append("WINNER: ").append(winnerName).append("\n");
        sb.append("==================================================\n");
        return sb.toString();
    }
}
