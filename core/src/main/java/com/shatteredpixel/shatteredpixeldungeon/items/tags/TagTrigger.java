package com.shatteredpixel.shatteredpixeldungeon.items.tags;

/**
 * 词条效果触发时机
 * 决定 ItemTagEffect 在什么时机被调用
 */
public enum TagTrigger {

    /**
     * 标签被添加到物品上时（addTag）
     */
    ON_TAG_ADDED,

    /**
     * 标签从物品上移除时（removeTag）
     */
    ON_TAG_REMOVED,

    /**
     * 物品被装备时
     */
    ON_EQUIP,

    /**
     * 物品被卸下时
     */
    ON_UNEQUIP,

    /**
     * 物品被拾取进背包时
     */
    ON_PICKUP,

    /**
     * 物品被丢弃时
     */
    ON_DROP
}
