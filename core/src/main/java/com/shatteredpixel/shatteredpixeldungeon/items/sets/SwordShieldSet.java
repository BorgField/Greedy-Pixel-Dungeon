/*
 * Greedy Pixel Dungeon
 * Copyright (C) 2024
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.items.sets;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemTag;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 剑盾套装示例
 * 同时装备任意剑系武器与任意盾牌时触发（基于标签判定，不依赖具体物品类）
 * 效果:获得20回合极速buff
 */
public class SwordShieldSet extends EquipmentSet {

    private static final float HASTE_DURATION = 20f;

    public SwordShieldSet() {
        super("sword_shield_set");
    }

    @Override
    public Set<ItemTag> getRequiredTags() {
        return new HashSet<>(Arrays.asList(ItemTag.SWORD_SYSTEM, ItemTag.SHIELD_SYSTEM));
    }

    @Override
    public void applySetEffect(Hero hero) {
        Buff.prolong(hero, Haste.class, HASTE_DURATION);
        GLog.p(Messages.get(this, "activated", setName()));
    }

    @Override
    public void removeSetEffect(Hero hero) {
        // 移除套装施加的极速效果，防止换装后残留
        Buff.detach(hero, Haste.class);
    }
}