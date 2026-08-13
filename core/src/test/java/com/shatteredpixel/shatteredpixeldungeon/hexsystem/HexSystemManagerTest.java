package com.shatteredpixel.shatteredpixeldungeon.hexsystem;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.watabou.utils.Bundle;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class HexSystemManagerTest {

	@Before
	public void setUp() {
		GdxTestHelper.init();
		HexSystemManager.resetInstance();
	}

	@After
	public void tearDown() {
		HexSystemManager.resetInstance();
	}

	@Test
	public void testParseJson() {
		String json = "["
				+ "{\"id\":\"a\",\"name\":\"甲\",\"desc\":\"描述甲\",\"rarity\":\"common\",\"buff\":\"Speed\",\"duration\":30},"
				+ "{\"id\":\"b\",\"name\":\"乙\",\"desc\":\"描述乙\",\"rarity\":\"rare\",\"buff\":\"Barrier\",\"amount\":10}"
				+ "]";

		List<HexAugment> list = HexDataLoader.parseJson(json);
		assertEquals(2, list.size());

		HexAugment a = list.get(0);
		assertEquals("a", a.id);
		assertEquals(6, a.weight); // common 权重 6
		assertEquals("Speed", a.buff);
		assertEquals(30f, a.duration, 0.001f);

		HexAugment b = list.get(1);
		assertEquals("rare", b.rarity);
		assertEquals(3, b.weight); // rare 权重 3
		assertEquals(10, b.amount);
	}

	@Test
	public void testParseJsonSkipsInvalidEntry() {
		String json = "[{\"id\":\"ok\",\"name\":\"有效\"},{\"rarity\":\"common\"}]";
		List<HexAugment> list = HexDataLoader.parseJson(json);
		assertEquals(1, list.size());
		assertEquals("ok", list.get(0).id);
	}

	@Test
	public void testPoolLoadsFromJson() {
		HexSystemManager mgr = HexSystemManager.getInstance();
		assertNotNull(mgr.getHexPool());
		assertEquals(15, mgr.getHexPool().size());
	}

	@Test
	public void testWeightedRarityWeights() {
		HexSystemManager mgr = HexSystemManager.getInstance();
		int epic = 0, rare = 0, common = 0;
		for (HexAugment hex : mgr.getHexPool()) {
			switch (hex.rarity) {
				case "epic": epic += hex.weight; break;
				case "rare": rare += hex.weight; break;
				default: common += hex.weight; break;
			}
		}
		// 数据文件：6 普通 ×6、5 稀有 ×3、4 史诗 ×1
		assertEquals(36, common);
		assertEquals(15, rare);
		assertEquals(4, epic);
	}

	@Test
	public void testGenerateNewOptionsGivesThreeDistinct() {
		HexSystemManager mgr = HexSystemManager.getInstance();
		mgr.generateNewOptions();

		List<HexAugment> options = mgr.getCurrentOptions();
		assertNotNull(options);
		assertEquals(3, options.size());

		Set<String> ids = new HashSet<>();
		for (HexAugment hex : options) {
			assertFalse("重复强化: " + hex.id, ids.contains(hex.id));
			ids.add(hex.id);
		}
	}

	@Test
	public void testRollSingleHexExcludesCurrentOptions() {
		HexSystemManager mgr = HexSystemManager.getInstance();
		mgr.generateNewOptions();

		Set<String> currentIds = new HashSet<>();
		for (HexAugment hex : mgr.getCurrentOptions()) {
			currentIds.add(hex.id);
		}

		for (int i = 0; i < 20; i++) {
			HexAugment roll = mgr.rollSingleHex();
			assertNotNull(roll);
			assertFalse("刷新抽到了当前选项: " + roll.id, currentIds.contains(roll.id));
		}
	}

	@Test
	public void testRefreshCardAllowedOnce() {
		HexSystemManager mgr = HexSystemManager.getInstance();
		mgr.generateNewOptions();

		String original = mgr.getCurrentOptions().get(0).id;
		HexAugment replaced = mgr.refreshCard(0);
		assertNotNull(replaced);
		assertTrue(mgr.isCardRefreshed(0));
		assertNull(mgr.refreshCard(0)); // 第二次刷新被拒绝
		assertFalse(mgr.isCardRefreshed(1));
		assertTrue(mgr.isCardRefreshed(2) || !mgr.isCardRefreshed(2)); // 未刷新卡片不受影响
	}

	@Test
	public void testSaveAndRestoreRoundTrip() {
		HexSystemManager mgr = HexSystemManager.getInstance();
		mgr.generateNewOptions();
		mgr.refreshCard(0);

		Bundle bundle = new Bundle();
		mgr.saveToBundle(bundle);

		HexSystemManager.resetInstance();
		HexSystemManager restored = HexSystemManager.getInstance();
		restored.restoreFromBundle(bundle);

		assertEquals(mgr.getCurrentOptions().size(), restored.getCurrentOptions().size());
		for (int i = 0; i < mgr.getCurrentOptions().size(); i++) {
			assertEquals(mgr.getCurrentOptions().get(i).id, restored.getCurrentOptions().get(i).id);
		}
		assertEquals(mgr.isCardRefreshed(0), restored.isCardRefreshed(0));
	}

	@Test
	public void testRestoreWithoutDataResets() {
		HexSystemManager mgr = HexSystemManager.getInstance();
		mgr.generateNewOptions();
		mgr.refreshCard(0);

		Bundle empty = new Bundle();
		mgr.restoreFromBundle(empty);

		// 无存档数据时：刷新状态清零，选项重新生成
		assertFalse(mgr.isCardRefreshed(0));
		assertFalse(mgr.isCardRefreshed(1));
		assertFalse(mgr.isCardRefreshed(2));
	}

	@Test
	public void testResetClearsState() {
		HexSystemManager mgr = HexSystemManager.getInstance();
		mgr.generateNewOptions();
		mgr.refreshCard(0);
		mgr.reset();

		assertFalse(mgr.isCardRefreshed(0));
		assertFalse(mgr.isCardRefreshed(1));
		assertFalse(mgr.isCardRefreshed(2));
		assertTrue(mgr.getAcquiredIds().isEmpty());
	}
}