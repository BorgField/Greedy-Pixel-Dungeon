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

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.custom.buffs.GameTracker;
import com.shatteredpixel.shatteredpixeldungeon.custom.dict.HeroStat;
import com.shatteredpixel.shatteredpixeldungeon.custom.messages.M;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ui.Component;

public class WndTreasureGenerated extends Window {

	private static final int WIDTH = 120;
	private static final int HEIGHT = 144;

	public WndTreasureGenerated() {
		super();
		resize(WIDTH, HEIGHT);
		ScrollPane pane = new ScrollPane(new Component());
		Component content = pane.content();
		this.add(pane);
		pane.setRect(0, 0, WIDTH, HEIGHT);

		GameTracker gmt = Dungeon.hero.buff(GameTracker.class);
		if (gmt != null) {
			String allInfo = gmt.itemInfo();
			String[] result = allInfo.split("\n");
			float pos = 2;
			for (String info : result) {
				if (info.contains("dungeon_depth")) {
					pos += 4;
					String depthTextStr = info.replace("dungeon_depth: ", M.L(HeroStat.class, "item_wnd_depth"));
					RenderedTextBlock depthText = PixelScene.renderTextBlock(depthTextStr, 8);
					depthText.maxWidth(WIDTH);
					depthText.hardlight(0xFFFF00);
					content.add(depthText);
					depthText.setPos(0, pos);
					pos += 8;
				} else {
					pos += 1;
					String processedInfo = info
							.replace("MIMIC_HOLD", M.L(HeroStat.class, "item_wnd_mimic"))
							.replace("QUEST_REWARD", M.L(HeroStat.class, "item_wnd_reward"))
							.replace("CURSED", M.L(HeroStat.class, "item_wnd_cursed"));
					RenderedTextBlock itemText = PixelScene.renderTextBlock(processedInfo, 6);
					itemText.maxWidth(WIDTH);
					content.add(itemText);
					itemText.setPos(0, pos);
					pos += 6;
					int lvl = parseLevel(processedInfo);
					if (lvl == 1) {
						itemText.hardlight(0x57FAFF);
					} else if (lvl == 2) {
						itemText.hardlight(0xA000A0);
					} else if (lvl == 3) {
						itemText.hardlight(0xFFB700);
					} else if (lvl >= 4) {
						itemText.hardlight(Pink_COLOR);
					}
				}
			}
			content.setSize(WIDTH, pos + 2);
		}
		pane.scrollTo(0, 0);
	}

	private static int parseLevel(String line) {
		int plus = line.lastIndexOf('+');
		if (plus < 0 || plus == line.length() - 1) {
			return -1;
		}
		int end = plus + 1;
		while (end < line.length() && Character.isDigit(line.charAt(end))) {
			end++;
		}
		if (end == plus + 1) {
			return -1;
		}
		return Integer.parseInt(line.substring(plus + 1, end));
	}
}
