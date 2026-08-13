package com.shatteredpixel.shatteredpixeldungeon.hexsystem;

import com.watabou.utils.Bundle;

/**
 * 海克斯强化数据类
 * 存储单个海克斯强化的所有信息
 */
public class HexAugment {

	// 唯一标识符
	public String id;
	// 名称
	public String name;
	// 描述
	public String desc;
	// 图标路径（相对于 assets 目录，当前占位未使用）
	public String icon;
	// 稀有度：common（普通）、rare（稀有）、epic（史诗）
	public String rarity;
	// 权重：用于加权随机抽取，稀有度越高权重越大
	public int weight;

	// ===== 占位效果字段 =====
	// 占位效果：施加的既有 buff 类简单名（如 "Adrenaline"、"Barkskin"）
	public String buff;
	// 占位效果可选参数：护盾量/层数等
	public int amount;
	// 占位效果可选参数：持续时长（秒），仅对 FlavourBuff 生效
	public float duration;

	public HexAugment(String id, String name, String desc, String icon, String rarity) {
		this.id = id;
		this.name = name;
		this.desc = desc;
		this.icon = icon;
		this.rarity = rarity;

		// 根据稀有度设置默认权重
		switch (rarity.toLowerCase()) {
			case "epic":
				this.weight = 1;  // 最低权重，最难抽到
				break;
			case "rare":
				this.weight = 3;  // 中等权重
				break;
			case "common":
			default:
				this.weight = 6;  // 最高权重，最容易抽到
				break;
		}
	}

	// Getter 方法
	public String getId() { return id; }
	public String getName() { return name; }
	public String getDesc() { return desc; }
	public String getIcon() { return icon; }
	public String getRarity() { return rarity; }
	public int getWeight() { return weight; }

	/**
	 * 根据稀有度返回颜色值（RGB）
	 * @return 颜色整数（libGDX 格式：0xRRGGBB）
	 */
	public int getColor() {
		switch (rarity.toLowerCase()) {
			case "epic":
				return 0x9933FF;  // 紫色
			case "rare":
				return 0x3399FF;  // 蓝色
			case "common":
			default:
				return 0xFFFFFF;  // 白色
		}
	}

	/**
	 * 将数据序列化到 Bundle（用于存档）
	 */
	public void writeToBundle(Bundle bundle) {
		bundle.put("id", id);
		bundle.put("name", name);
		bundle.put("desc", desc);
		bundle.put("icon", icon);
		bundle.put("rarity", rarity);
		bundle.put("weight", weight);
		bundle.put("buff", buff);
		bundle.put("amount", amount);
		bundle.put("duration", duration);
	}

	/**
	 * 从 Bundle 恢复数据
	 */
	public static HexAugment readFromBundle(Bundle bundle) {
		String id = bundle.getString("id");
		String name = bundle.getString("name");
		String desc = bundle.getString("desc");
		String icon = bundle.getString("icon");
		String rarity = bundle.getString("rarity");

		HexAugment augment = new HexAugment(id, name, desc, icon, rarity);
		augment.weight = bundle.getInt("weight");
		augment.buff = bundle.getString("buff");
		augment.amount = bundle.getInt("amount");
		augment.duration = bundle.getFloat("duration");
		return augment;
	}

	@Override
	public boolean equals(Object o) {
		return o instanceof HexAugment && ((HexAugment) o).id.equals(id);
	}

	@Override
	public int hashCode() {
		return id.hashCode();
	}

	@Override
	public String toString() {
		return "HexAugment{id='" + id + "', name='" + name + "', rarity='" + rarity + "'}";
	}
}