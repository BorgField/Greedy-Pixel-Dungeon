package com.shatteredpixel.shatteredpixeldungeon.actors;

/**
 * 显式的一级伤害类型。
 * <p>
 * 物理、魔法、真伤与各元素伤害彼此独立、平等；一次伤害只属于一个类型。
 * 旧的元素标签（燃烧、冰霜、电击、毒气、腐蚀等）已归并到对应元素类型中，
 * 不再作为与元素并列的第二分类维度存在。
 * <p>
 * 图标编号与 FloatingText 中的图标顺序对应（直接使用数字避免加载纹理资源）。
 * resist()/isImmune() 仍按实际来源类判定，本枚举负责伤害分类、护甲/防御规则、
 * 元素攻防属性映射与图标语义。
 */
public enum DamageType {

    // ===== 平等的核心伤害类型 =====
    PHYSICAL(0, false, null, null),                       // 物理伤害（受护甲减免）
    MAGICAL(2, false, Attr.MAGIC_DAMAGE, Attr.MAGIC_DEFENSE), // 魔法/法术伤害
    TRUE(1, true, null, null),                            // 真伤（无视护甲与元素防御）
    FIRE(6, false, Attr.FIRE_DAMAGE, Attr.FIRE_DEFENSE),               // 火属性
    ICE(8, false, Attr.ICE_DAMAGE, Attr.ICE_DEFENSE),                  // 冰属性
    POISON(13, false, Attr.POISON_DAMAGE, Attr.POISON_DEFENSE),        // 毒属性
    ACID(12, false, Attr.ACID_DAMAGE, Attr.ACID_DEFENSE),              // 酸属性
    ELECTRIC(7, false, Attr.ELECTRIC_DAMAGE, Attr.ELECTRIC_DEFENSE),   // 电属性

    // ===== 兼容旧系统的非元素功能/环境类型 =====
    PHYSICAL_NO_BLOCK(1, true, null, null), // 无视护甲的物理伤害（狙击手远程、武僧、特定环境伤害等）
    PICK(3, false, null, null),             // 镐子
    HUNGER(5, false, null, null),           // 饥饿
    WATER(9, false, null, null),            // 蒸汽/热水
    BLEEDING(10, false, null, null),        // 流血
    DEFERRED(15, false, null, null),        // 粘稠护甲延迟伤害
    CORRUPTION(16, false, null, null),      // 腐败
    AMULET(17, false, null, null),          // 飞升挑战
    OTHER(0, false, null, null);            // 兜底类型

    /** 该伤害类型对应的默认漂浮伤害图标编号 */
    public final int icon;
    private final boolean ignoresArmor;
    private final Attr damageAttr;
    private final Attr defenseAttr;

    DamageType(int icon, boolean ignoresArmor, Attr damageAttr, Attr defenseAttr) {
        this.icon = icon;
        this.ignoresArmor = ignoresArmor;
        this.damageAttr = damageAttr;
        this.defenseAttr = defenseAttr;
    }

    /** 是否为魔法伤害（受反魔场/奥术护甲/魔法免疫类逻辑影响） */
    public boolean isMagical() {
        return this == MAGICAL;
    }

    /** 是否无视护甲与元素防御，属于真伤类型。 */
    public boolean isTrueDamage() {
        return this == TRUE;
    }

    /** Whether this type bypasses the attack's physical defense roll. */
    public boolean ignoresArmor() {
        return ignoresArmor;
    }

    /** 该类型的伤害加成属性；没有对应属性时返回 null。 */
    public Attr damageAttr() {
        return damageAttr;
    }

    /** 该类型的元素防御属性；没有元素防御时返回 null。 */
    public Attr defenseAttr() {
        return defenseAttr;
    }

    /** 是否有独立的元素防御骰。 */
    public boolean hasElementalDefense() {
        return defenseAttr != null;
    }
}
