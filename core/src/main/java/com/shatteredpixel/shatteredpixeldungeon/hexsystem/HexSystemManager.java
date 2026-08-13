package com.shatteredpixel.shatteredpixeldungeon.hexsystem;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ShieldBuff;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 海克斯系统管理器（单例）
 * 负责管理海克斯系统的核心逻辑：
 * - 维护全局海克斯池
 * - 加权随机抽取（按稀有度权重）
 * - 管理当前选项与每张卡片的刷新状态
 * - 施加占位效果（应用既有 buff）
 * - 存档/读档
 */
public class HexSystemManager {

	// 存档键名
	public static final String HEX_DATA_KEY = "hexSystemData";
	// 每次最多刷新次数
	public static final int MAX_REFRESHES = 1;
	// 选项数量
	public static final int OPTION_COUNT = 3;

	// 单例实例
	private static HexSystemManager instance;

	// 全局海克斯池（从 JSON 加载）
	private List<HexAugment> hexPool = new ArrayList<>();

	// 当前显示的选项
	private List<HexAugment> currentOptions = new ArrayList<>();

	// 每张卡片是否已刷新（本次抽取中）
	private boolean[] cardRefreshed = new boolean[OPTION_COUNT];

	// 本局已获得的强化 id（用于存档展示/后续逻辑）
	private final List<String> acquiredIds = new ArrayList<>();

	// 监听器（选择窗口）
	private HexSelectedListener listener;

	// 是否已初始化池
	private boolean initialized;

	/**
	 * 获取单例实例
	 */
	public static HexSystemManager getInstance() {
		if (instance == null) {
			instance = new HexSystemManager();
		}
		return instance;
	}

	/**
	 * 重置单例实例（主要用于测试）
	 */
	public static void resetInstance() {
		instance = null;
	}

	private HexSystemManager() {
		initialization();
	}

	/**
	 * 初始化管理器（加载海克斯池）
	 */
	private void initialization() {
		if (initialized) {
			return;
		}

		hexPool = HexDataLoader.loadHexData();

		if (hexPool.isEmpty()) {
			GLog.w("海克斯池为空，请检查数据文件");
		} else {
			GLog.i("海克斯池初始化完成，共 " + hexPool.size() + " 个强化");
		}

		initialized = true;
	}

	/**
	 * 设置回调监听器
	 */
	public void setListener(HexSelectedListener listener) {
		this.listener = listener;
	}

	/**
	 * 获取全局海克斯池
	 */
	public List<HexAugment> getHexPool() {
		return hexPool;
	}

	/**
	 * 本局已获得的强化 id
	 */
	public List<String> getAcquiredIds() {
		return acquiredIds;
	}

	/**
	 * 获取当前选项（若无则先抽取）
	 */
	public List<HexAugment> getCurrentOptions() {
		if (currentOptions.isEmpty()) {
			generateNewOptions();
		}
		return currentOptions;
	}

	/**
	 * 抽取一组新的选项（加权随机、不重复）
	 */
	public void generateNewOptions() {
		currentOptions = rollOptions(OPTION_COUNT);
		cardRefreshed = new boolean[OPTION_COUNT];
	}

	/**
	 * 抽取指定数量的不重复强化
	 */
	private List<HexAugment> rollOptions(int count) {
		List<HexAugment> result = new ArrayList<>();
		for (int i = 0; i < count; i++) {
			HexAugment pick = weightedRandomPick(result);
			if (pick == null) {
				break;
			}
			result.add(pick);
		}
		return result;
	}

	/**
	 * 从池中随机抽取单个强化（排除给定列表）
	 */
	public HexAugment rollSingleHex() {
		return weightedRandomPick(currentOptions);
	}

	/**
	 * 加权随机抽取（保证不与 exclude 中重复）
	 * @param exclude 排除列表
	 * @return 抽中的强化，池空返回 null
	 */
	private HexAugment weightedRandomPick(List<HexAugment> exclude) {
		if (hexPool.isEmpty()) {
			return null;
		}

		List<HexAugment> weightPool = new ArrayList<>();
		Set<String> excludedIds = new HashSet<>();
		if (exclude != null) {
			for (HexAugment hex : exclude) {
				excludedIds.add(hex.id);
			}
		}

		for (HexAugment hex : hexPool) {
			if (excludedIds.contains(hex.id)) {
				continue;
			}
			for (int i = 0; i < hex.weight; i++) {
				weightPool.add(hex);
			}
		}

		if (weightPool.isEmpty()) {
			return null;
		}

		return weightPool.get(Random.Int(weightPool.size()));
	}

	/**
	 * 刷新指定位置的卡片（消耗该卡片刷新次数）
	 * @param index 卡片位置 0-2
	 * @return 替换后的强化；若不可刷新返回 null
	 */
	public HexAugment refreshCard(int index) {
		if (index < 0 || index >= OPTION_COUNT) {
			return null;
		}
		if (cardRefreshed[index]) {
			return null;
		}
		cardRefreshed[index] = true;

		HexAugment newHex = weightedRandomPick(currentOptions);
		if (newHex != null) {
			currentOptions.set(index, newHex);
			if (listener != null) {
				listener.onHexRefreshed(index, newHex);
			}
		}
		return newHex;
	}

