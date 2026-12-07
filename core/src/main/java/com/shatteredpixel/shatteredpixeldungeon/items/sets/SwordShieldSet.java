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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemTag;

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
        // 用专属 Buff 而不是通用的 Haste：回收时才能只撤销套装这一份
        Buff.prolong(hero, SwordShieldSetBuff.class, HASTE_DURATION);
    }

    @Override
    public void removeSetEffect(Hero hero) {
        // 只移除本套装提供的加速，不影响天赋/植物/神器等其它来源的 Haste
        Buff.detach(hero, SwordShieldSetBuff.class);
    }
}