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
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

/**
 * 套装系统基类
 *
 * 设计说明：
 * - 套装条件基于物品标签（ItemTag）：getRequiredTags() 返回套装需要的全部标签，
 *   英雄装备中物品携带全部所需标签即视为满足条件
 * - 触发方式为事件驱动：装备/卸下物品时发出的 {@link EquipmentChangedEvent}
 *   驱动检测，不再需要在物品流程中硬编码调用
 * - 激活状态记在 {@code Hero.activeSets} 上并随存档持久化；
 *   读档后调用一次 {@link #refresh(Hero, boolean)} 即可自愈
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
 *         // 必须使用"专属"的 Buff/效果，回收时才能只撤销自己这一份
 *         Buff.prolong(hero, SwordShieldSetBuff.class, 20f);
 *     }
 *
 *     public void removeSetEffect(Hero hero) {
 *         Buff.detach(hero, SwordShieldSetBuff.class);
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
     * 装备/卸下变化时触发：对所有已注册套装做一次对账。
     * 套装数量很少（目前 1 个），全量对账比"按标签筛选"更不容易漏判。
     */
    @SubscribeEvent(event = EquipmentChangedEvent.class, priority = 0)
    public static void onEquipmentChanged(EquipmentChangedEvent event) {
        refresh(event.getHero(), false);
    }

    /**
     * 重新对账所有套装状态。
     *
     * <p>状态以 {@code Hero.activeSets} 为准（随存档持久化），所以读档后调用一次即可：
     * 如果存档里已经激活且装备仍满足条件，这里什么都不会做（Buff 已从存档恢复）；
     * 如果装备变了或旧存档没有记录，则补齐/移除差额。
     *
     * @param silent 读档重算时为 true：需要补效果时不输出"套装激活"提示
     */
    public static void refresh(Hero hero, boolean silent) {
        if (hero == null || hero.belongings == null) return;

        // 读档路径不会走 Dungeon.init()，这里做一次惰性初始化，
        // 保证"继续游戏"时套装系统也是可用的。
        if (registeredSets.isEmpty()) {
            initializeSets();
        }

        for (EquipmentSet set : registeredSets) {
            boolean conditionMet = set.checkSetCondition(hero);
            boolean wasActive = hero.activeSets.contains(set.getSetId());

            // 只有状态改变时才应用/移除效果
            if (conditionMet && !wasActive) {
                set.applySetEffect(hero);
                hero.activeSets.add(set.getSetId());
                if (!silent) {
                    GLog.p(Messages.get(set, "activated", set.setName()));
                }
            } else if (!conditionMet && wasActive) {
                set.removeSetEffect(hero);
                hero.activeSets.remove(set.getSetId());
            }
        }
    }

    // 注册的所有套装
    private static final Set<EquipmentSet> registeredSets = new HashSet<>();

    /**
     * 注册套装
     */
    public static void registerSet(EquipmentSet set) {
        registeredSets.add(set);
    }

    /**
     * 初始化所有套装（由 Dungeon.init() 调用）
     */
    public static void initializeSets() {
        // Dungeon.init() 会在每次新开局、以及 SeedFinder 的搜索循环里被反复调用，
        // 这里先清空，避免重复注册。
        registeredSets.clear();
        registerSet(new SwordShieldSet());
    }
}
