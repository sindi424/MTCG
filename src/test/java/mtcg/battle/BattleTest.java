package mtcg.battle;

import mtcg.model.Card;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class BattleTest {

    private static Card card(String name, double damage) {
        return new Card(name + "-" + damage, name, damage);
    }

    @Test
    void monstersIgnoreElements() {
        assertEquals(10, Battle.calculateDamage(card("WaterGoblin", 10), card("FireTroll", 15)));
        assertEquals(15, Battle.calculateDamage(card("FireTroll", 15), card("WaterGoblin", 10)));
    }

    @Test
    void elementsCountWhenASpellIsInvolved() {
        // water is effective against fire
        assertEquals(20, Battle.calculateDamage(card("WaterSpell", 10), card("FireSpell", 10)));
        assertEquals(5, Battle.calculateDamage(card("FireSpell", 10), card("WaterSpell", 10)));
        // fire vs normal monster
        assertEquals(40, Battle.calculateDamage(card("FireSpell", 20), card("Knight", 50)));
        // same element, no change
        assertEquals(30, Battle.calculateDamage(card("RegularSpell", 30), card("Ork", 30)));
    }

    @Test
    void goblinsAreAfraidOfDragons() {
        assertEquals(0, Battle.calculateDamage(card("FireGoblin", 100), card("Dragon", 10)));
    }

    @Test
    void wizardControlsOrks() {
        assertEquals(0, Battle.calculateDamage(card("Ork", 100), card("Wizard", 10)));
    }

    @Test
    void knightDrownsAgainstWaterSpell() {
        assertEquals(0, Battle.calculateDamage(card("Knight", 100), card("WaterSpell", 10)));
    }

    @Test
    void krakenIsImmuneToSpells() {
        assertEquals(0, Battle.calculateDamage(card("FireSpell", 100), card("Kraken", 10)));
    }

    @Test
    void fireElvesEvadeDragons() {
        assertEquals(0, Battle.calculateDamage(card("Dragon", 100), card("FireElf", 10)));
        // only fire elves can do that
        assertEquals(100, Battle.calculateDamage(card("Dragon", 100), card("WaterElf", 10)));
    }

    @Test
    void strongerDeckWinsAndTakesAllCards() {
        List<Card> strong = List.of(card("Knight", 50), card("Troll", 55), card("Ork", 60), card("Elf", 45));
        List<Card> weak = List.of(card("Goblin", 5), card("Goblin", 10), card("Elf", 15), card("Troll", 20));

        BattleResult result = new Battle("alice", strong, "bob", weak, new Random(42)).fight();

        assertEquals("alice", result.winner());
        assertEquals(4, result.rounds());
        assertEquals(5, result.log().size()); // 4 rounds + summary line
    }

    @Test
    void equalDecksEndInADrawAfterMaxRounds() {
        List<Card> deck = List.of(card("Knight", 20), card("Knight", 20), card("Knight", 20), card("Knight", 20));

        BattleResult result = new Battle("alice", deck, "bob", deck, new Random(1)).fight();

        assertTrue(result.isDraw());
        assertEquals(Battle.MAX_ROUNDS, result.rounds());
    }

    @Test
    void battleDoesNotChangeTheOriginalDecks() {
        List<Card> deck1 = new ArrayList<>(List.of(card("Dragon", 50), card("Dragon", 50), card("Dragon", 50), card("Dragon", 50)));
        List<Card> deck2 = new ArrayList<>(List.of(card("Ork", 10), card("Ork", 10), card("Ork", 10), card("Ork", 10)));

        new Battle("alice", deck1, "bob", deck2).fight();

        assertEquals(4, deck1.size());
        assertEquals(4, deck2.size());
    }
}
