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

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;



/**
 * 双持武器状态追踪器
 * 
 * 功能：
 * - 在每个回合结束时自动刷新所有 DUAL_PURPOSE 武器的状态
 * - 确保两用武器根据当前装备情况正确显示为单手或双手模式
 * 
 * 这是一个隐藏的管理型 Buff，玩家不可见
 */
public class DualWieldTracker extends Buff {
	
	@Override
	public boolean act() {
		// 这个 buff 主要通过事件驱动，act 只用于保持活跃
		spend(TICK);
		return true;
	}
	
	// 说明：两用武器（DUAL_PURPOSE）的"双手/双持"状态由
	// MeleeWeapon.isDualTwoHanded() 按当前装备实时计算，不需要每回合刷新。
	// 旧实现在回合结束时遍历 4 个槽位、调用 isDualTwoHanded() 却丢弃返回值，
	// 属于纯空转（每回合一次无效扫描），已移除。
	// 本类保留仅为兼容旧存档中的 Buff 记录（Bundle 按类名还原）。
	
	/**
	 * 确保追踪器已激活
	 * 如果还没有激活，则创建一个新的追踪器
	 */
	public static void ensureActive(Hero hero) {
		if (hero.buff(DualWieldTracker.class) == null) {
			Buff.affect(hero, DualWieldTracker.class);
		}
	}
}
