package com.shatteredpixel.shatteredpixeldungeon.actors;

/**
 * 与 DamageType 正交的元素轴。元素决定元素伤害和元素防御属性，
 * DamageType 继续负责图标、旧有魔法语义和护甲规则。
 */
public enum ElementType {
    NONE(null, null),
    FIRE(Attr.FIRE_DAMAGE, Attr.FIRE_DEFENSE),
    ICE(Attr.ICE_DAMAGE, Attr.ICE_DEFENSE),
    POISON(Attr.POISON_DAMAGE, Attr.POISON_DEFENSE),
    ACID(Attr.ACID_DAMAGE, Attr.ACID_DEFENSE),
    ELECTRIC(Attr.ELECTRIC_DAMAGE, Attr.ELECTRIC_DEFENSE),
    MAGIC(Attr.MAGIC_DAMAGE, Attr.MAGIC_DEFENSE);

    public final Attr damageAttr;
    public final Attr defenseAttr;

    ElementType(Attr damageAttr, Attr defenseAttr) {
        this.damageAttr = damageAttr;
        this.defenseAttr = defenseAttr;
    }

    public boolean isElemental() {
        return this != NONE;
    }
}
