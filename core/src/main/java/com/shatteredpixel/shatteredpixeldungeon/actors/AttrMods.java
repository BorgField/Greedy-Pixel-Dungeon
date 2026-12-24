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

import java.util.ArrayList;
import java.util.List;

/**
 * 属性修正层。
 *
 * 只回答一个问题："此刻这个 Char 的某个属性应该是多少。"
 * 它不持有时长、不持有回合、不存档——时长归 Buff/Item 自己，状态变化时重注册即可。
 *
 * 用法（源对象 = 调用者 this）：
 *   target.mods.add( this, Attr.DMG,   3f );      // 伤害 +3
 *   target.mods.mul( this, Attr.SPEED, 1.5f );    // 移速 ×1.5
 *   target.mods.set( this, Attr.EVA,   0f );      // 闪避固定为 0
 *   target.mods.clear( this );                    // 撤销自己加的全部修正
 *
 * 求值顺序固定为 SET → MUL → ADD，因此 "+3" 与 "×1.5" 的注册先后不影响结果。
 */
public final class AttrMods {

	public enum Kind { ADD, MUL, SET }

	private static final class Entry {
		final Object src;
		final Attr attr;
		final Kind kind;
		float value;

		Entry( Object src, Attr attr, Kind kind, float value ) {
			this.src = src;
			this.attr = attr;
			this.kind = kind;
			this.value = value;
		}
	}

	// 修正条目通常只有个位数，ArrayList 线性扫描比 Map 更快也更可控
	private final List<Entry> entries = new ArrayList<>( 4 );

	private Char owner;

	/** 由 Char 在构造时绑定，外部不要调用。 */
	void bind( Char owner ) {
		this.owner = owner;
	}

	public void add( Object src, Attr attr, float value ) {
		put( src, attr, Kind.ADD, value );
	}

	public void mul( Object src, Attr attr, float value ) {
		put( src, attr, Kind.MUL, value );
	}

	public void set( Object src, Attr attr, float value ) {
		put( src, attr, Kind.SET, value );
	}

	private void put( Object src, Attr attr, Kind kind, float value ) {
		for (Entry e : entries) {
			if (e.src == src && e.attr == attr && e.kind == kind) {
				e.value = value;          // 幂等：同源同类型只保留最新值
				notifyChanged( attr );
				return;
			}
		}
		entries.add( new Entry( src, attr, kind, value ) );
		notifyChanged( attr );
	}

	/** 撤销某个源加的全部修正。源被销毁时必须调用。 */
	public void clear( Object src ) {
		Attr touched = null;
		for (int i = entries.size() - 1; i >= 0; i--) {
			Entry e = entries.get( i );
			if (e.src == src) {
				touched = e.attr;
				entries.remove( i );
			}
		}
		if (touched != null) notifyChanged( touched );
	}

	/** 读档后整体重建时使用；会把受影响属性通知一遍。 */
	public void clearAll() {
		boolean any = !entries.isEmpty();
		entries.clear();
		if (any) {
			for (Attr a : Attr.values()) notifyChanged( a );
		}
	}

	public boolean isEmpty() {
		return entries.isEmpty();
	}

	public int resolve( Attr attr, int base ) {
		return Math.round( apply( attr, base ) );
	}

	public float resolveF( Attr attr, float base ) {
		return apply( attr, base );
	}

	private float apply( Attr attr, float base ) {
		float v = base;
		for (Entry e : entries) if (e.attr == attr && e.kind == Kind.SET) v = e.value;
		for (Entry e : entries) if (e.attr == attr && e.kind == Kind.MUL) v *= e.value;
		for (Entry e : entries) if (e.attr == attr && e.kind == Kind.ADD) v += e.value;
		return attr.clamp( v );
	}

	private void notifyChanged( Attr attr ) {
		if (owner != null) owner.onAttrChanged( attr );
	}
}
