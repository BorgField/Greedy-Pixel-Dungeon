package com.shatteredpixel.shatteredpixeldungeon.custom.buffs.modifier;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageType;

/** Mutable damage data passed through typed combat modifier hooks. */
public final class DamageAdjust {

    public enum Phase {
        /** Select or replace the type of a character attack. */
        TYPE_SELECTION,
        /** Modify an attack after the attacker's ordinary damage bonuses. */
        OUTGOING,
        /** Modify incoming damage before source-based resistances. */
        PRE_RESIST,
        /** Modify damage after source-based resistances and champion reduction. */
        POST_RESIST,
        /** Modify rounded damage immediately before legacy damage hooks and shields. */
        PRE_SHIELD
    }

    public final Phase phase;
    public final Char target;
    public final Char attacker;
    public final Object src;
    public DamageType type;
    public float damage;
    public boolean blocked;

    public DamageAdjust(Phase phase, Char target, Char attacker, Object src,
                        DamageType type, float damage) {
        this.phase = phase;
        this.target = target;
        this.attacker = attacker;
        this.src = src;
        this.type = type;
        this.damage = damage;
    }
}
