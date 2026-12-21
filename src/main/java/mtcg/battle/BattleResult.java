package mtcg.battle;

import java.util.List;

public record BattleResult(String player1, String player2, String winner, int rounds, List<String> log) {

    public boolean isDraw() {
        return winner == null;
    }
}
