/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * 物品标签枚举 —— 只用于"静态分类"，不承载运行时效果。
 *
 * 设计约束：
 * - 标签是物品的静态特性（武器家族 / 大类 / 握持），由各物品在 initTags() 时声明；
 * - 运行时效果（词条）不挂在标签上，而是挂在物品实例的词条数据上（见后续的 Affix 模型），
 *   避免"同一种武器共享同一套效果"的问题；
 * - 握持标签（ONEHAND/TWOHAND/DUALHAND/OFFHAND）由 MeleeWeapon.handedType 派生，
 *   家族标签（SWORD_SYSTEM 等）由 MeleeWeapon.family 派生，两者都通过
 *   Item.checkDerivedTag 统一提供，不要手动 addTag。
 *
 * 使用示例:
 * - item.hasTag(ItemTag.SWORD_SYSTEM)       // 检查是否有标签
 * - item.addTag(ItemTag.WEAPON_SYSTEM)      // 添加标签
 * - item.removeTag(ItemTag.WEAPON_SYSTEM)   // 移除标签
 *
 * 注意：i18n key 统一为 "items.tag.<name小写>"（见 items_zh.properties），
 * 新增标签时必须同步补充对应翻译，否则会回退到 items.tag.default。
 */
public enum ItemTag {

	// ==================== 武器类型标签 ====================
	SWORD_SYSTEM("items.tag.sword_system"),
	DAGGER_SYSTEM("items.tag.dagger_system"),
	AXE_SYSTEM("items.tag.axe_system"),
	BLUNT_SYSTEM("items.tag.blunt_system"),
	SPEAR_SYSTEM("items.tag.spear_system"),
	UNARMED_SYSTEM("items.tag.unarmed_system"),
	SHIELD_SYSTEM("items.tag.shield_system"),
	BOW_SYSTEM("items.tag.bow_system"),
	SCYTHE_SYSTEM("items.tag.scythe_system"),
	SPECIAL_SYSTEM("items.tag.special_system"),

	// ==================== 物品大类标签 ====================
	WEAPON_SYSTEM("items.tag.weapon_system"),
	WANDS_SYSTEM("items.tag.wands_system"),

	// ==================== 武器握持标签（由 MeleeWeapon.handedType 派生，勿手动 addTag） ====================
	ONEHAND("items.tag.onehand"),
	TWOHAND("items.tag.twohand"),
	DUALHAND("items.tag.dualhand"),
	OFFHAND("items.tag.offhand"),

	// ==================== 隐藏标签 (内部逻辑用) ====================
	MELEE("items.tag.melee", false),
	MAGIC("items.tag.magic", false);

	// ==================== 字段 ====================
	private final String i18nKey;    // 国际化键值（完整 key，含 "items." 前缀）
	private final boolean visible;   // 是否对玩家可见

	// ==================== 构造函数 ====================
	ItemTag(String i18nKey) {
		this(i18nKey, true);
	}

	ItemTag(String i18nKey, boolean visible) {
		this.i18nKey = i18nKey;
		this.visible = visible;
	}

	// ==================== 方法 ====================

	/**
	 * 获取显示名称(自动根据当前语言环境返回翻译)
	 */
	public String getDisplayName() {
		return Messages.get((Class<?>)null, i18nKey);
	}

	/**
	 * 获取国际化键值（完整 key，如 "items.tag.sword_system"）
	 */
	public String getI18nKey() {
		return i18nKey;
	}

	/**
	 * 是否对玩家可见
	 */
	public boolean isVisible() {
		return visible;
	}

	// ==================== 握持标签集合 ====================

	/**
	 * 全部握持标签。
	 * 握持信息只应来源于 MeleeWeapon.handedType，
	 * 这些标签由 MeleeWeapon 的查询方法动态派生，各武器类不应手动 addTag。
	 */
	public static final Set<ItemTag> HAND_TAGS = Collections.unmodifiableSet(
			EnumSet.of(ONEHAND, TWOHAND, DUALHAND, OFFHAND));
}
