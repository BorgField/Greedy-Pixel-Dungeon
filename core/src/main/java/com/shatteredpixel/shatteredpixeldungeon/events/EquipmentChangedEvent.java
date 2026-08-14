package com.shatteredpixel.shatteredpixeldungeon.events;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;

/**
 * 装备变化事件
 * 当英雄装备或卸下物品时触发
 * 由物品的装备/卸下流程发出，供套装系统、词条效果等订阅
 */
public class EquipmentChangedEvent extends GameEvent {
    private final Hero hero;
    private final Item item;
    private final boolean equipped;

    public EquipmentChangedEvent(Hero hero, Item item, boolean equipped) {
        this.hero = hero;
        this.item = item;
        this.equipped = equipped;
    }

    public Hero getHero() {
        return hero;
    }

    public Item getItem() {
        return item;
    }

    /**
     * @return true 表示装备，false 表示卸下
     */
    public boolean isEquipped() {
        return equipped;
    }
}
