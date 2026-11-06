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

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.events.EquipmentChangedEvent;
import com.shatteredpixel.shatteredpixeldungeon.events.SubscribeEvent;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemTag;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 套装系统基类
 *
 * 设计说明：
 * - 套装条件基于物品标签（ItemTag）：getRequiredTags() 返回套装需要的全部标签，
 *   英雄装备中物品携带全部所需标签即视为满足条件
 * - 触发方式为事件驱动：装备/卸下物品时发出的 {@link EquipmentChangedEvent}
 *   驱动检测，不再需要在物品流程中硬编码调用
 * - 检测范围覆盖全部装备槽位：主武器1-4、副武器、护甲、神器、饰品、戒指
 *
 * 使用示例：
 * <pre>
 * public class SwordShieldSet extends EquipmentSet {
 *     public SwordShieldSet() { super("sword_shield_set"); }
 *
 *     public Set&lt;ItemTag&gt; getRequiredTags() {
 *         return new HashSet&lt;&gt;(Arrays.asList(ItemTag.SWORD_SYSTEM, ItemTag.SHIELD_SYSTEM));
 *     }
 *
 *     public void applySetEffect(Hero hero) {
 *         Buff.affect(hero, Haste.class, 20f);
 *     }
 *
 *     public void removeSetEffect(Hero hero) {
 *         Buff.detach(hero, Haste.class);
 *     }
 * }
 * </pre>
 */
public abstract class EquipmentSet {

    // 套装ID
    private final String setId;

    public EquipmentSet(String setId) {
        this.setId = setId;
    }

    /**
     * 套装需要的标签集合（英雄装备中必须同时携带全部标签）
     */
    public abstract Set<ItemTag> getRequiredTags();

    /**
     * 应用套装效果
     */
    public abstract void applySetEffect(Hero hero);

    /**
     * 移除套装效果（必须真正移除 applySetEffect 施加的效果，防止残留）
     */
    public abstract void removeSetEffect(Hero hero);

    /**
     * 获取套装名称
     */
    public String setName() {
        return Messages.get(this, "name");
    }

    /**
     * 获取套装描述
     */
    public String setDescription() {
        return Messages.get(this, "desc");
    }

    /**
     * 获取套装ID
     */
    public String getSetId() {
        return setId;
    }

    /**
     * 检查英雄装备是否满足套装条件
     */
    public boolean checkSetCondition(Hero hero) {
        if (hero == null || hero.belongings == null) return false;
        Set<ItemTag> required = getRequiredTags();
        if (required == null || required.isEmpty()) return false;
        Set<ItemTag> equippedTags = collectEquippedTags(hero);
        for (ItemTag tag : required) {
            if (!equippedTags.contains(tag)) return false;
        }
        return true;
    }

    /**
     * 收集英雄全部装备槽位上物品的标签
     */
    private static Set<ItemTag> collectEquippedTags(Hero hero) {
        Set<ItemTag> tags = EnumSet.noneOf(ItemTag.class);
        collectTags(tags, hero.belongings.weapon);
        collectTags(tags, hero.belongings.weapon2);
        collectTags(tags, hero.belongings.weapon3);
        collectTags(tags, hero.belongings.weapon4);
        collectTags(tags, hero.belongings.secondWep);
        collectTags(tags, hero.belongings.armor);
        collectTags(tags, hero.belongings.artifact);
        collectTags(tags, hero.belongings.misc);
        collectTags(tags, hero.belongings.ring);
        return tags;
    }

    private static void collectTags(Set<ItemTag> set, Item item) {
        if (item != null) set.addAll(item.getAllTags());
    }

    // ==================== 事件驱动检测 ====================

    /**
     * 装备/卸下变化时触发：只检查与变化物品标签相关的套装
     */
    @SubscribeEvent(event = EquipmentChangedEvent.class, priority = 0)
    public static void onEquipmentChanged(EquipmentChangedEvent event) {
        Hero hero = event.getHero();
        Item item = event.getItem();
        if (hero == null || item == null) return;

        // 只检查与变化物品标签相关的套装
        Set<EquipmentSet> checked = null;
        for (ItemTag tag : item.getAllTags()) {
            Set<EquipmentSet> related = tagToSetsMap.get(tag);
            if (related == null) continue;
            if (checked == null) checked = new HashSet<>();
            checked.addAll(related);
        }
        if (checked == null) return;

        for (EquipmentSet set : checked) {
            boolean conditionMet = set.checkSetCondition(hero);
            boolean wasActive = set.activeHeroes.contains(hero);

            // 只有状态改变时才应用/移除效果
            if (conditionMet && !wasActive) {
                set.applySetEffect(hero);
                set.activeHeroes.add(hero);
            } else if (!conditionMet && wasActive) {
                set.removeSetEffect(hero);
                set.activeHeroes.remove(hero);
            }
        }
    }

    // 注册的所有套装
    private static final Set<EquipmentSet> registeredSets = new HashSet<>();

    // 标签到套装的映射表,用于快速查找相关套装
    private static final Map<ItemTag, Set<EquipmentSet>> tagToSetsMap = new HashMap<>();

    // 跟踪每个套装在哪些英雄身上已激活，防止重复应用
    private final Set<Hero> activeHeroes = new HashSet<>();

    /**
     * 注册套装
     */
    public static void registerSet(EquipmentSet set) {
        registeredSets.add(set);
        rebuildTagToSetsMap();
    }

    /**
     * 重建标签到套装的映射表
     */
    private static void rebuildTagToSetsMap() {
        tagToSetsMap.clear();
        for (EquipmentSet set : registeredSets) {
            for (ItemTag tag : set.getRequiredTags()) {
                // 兼容 API 19 的写法，替代 computeIfAbsent
                Set<EquipmentSet> sets = tagToSetsMap.get(tag);
                if (sets == null) {
                    sets = new HashSet<>();
                    tagToSetsMap.put(tag, sets);
                }
                sets.add(set);
            }
        }
    }

    /**
     * 初始化所有套装（由 Dungeon.init() 调用）
     */
    public static void initializeSets() {
        // Dungeon.init() 会在每次新开局、以及 SeedFinder 的搜索循环里被反复调用。
        // 旧实现每次都 new 一个套装实例，registeredSets/tagToSetsMap 只增不减，
        // activeHeroes 还会强引用上一局（或上一次搜索）的 Hero。
        registeredSets.clear();
        tagToSetsMap.clear();
        registerSet(new SwordShieldSet());
    }
}