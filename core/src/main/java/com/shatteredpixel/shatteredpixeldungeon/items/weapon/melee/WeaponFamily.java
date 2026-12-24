package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemTag;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

/**
 * 武器家族 —— 武器类型的"单一真相"。
 *
 * <p>每个近战武器在实例初始化块里声明自己的 family，取代过去手动
 * {@code addTag(ItemTag.SWORD_SYSTEM)} 的做法。家族标签（SWORD_SYSTEM 等）
 * 现在由 {@link MeleeWeapon#checkDerivedTag(ItemTag)} 从本枚举派生：
 * <ul>
 *   <li>逻辑只在一处，不会出现"标签集合写的和 handedType/family 说的不一致"；</li>
 *   <li>旧存档里残留的家族/握持标签会被派生逻辑接管并忽略，读档自愈；</li>
 *   <li>i18n 显示名仍走 ItemTag 的 key，玩家看到的文案不变。</li>
 * </ul>
 */
public enum WeaponFamily {
    NONE(null),
    SWORD(ItemTag.SWORD_SYSTEM),
    DAGGER(ItemTag.DAGGER_SYSTEM),
    AXE(ItemTag.AXE_SYSTEM),
    BLUNT(ItemTag.BLUNT_SYSTEM),
    SPEAR(ItemTag.SPEAR_SYSTEM),
    UNARMED(ItemTag.UNARMED_SYSTEM),
    SHIELD(ItemTag.SHIELD_SYSTEM),
    BOW(ItemTag.BOW_SYSTEM),
    SCYTHE(ItemTag.SCYTHE_SYSTEM),
    SPECIAL(ItemTag.SPECIAL_SYSTEM);

    private final ItemTag tag;

    WeaponFamily(ItemTag tag) {
        this.tag = tag;
    }

    /** 该家族对应的展示标签；NONE 返回 null。 */
    public ItemTag tag() {
        return tag;
    }

    /** 获取家族显示名（走 ItemTag 的 i18n key）。 */
    public String displayName() {
        return tag == null ? "" : Messages.get((Class<?>) null, tag.getI18nKey());
    }
}
