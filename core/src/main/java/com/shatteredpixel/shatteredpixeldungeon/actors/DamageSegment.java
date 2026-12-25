package com.shatteredpixel.shatteredpixeldungeon.actors;

import com.watabou.utils.Random;

/**
 * 一次攻击中的一个显式伤害段。
 * 每个伤害段只有单一 DamageType（物理、魔法、真伤或某个元素）。
 */
public final class DamageSegment {
    public DamageType damageType;
    public float damage;
    public boolean canCritical;
    public float criticalChance;
    public float criticalMultiplier;
    public boolean critical;
    public int defenseRoll;
    public int effectiveDamage;

    public DamageSegment(DamageType damageType, float damage) {
        this.damageType = damageType == null ? DamageType.PHYSICAL : damageType;
        this.damage = damage;
        this.criticalMultiplier = 1.5f;
    }

    public DamageSegment critical(boolean canCritical, float chance, float multiplier) {
        this.canCritical = canCritical;
        this.criticalChance = DamagePipeline.criticalChance(chance, 0f);
        this.criticalMultiplier = DamagePipeline.criticalMultiplier(multiplier);
        return this;
    }

    public void rollCritical(Char attacker) {
        critical = canCritical && criticalChance > 0f && Random.Float() < criticalChance;
        if (critical) damage *= criticalMultiplier;
    }
}
