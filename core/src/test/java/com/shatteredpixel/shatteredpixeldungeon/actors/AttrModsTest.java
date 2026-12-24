package com.shatteredpixel.shatteredpixeldungeon.actors;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * 纯逻辑测试：AttrMods 不触碰 Gdx / 场景 / 存档，可直接在无显示环境跑。
 * 运行：gradlew :core:test --tests "*AttrModsTest"
 */
public class AttrModsTest {

	@Test
	public void noModifiers_returnsBaseAndClamps() {
		AttrMods mods = new AttrMods();

		assertTrue(mods.isEmpty());
		assertEquals(7, mods.resolve(Attr.DMG, 7));
		assertEquals(7f, mods.resolveF(Attr.ATK, 7f), 0f);

		// 下限：HP 不得低于 1，SPEED 不得低于 0.1
		assertEquals(1f, mods.resolveF(Attr.HP, -50f), 0f);
		assertEquals(0.1f, mods.resolveF(Attr.SPEED, 0f), 0f);
		// 中性值不会主动生效
		assertEquals(0f, mods.resolveF(Attr.DMG, 0f), 0f);
	}

	@Test
	public void orderIsFixed_setThenMulThenAdd() {
		AttrMods mods = new AttrMods();
		Object src = new Object();

		mods.add(src, Attr.DMG, 3f);
		mods.mul(src, Attr.DMG, 2f);
		mods.set(src, Attr.DMG, 10f);

		// 10 * 2 + 3 = 23，与注册顺序无关
		assertEquals(23, mods.resolve(Attr.DMG, 5));

		AttrMods reversed = new AttrMods();
		reversed.set(src, Attr.DMG, 10f);
		reversed.mul(src, Attr.DMG, 2f);
		reversed.add(src, Attr.DMG, 3f);
		assertEquals(23, reversed.resolve(Attr.DMG, 5));
	}

	@Test
	public void sameSourceSameKind_isIdempotent() {
		AttrMods mods = new AttrMods();
		Object src = new Object();

		mods.add(src, Attr.ATK, 2f);
		mods.add(src, Attr.ATK, 5f);

		// 同源同类型只保留最新值，不会累加成 7
		assertEquals(5f, mods.resolveF(Attr.ATK, 0f), 0f);

		// 不同源才累加
		mods.add(new Object(), Attr.ATK, 2f);
		assertEquals(7f, mods.resolveF(Attr.ATK, 0f), 0f);
	}

	@Test
	public void clearOnlyRemovesGivenSource() {
		AttrMods mods = new AttrMods();
		Object a = new Object();
		Object b = new Object();

		mods.add(a, Attr.DEF, 2f);
		mods.add(a, Attr.DR, 1f);
		mods.mul(b, Attr.DEF, 2f);

		mods.clear(a);

		assertEquals(0f, mods.resolveF(Attr.DR, 0f), 0f);
		// b 的 ×2 仍在
		assertEquals(10f, mods.resolveF(Attr.DEF, 5f), 0f);
		assertFalse(mods.isEmpty());

		mods.clear(b);
		assertTrue(mods.isEmpty());
		assertEquals(5f, mods.resolveF(Attr.DEF, 5f), 1e-6f);
	}

	@Test
	public void clearAllResetsToBase() {
		AttrMods mods = new AttrMods();
		mods.add(new Object(), Attr.STR, 4f);
		mods.mul(new Object(), Attr.ACC, 0.5f);

		mods.clearAll();

		assertTrue(mods.isEmpty());
		assertEquals(3f, mods.resolveF(Attr.STR, 3f), 1e-6f);
		assertEquals(1f, mods.resolveF(Attr.ACC, 1f), 1e-6f);
	}

	@Test
	public void resolveRoundsToNearestInt() {
		AttrMods mods = new AttrMods();
		Object src = new Object();
		mods.mul(src, Attr.DMG, 1.5f);

		assertEquals(6, mods.resolve(Attr.DMG, 4)); // 6.0

		mods.mul(src, Attr.DMG, 1.3f); // 4 * 1.3 = 5.2（同源同类型覆盖为 1.3）
		assertEquals(5, mods.resolve(Attr.DMG, 4));
	}
}