	/**
	 * 卡片是否已刷新
	 */
	public boolean isCardRefreshed(int index) {
		return index >= 0 && index < cardRefreshed.length && cardRefreshed[index];
	}

	/**
	 * 应用选中的海克斯强化
	 * @return 是否成功应用
	 */
	public boolean applySelected(HexAugment augment) {
		if (augment == null) {
			GLog.w("尝试应用空的海克斯强化");
			return false;
		}

		if (Dungeon.hero == null) {
			GLog.w("当前无英雄，无法应用海克斯强化");
			return false;
		}

		applyEffect(Dungeon.hero, augment);

		if (!acquiredIds.contains(augment.id)) {
			acquiredIds.add(augment.id);
		}

		// 本组选项用尽，清空以便下次重新抽取
		currentOptions = new ArrayList<>();

		if (listener != null) {
			listener.onHexSelected(augment);
		}

		GLog.i("应用海克斯强化: " + augment.name);
		return true;
	}

	/**
	 * 施加占位效果：为目标施加 JSON 中声明的既有 buff
	 */
	public static void applyEffect(Char target, HexAugment augment) {
		if (target == null || augment == null || augment.buff == null || augment.buff.isEmpty()) {
			return;
		}

		Class<?> clazz = Reflection.forName("com.shatteredpixel.shatteredpixeldungeon.actors.buffs." + augment.buff);
		if (clazz == null || !Buff.class.isAssignableFrom(clazz)) {
			GLog.w("未找到占位 buff 类: " + augment.buff);
			return;
		}

		// FlavourBuff 需要时长参数
		if (FlavourBuff.class.isAssignableFrom(clazz)) {
			@SuppressWarnings("unchecked")
			Class<? extends FlavourBuff> flavour = (Class<? extends FlavourBuff>) clazz;
			float duration = augment.duration > 0 ? augment.duration : 30f;
			Buff.append(target, flavour, duration);
		}
		// ShieldBuff（护盾类）需要护盾量
		else if (ShieldBuff.class.isAssignableFrom(clazz)) {
			@SuppressWarnings("unchecked")
			Class<? extends ShieldBuff> shield = (Class<? extends ShieldBuff>) clazz;
			int amount = augment.amount > 0 ? augment.amount : 10;
			ShieldBuff sb = Buff.append(target, shield);
			sb.setShield(amount);
		}
		// Barkskin 需要等级与时长
		else if (Barkskin.class.isAssignableFrom(clazz)) {
			int level = augment.amount > 0 ? augment.amount : 5;
			int time = augment.duration > 0 ? (int) augment.duration : 30;
			Buff.append(target, Barkskin.class).set(level, time);
		}
		// 其余直接施加
		else {
			@SuppressWarnings("unchecked")
			Class<? extends Buff> buff = (Class<? extends Buff>) clazz;
			Buff.append(target, buff);
		}
	}

	/**
	 * 保存状态到 Bundle（用于存档）
	 */
	public void saveToBundle(Bundle bundle) {
		Bundle data = new Bundle();

		// 当前选项
		if (!currentOptions.isEmpty()) {
			String[] ids = new String[currentOptions.size()];
			for (int i = 0; i < ids.length; i++) {
				ids[i] = currentOptions.get(i).id;
			}
			data.put("options", ids);
		}

		// 刷新状态
		data.put("refreshed", cardRefreshed);

		// 已获得强化
		data.put("acquired", acquiredIds.toArray(new String[0]));

		bundle.put(HEX_DATA_KEY, data);
		GLog.i("海克斯状态已保存");
	}

	/**
	 * 从 Bundle 恢复状态
	 */
	public void restoreFromBundle(Bundle bundle) {
		if (bundle == null || !bundle.contains(HEX_DATA_KEY)) {
			reset();
			return;
		}

		Bundle data = bundle.getBundle(HEX_DATA_KEY);

		// 恢复当前选项
		currentOptions = new ArrayList<>();
		String[] ids = data.getStringArray("options");
		if (ids != null) {
			for (String id : ids) {
				HexAugment hex = HexDataLoader.findById(hexPool, id);
				if (hex != null) {
					currentOptions.add(hex);
				}
			}
		}

		// 恢复刷新状态
		boolean[] refreshed = data.getBooleanArray("refreshed");
		cardRefreshed = new boolean[OPTION_COUNT];
		if (refreshed != null) {
			for (int i = 0; i < Math.min(refreshed.length, cardRefreshed.length); i++) {
				cardRefreshed[i] = refreshed[i];
			}
		}

		// 恢复已获得强化
		acquiredIds.clear();
		String[] acquired = data.getStringArray("acquired");
		if (acquired != null) {
			for (String id : acquired) {
				acquiredIds.add(id);
			}
		}

		GLog.i("海克斯状态已恢复");
	}

	/**
	 * 重置管理器（新游戏时调用）
	 */
	public void reset() {
		currentOptions = new ArrayList<>();
		cardRefreshed = new boolean[OPTION_COUNT];
		acquiredIds.clear();
		listener = null;
		GLog.i("海克斯管理器已重置");
	}
}