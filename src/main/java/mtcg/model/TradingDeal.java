package mtcg.model;

public class TradingDeal {
    private String id;
    private String owner;
    private Card card;
    private CardType requiredType;
    private double minimumDamage;

    public TradingDeal(String id, String owner, Card card, CardType requiredType, double minimumDamage) {
        this.id = id;
        this.owner = owner;
        this.card = card;
        this.requiredType = requiredType;
        this.minimumDamage = minimumDamage;
    }

    public boolean accepts(Card offered) {
        return offered.getType() == requiredType && offered.getDamage() >= minimumDamage;
    }

    public String getId() {
        return id;
    }

    public String getOwner() {
        return owner;
    }

    public Card getCard() {
        return card;
    }

    public CardType getRequiredType() {
        return requiredType;
    }

    public double getMinimumDamage() {
        return minimumDamage;
    }
}
