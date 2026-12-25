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

package com.shatteredpixel.shatteredpixeldungeon.actors;

/**
 * 可修正属性表。
 *
 * min    ：所有来源组合后的下限，防止除零、负值、瞬间秒杀
 * neutral：无修正时的中性值。乘算类（ACC/EVA/SPEED/EXP）为 1，加算类为 0
 */
public enum Attr {

	HP   ( 1f,   0f ),
	STR  ( 1f,   0f ),
	ATK  ( 0f,   0f ),
	DEF  ( 0f,   0f ),
	ACC  ( 0f,   1f ),
	EVA  ( 0f,   1f ),
	DMG  ( 0f,   0f ),
	DR   ( 0f,   0f ),
	SPEED( 0.1f, 1f ),
	EXP  ( 0f,   1f ),

	// 元素伤害与元素防御。元素伤害是固定值加算，元素防御参与对应元素段的防御骰。
	FIRE_DAMAGE    ( 0f, 0f ),
	FIRE_DEFENSE   ( 0f, 0f ),
	ICE_DAMAGE     ( 0f, 0f ),
	ICE_DEFENSE    ( 0f, 0f ),
	POISON_DAMAGE  ( 0f, 0f ),
	POISON_DEFENSE ( 0f, 0f ),
	ACID_DAMAGE    ( 0f, 0f ),
	ACID_DEFENSE   ( 0f, 0f ),
	ELECTRIC_DAMAGE  ( 0f, 0f ),
	ELECTRIC_DEFENSE ( 0f, 0f ),
	MAGIC_DAMAGE   ( 0f, 0f ),
	MAGIC_DEFENSE  ( 0f, 0f ),

	// 伤害与暴击相关的全局倍率属性。
	DAMAGE_MULTIPLIER       ( 0f, 1f ),
	DAMAGE_TAKEN_MULTIPLIER ( 0f, 1f ),
	CRITICAL_CHANCE         ( 0f, 0f ),
	CRITICAL_MULTIPLIER     ( 0f, 1.5f );

	private final float min;
	private final float neutral;

	Attr( float min, float neutral ) {
		this.min = min;
		this.neutral = neutral;
	}

	public float clamp( float v ) {
		return v < min ? min : v;
	}

	public float neutral() {
		return neutral;
	}
}
