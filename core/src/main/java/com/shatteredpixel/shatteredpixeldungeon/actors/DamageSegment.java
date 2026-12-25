package com.shatteredpixel.shatteredpixeldungeon.actors;

import com.watabou.utils.Random;

/**
 * 一次攻击中的一个显式伤害段。
 * 物理属性由 DamageType 表达，元素属性由 ElementType 表达，二者互不覆盖。
 */
public final class DamageSegment {
    public DamageType damageType;
    public ElementType elementType;
    public float damage;
    public boolean canCritical;
    public float criticalChance;
    public float criticalMultiplier;
    public boolean critical;
    public int defenseRoll;
    public int effectiveDamage;

    public DamageSegment(DamageType damageType, ElementType elementType, float damage) {
        this.damageType = damageType == null ? DamageType.PHYSICAL : damageType;
        this.elementType = elementType == null ? ElementType.NONE : elementType;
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
