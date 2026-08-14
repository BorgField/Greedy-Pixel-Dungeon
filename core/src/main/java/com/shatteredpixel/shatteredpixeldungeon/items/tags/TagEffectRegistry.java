package com.shatteredpixel.shatteredpixeldungeon.items.tags;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemTag;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 词条效果注册表
 * 将 ItemTag 与其上的 ItemTagEffect 绑定，并在触发时机分发调用
 *
 * 这是"根据物品上的词条触发效果"的核心入口：
 * 1. 词条 = 物品上的 ItemTag
 * 2. 效果 = 注册到该标签下的 ItemTagEffect
 * 3. 触发 = Item 在装备/卸下/拾取/丢弃/加标签/去标签时调用本类
 *
 * 除事件式触发外，本类还提供查询式 API（hasEquippedItem/hasEquippedAnyOf），
 * 用于伤害结算等"查询装备状态"场景——查询式无需维护触发状态，
 * 在换武器/换饰品等不经过装备事件的路径下也天然正确。
 */
public class TagEffectRegistry {

    private static final Map<ItemTag, List<ItemTagEffect>> effects = new HashMap<>();

    private TagEffectRegistry() {
    }

    /**
     * 为指定标签注册一个效果
     *
     * @param tag    目标标签
     * @param effect 效果实现
     */
    public static void register(ItemTag tag, ItemTagEffect effect) {
        if (tag == null || effect == null) return;
        effects.computeIfAbsent(tag, k -> new ArrayList<>()).add(effect);
    }

    /**
     * 触发指定标签上的全部效果
     *
     * @param tag     目标标签
     * @param item    携带标签的物品
     * @param owner   相关角色，可为 null
     * @param trigger 触发时机
     */
    public static void trigger(ItemTag tag, Item item, Char owner, TagTrigger trigger) {
        if (tag == null || item == null) return;
        List<ItemTagEffect> list = effects.get(tag);
        if (list == null) return;
        for (ItemTagEffect effect : list) {
            try {
                effect.onTrigger(item, owner, trigger);
            } catch (Exception e) {
                com.watabou.utils.DeviceCompat.log("TagEffectRegistry",
                        "Effect error for tag " + tag + ": " + e.getMessage());
            }
        }
    }

    /**
     * 触发物品上全部标签的效果（用于装备/卸下/拾取/丢弃等整体时机）
     *
     * @param item    物品
     * @param owner   相关角色，可为 null
     * @param trigger 触发时机
     */
    public static void triggerAll(Item item, Char owner, TagTrigger trigger) {
        if (item == null) return;
        for (ItemTag tag : item.getAllTags()) {
            trigger(tag, item, owner, trigger);
        }
    }

    // ==================== 查询式 API ====================

    /**
     * 英雄是否装备了带指定标签的物品
     * 扫描全部装备槽位：主武器1-4、副武器、护甲、神器、饰品、戒指
     *
     * @param hero 英雄
     * @param tag  目标标签
     */
    public static boolean hasEquippedItem(Hero hero, ItemTag tag) {
        if (hero == null || hero.belongings == null || tag == null) return false;
        return hasEquippedAnyOf(hero, tag);
    }

    /**
     * 英雄是否装备了带任一指定标签的物品（多标签时任一匹配即返回 true）
     *
     * @param hero 英雄
     * @param tags 目标标签（可变参数，任意匹配）
     */
    public static boolean hasEquippedAnyOf(Hero hero, ItemTag... tags) {
        if (hero == null || hero.belongings == null || tags == null || tags.length == 0) return false;
        for (Item item : getEquippedItems(hero)) {
            if (item.hasAnyTag(tags)) return true;
        }
        return false;
    }

    /**
     * 英雄装备的全部物品（不含背包）
     */
    public static List<Item> getEquippedItems(Hero hero) {
        List<Item> equipped = new ArrayList<>();
        if (hero == null || hero.belongings == null) return equipped;
        com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings b = hero.belongings;
        addIfNotNull(equipped, b.weapon);
        addIfNotNull(equipped, b.weapon2);
        addIfNotNull(equipped, b.weapon3);
        addIfNotNull(equipped, b.weapon4);
        addIfNotNull(equipped, b.secondWep);
        addIfNotNull(equipped, b.armor);
        addIfNotNull(equipped, b.artifact);
        addIfNotNull(equipped, b.misc);
        addIfNotNull(equipped, b.ring);
        return equipped;
    }

    private static void addIfNotNull(List<Item> list, Item item) {
        if (item != null) list.add(item);
    }
}
