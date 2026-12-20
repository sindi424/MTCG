package mtcg.battle;

import mtcg.model.Card;
import mtcg.model.Element;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Battle {
    public static final int MAX_ROUNDS = 100;

    private final String player1;
    private final String player2;
    private final List<Card> deck1;
    private final List<Card> deck2;
    private final Random random;

    public Battle(String player1, List<Card> deck1, String player2, List<Card> deck2) {
        this(player1, deck1, player2, deck2, new Random());
    }

    // random can be passed in so the tests are reproducible
    public Battle(String player1, List<Card> deck1, String player2, List<Card> deck2, Random random) {
        this.player1 = player1;
        this.player2 = player2;
        // copies, the battle only moves cards around inside the fight
        this.deck1 = new ArrayList<>(deck1);
        this.deck2 = new ArrayList<>(deck2);
        this.random = random;
    }

    public BattleResult fight() {
        List<String> log = new ArrayList<>();
        int round = 0;

        while (round < MAX_ROUNDS && !deck1.isEmpty() && !deck2.isEmpty()) {
            round++;
            Card card1 = deck1.get(random.nextInt(deck1.size()));
            Card card2 = deck2.get(random.nextInt(deck2.size()));

            double damage1 = calculateDamage(card1, card2);
            double damage2 = calculateDamage(card2, card1);

            String line = "Round " + round + ": " + player1 + " " + card1.getName() + " (" + format(damage1) + ") vs "
                    + player2 + " " + card2.getName() + " (" + format(damage2) + ")";

            if (damage1 > damage2) {
                deck2.remove(card2);
                deck1.add(card2);
                line += " => " + card1.getName() + " wins";
            } else if (damage2 > damage1) {
                deck1.remove(card1);
                deck2.add(card1);
                line += " => " + card2.getName() + " wins";
            } else {
                line += " => draw";
            }
            log.add(line);
        }

        String winner = null;
        if (deck2.isEmpty()) {
            winner = player1;
        } else if (deck1.isEmpty()) {
            winner = player2;
        }
        log.add(winner == null ? "Draw after " + round + " rounds" : winner + " wins after " + round + " rounds");

        return new BattleResult(player1, player2, winner, round, log);
    }

    /**
     * Damage of the attacker when it fights against the defender.
     * Specialties first, then element effectiveness (only if a spell is involved).
     */
    public static double calculateDamage(Card attacker, Card defender) {
        if (attacker.is("Goblin") && defender.is("Dragon")) return 0; // goblins are too afraid of dragons
        if (attacker.is("Ork") && defender.is("Wizard")) return 0;    // wizards control orks
        if (attacker.is("Knight") && defender.isSpell() && defender.getElement() == Element.WATER) return 0; // knight drowns
        if (attacker.isSpell() && defender.is("Kraken")) return 0;    // kraken is immune to spells
        if (attacker.is("Dragon") && defender.getName().equals("FireElf")) return 0; // fire elves evade dragons

        double damage = attacker.getDamage();
        if (attacker.isSpell() || defender.isSpell()) {
            if (attacker.getElement().isStrongAgainst(defender.getElement())) {
                damage *= 2;
            } else if (defender.getElement().isStrongAgainst(attacker.getElement())) {
                damage /= 2;
            }
        }
        return damage;
    }

    private static String format(double value) {
        return value == Math.floor(value) ? String.valueOf((int) value) : String.valueOf(value);
    }
}
