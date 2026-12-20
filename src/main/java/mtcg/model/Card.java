package mtcg.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Element and type are not stored separately, they come from the name
 * like in the original curl script: "WaterGoblin", "FireSpell", "Dragon", ...
 */
public class Card {
    @JsonAlias("Id")
    private String id;
    @JsonAlias("Name")
    private String name;
    @JsonAlias("Damage")
    private double damage;
    private boolean inDeck;

    public Card() {
    }

    public Card(String id, String name, double damage) {
        this.id = id;
        this.name = name;
        this.damage = damage;
    }

    public Element getElement() {
        if (name.startsWith("Water")) return Element.WATER;
        if (name.startsWith("Fire")) return Element.FIRE;
        return Element.NORMAL;
    }

    public CardType getType() {
        return name.endsWith("Spell") ? CardType.SPELL : CardType.MONSTER;
    }

    @JsonIgnore
    public boolean isSpell() {
        return getType() == CardType.SPELL;
    }

    /** e.g. is("Goblin") is true for "Goblin", "WaterGoblin" and "FireGoblin" */
    public boolean is(String kind) {
        return name.endsWith(kind);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getDamage() {
        return damage;
    }

    public void setDamage(double damage) {
        this.damage = damage;
    }

    public boolean isInDeck() {
        return inDeck;
    }

    public void setInDeck(boolean inDeck) {
        this.inDeck = inDeck;
    }

    @Override
    public String toString() {
        return name + " (" + damage + ")";
    }
}
