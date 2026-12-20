package mtcg.model;

public enum Element {
    WATER, FIRE, NORMAL;

    /** water beats fire, fire beats normal, normal beats water */
    public boolean isStrongAgainst(Element other) {
        return (this == WATER && other == FIRE)
                || (this == FIRE && other == NORMAL)
                || (this == NORMAL && other == WATER);
    }
}
