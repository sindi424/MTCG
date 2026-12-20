package mtcg.battle;

import java.util.List;

/**
 * winner is null when the battle ended in a draw (100 rounds without a winner)
 */
public record BattleResult(String player1, String player2, String winner, int rounds, List<String> log) {

    public boolean isDraw() {
        return winner == null;
    }
}
