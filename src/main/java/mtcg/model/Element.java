package mtcg.model;

public enum Element {
    WATER, FIRE, NORMAL;

    public boolean isStrongAgainst(Element other) {
        return (this == WATER && other == FIRE)
                || (this == FIRE && other == NORMAL)
                || (this == NORMAL && other == WATER);
    }
}
