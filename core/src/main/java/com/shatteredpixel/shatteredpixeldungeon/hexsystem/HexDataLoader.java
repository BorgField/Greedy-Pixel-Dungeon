package com.shatteredpixel.shatteredpixeldungeon.hexsystem;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 海克斯数据加载器
 * 负责从 JSON 文件加载海克斯强化数据（仿 DR.java 使用 Gdx.files.internal 跨平台读取资产）
 */
public class HexDataLoader {

	public static final String HEX_DATA_PATH = "hex/hex_data.json";
	public static final String TAG = "HexSystem";

	/**
	 * 加载所有海克斯强化数据
	 */
	public static List<HexAugment> loadHexData() {
		List<HexAugment> hexList = new ArrayList<>();

		try {
			String json;
			if (Gdx.files != null) {
				json = Gdx.files.internal(HEX_DATA_PATH).readString("UTF-8");
			} else {
				// 兜底：类路径读取（桌面/测试环境，Gdx 未初始化时）
				InputStream is = HexDataLoader.class.getClassLoader().getResourceAsStream(HEX_DATA_PATH);
				if (is == null) {
					GLog.w("无法找到海克斯数据文件: " + HEX_DATA_PATH);
					return hexList;
				}
				StringBuilder sb = new StringBuilder();
				try (Reader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
					char[] buf = new char[4096];
					int n;
					while ((n = reader.read(buf)) != -1) {
						sb.append(buf, 0, n);
					}
				}
				json = sb.toString();
			}

			hexList = parseJson(json);
			GLog.i("成功加载 " + hexList.size() + " 个海克斯强化");

		} catch (Exception e) {
			GLog.p("加载海克斯数据失败: " + e.getMessage());
			e.printStackTrace();
		}

		return hexList;
	}

	/**
	 * 使用 org.json 解析 JSON 数组
	 * 期望格式：
	 * [
	 *   {"id": "...", "name": "...", "desc": "...", "icon": "...", "rarity": "...", "buff": "...", "amount": 0, "duration": 0},
	 *   ...
	 * ]
	 */
	public static List<HexAugment> parseJson(String json) {
		List<HexAugment> hexList = new ArrayList<>();

		try {
			JSONArray array = new JSONArray(json);
			for (int i = 0; i < array.length(); i++) {
				HexAugment hex = parseSingleHex(array.getJSONObject(i));
				if (hex != null) {
					hexList.add(hex);
				}
			}

		} catch (Exception e) {
			GLog.w("解析 JSON 失败: " + e.getMessage());
			e.printStackTrace();
		}

		return hexList;
	}

	/**
	 * 从 JSONObject 解析单个海克斯强化
	 */
	public static HexAugment parseSingleHex(JSONObject obj) {
		try {
			String id = obj.optString("id", null);
			String name = obj.optString("name", null);
			if (id == null || name == null) {
				GLog.w("海克斯数据缺少必要字段: " + obj.toString());
				return null;
			}

			HexAugment hex = new HexAugment(
					id,
					name,
					obj.optString("desc", ""),
					obj.optString("icon", ""),
					obj.optString("rarity", "common"));

			// 占位效果字段
			hex.buff = obj.optString("buff", "");
			hex.amount = obj.optInt("amount", 0);
			hex.duration = (float) obj.optDouble("duration", 0);
			return hex;

		} catch (Exception e) {
			GLog.w("解析单个海克斯失败: " + e.getMessage());
			return null;
		}
	}

	/**
	 * 根据稀有度过滤海克斯列表
	 */
	public static List<HexAugment> filterByRarity(List<HexAugment> allHexes, String rarity) {
		List<HexAugment> filtered = new ArrayList<>();
		for (HexAugment hex : allHexes) {
			if (hex.rarity.equalsIgnoreCase(rarity)) {
				filtered.add(hex);
			}
		}
		return filtered;
	}

	/**
	 * 根据 ID 查找海克斯
	 */
	public static HexAugment findById(List<HexAugment> allHexes, String id) {
		for (HexAugment hex : allHexes) {
			if (hex.id.equals(id)) {
				return hex;
			}
		}
		return null;
	}
}