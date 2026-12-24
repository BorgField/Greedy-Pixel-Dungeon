package com.shatteredpixel.shatteredpixeldungeon.actors;

import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;

/**
 * 显式的伤害类型枚举，用于替代基于 instanceof 的伤害判断。
 * <p>
 * 每个枚举值自带默认伤害图标 (icon)，新增伤害类型时必须提供；
 * {@link #isMagical()} 用于判定是否走魔法减伤/反魔逻辑。
 * <p>
 * 注意：resist()/isImmune() 的判定并不使用本枚举 —— 上游抵抗体系是
 * 类匹配制 (c.isAssignableFrom(src.getClass()))，魔法伤害的来源可能是
 * 任意法杖/卷轴类，无法由枚举唯一确定。因此伤害流程中始终以实际来源类
 * (src.getClass()) 做抵抗判定，本枚举只负责分类（图标、魔法减伤）与
 * 供调用方显式声明伤害种类。
 */
public enum DamageType {
    PHYSICAL(FloatingText.PHYS_DMG),           // 普通物理（受护甲减免）
    PHYSICAL_NO_BLOCK(FloatingText.PHYS_DMG_NO_BLOCK, true),  // 无视护甲的物理伤害（狙击手远程、武僧、特定环境伤害等）
    MAGICAL(FloatingText.MAGIC_DMG),           // 魔法伤害（受反魔场/奥术护甲减免）
    PICK(FloatingText.PICK_DMG),               // 镐子
    HUNGER(FloatingText.HUNGER),               // 饥饿
    BURNING(FloatingText.BURNING),             // 燃烧
    FROST(FloatingText.FROST),                 // 冰霜
    WATER(FloatingText.WATER),                 // 蒸汽/热水
    SHOCKING(FloatingText.SHOCKING),           // 电击
    BLEEDING(FloatingText.BLEEDING),           // 流血
    TOXIC(FloatingText.TOXIC),                 // 毒气
    CORROSION(FloatingText.CORROSION),         // 腐蚀
    POISON(FloatingText.POISON),               // 毒素
    OOZE(FloatingText.OOZE),                   // 黏液
    DEFERRED(FloatingText.DEFERRED),           // 粘稠护甲延迟伤害
    CORRUPTION(FloatingText.CORRUPTION),       // 腐败
    AMULET(FloatingText.AMULET),               // 飞升挑战
    // 以下为模组新增类型
    MAGICAL_DISPELLING(FloatingText.MAGIC_DMG),// 驱散药水反转的魔法伤害
    BURST_BURNING(FloatingText.BURNING),       // 烈焰药水反伤
    SHIVA_BANGLE(FloatingText.PHYS_DMG),       // 湿婆手镯（如有独立伤害）
    COMBAT_MODIFIER(FloatingText.PHYS_DMG),    // 战斗修饰器特殊伤害
    OTHER(FloatingText.PHYS_DMG);              // 兜底类型

    /** 该伤害类型对应的默认漂浮伤害图标 */
    public final int icon;
    private final boolean ignoresArmor;

    DamageType(int icon) {
        this(icon, false);
    }

    DamageType(int icon, boolean ignoresArmor) {
        this.icon = icon;
        this.ignoresArmor = ignoresArmor;
    }

    /** 是否为魔法伤害（受反魔场/奥术护甲/魔法免疫类逻辑影响） */
    public boolean isMagical() {
        return this == MAGICAL || this == MAGICAL_DISPELLING;
    }

    /** Whether this type bypasses the attack's physical defense roll. */
    public boolean ignoresArmor() {
        return ignoresArmor;
    }
}
