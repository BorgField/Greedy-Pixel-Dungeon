package com.shatteredpixel.shatteredpixeldungeon.actors;

/**
 * Immutable parameters for a damage operation.
 */
public final class DamageRequest {
    public final Char attacker;
    public final Object source;
    public final DamageType type;
    public final ElementType element;
    public final boolean canCritical;

    public DamageRequest(Char attacker, Object source, DamageType type,
                         ElementType element, boolean canCritical) {
        if (source == null) {
            throw new IllegalArgumentException("source must not be null");
        }
        this.attacker = attacker;
        this.source = source;
        this.type = type == null ? DamageType.PHYSICAL : type;
        this.element = element == null ? ElementType.NONE : element;
        this.canCritical = canCritical;
    }
}
