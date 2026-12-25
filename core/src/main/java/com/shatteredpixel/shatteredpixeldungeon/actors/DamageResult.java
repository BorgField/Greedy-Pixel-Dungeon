package com.shatteredpixel.shatteredpixeldungeon.actors;

/**
 * Immutable snapshot of a completed damage operation.
 */
public final class DamageResult {
    public final Char target;
    public final Object source;
    public final DamageType type;
    public final ElementType element;
    public final int incomingDamage;
    public final int hpDamage;
    public final int shieldDamage;
    public final boolean killed;

    /** Negative damage values are normalized to zero. */
    public DamageResult(Char target, Object source, DamageType type,
                        ElementType element, int incomingDamage, int hpDamage,
                        int shieldDamage, boolean killed) {
        this.target = target;
        this.source = source;
        this.type = type == null ? DamageType.PHYSICAL : type;
        this.element = element == null ? ElementType.NONE : element;
        this.incomingDamage = Math.max(0, incomingDamage);
        this.hpDamage = Math.max(0, hpDamage);
        this.shieldDamage = Math.max(0, shieldDamage);
        this.killed = killed;
    }
}
