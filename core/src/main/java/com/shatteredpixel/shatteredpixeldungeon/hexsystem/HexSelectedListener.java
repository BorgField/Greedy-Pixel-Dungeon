package com.shatteredpixel.shatteredpixeldungeon.hexsystem;

/**
 * 海克斯选择回调接口
 * 当玩家选择了一个海克斯强化时，游戏层需要实现此接口来处理实际应用逻辑
 */
public interface HexSelectedListener {

	/**
	 * 当玩家选择了一个海克斯强化时调用
	 * @param augment 被选择的海克斯强化
	 */
	void onHexSelected(HexAugment augment);

	/**
	 * 当刷新功能被使用时调用
	 * @param index 被刷新的卡片位置
	 * @param newHex 刷新后的新强化
	 */
	default void onHexRefreshed(int index, HexAugment newHex) {
		// 默认不做任何操作
	}
}