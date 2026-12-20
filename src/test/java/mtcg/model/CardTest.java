package mtcg.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CardTest {

    @Test
    void elementAndTypeComeFromTheName() {
        Card spell = new Card("1", "WaterSpell", 20);
        assertEquals(Element.WATER, spell.getElement());
        assertEquals(CardType.SPELL, spell.getType());

        Card dragon = new Card("2", "Dragon", 50);
        assertEquals(Element.NORMAL, dragon.getElement());
        assertEquals(CardType.MONSTER, dragon.getType());

        assertEquals(Element.FIRE, new Card("3", "FireElf", 10).getElement());
    }

    @Test
    void isMatchesTheMonsterKind() {
        assertTrue(new Card("1", "WaterGoblin", 10).is("Goblin"));
        assertFalse(new Card("2", "Goblin", 10).is("Dragon"));
    }

    @Test
    void elementCycle() {
        assertTrue(Element.WATER.isStrongAgainst(Element.FIRE));
        assertTrue(Element.FIRE.isStrongAgainst(Element.NORMAL));
        assertTrue(Element.NORMAL.isStrongAgainst(Element.WATER));
        assertFalse(Element.FIRE.isStrongAgainst(Element.WATER));
    }
}
