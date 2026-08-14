package com.shatteredpixel.shatteredpixeldungeon.items.tags;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;

/**
 * 词条效果接口
 * 绑定在某个 ItemTag 上，当触发时机到来时被 TagEffectRegistry 调用
 *
 * 实现示例（攻击吸血词条）:
 * <pre>
 * public class VampireAffix implements ItemTagEffect {
 *     public void onTrigger(Item item, Char owner, TagTrigger trigger) {
 *         if (trigger == TagTrigger.ON_EQUIP && owner instanceof Hero) {
 *             Buff.affect((Hero) owner, VampireAffixBuff.class);
 *         }
 *     }
 * }
 * </pre>
 * 注册:
 * <pre>
 * TagEffectRegistry.register(ItemTag.SWORD_SYSTEM, new VampireAffix());
 * </pre>
 */
public interface ItemTagEffect {

    /**
     * 触发词条效果
     *
     * @param item    携带该标签的物品
     * @param owner   相关角色（装备/拾取/丢弃时的英雄；addTag 时可能为 null）
     * @param trigger 触发时机
     */
    void onTrigger(Item item, Char owner, TagTrigger trigger);
}
