package com.shatteredpixel.shatteredpixeldungeon.actors;

/**
 * Immutable parameters for a damage operation.
 */
public final class DamageRequest {
    public final Char attacker;
    public final Object source;
    public final DamageType type;
    public final boolean canCritical;

    public DamageRequest(Char attacker, Object source, DamageType type,
                         boolean canCritical) {
        if (source == null) {
            throw new IllegalArgumentException("source must not be null");
        }
        this.attacker = attacker;
        this.source = source;
        this.type = type == null ? DamageType.PHYSICAL : type;
        this.canCritical = canCritical;
    }
}
