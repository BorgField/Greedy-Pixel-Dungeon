package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.hexsystem.HexAugment;
import com.shatteredpixel.shatteredpixeldungeon.hexsystem.HexSelectedListener;
import com.shatteredpixel.shatteredpixeldungeon.hexsystem.HexSystemManager;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;

import java.util.List;

/**
 * 海克斯选择窗口
 * 基于 HextechWindow 的三面板并列布局（每张卡片一个面板），每个面板可独立刷新一次。
 */
public class HexChoiceWindow extends HextechWindow implements HexSelectedListener {

	private static final int PAD = 3;

	public HexChoiceWindow() {
		super(3);
		HexSystemManager mgr = HexSystemManager.getInstance();
		mgr.setListener(this);
	}

	@Override
	protected void createContent() {
		for (int i = 0; i < panels.length; i++) {
			buildPanelContent(i);
		}
	}

	// --------------- 面板内容构建 ---------------

	private void buildPanelContent(int index) {
		TechPanel panel = getPanel(index);
		HexSystemManager mgr = HexSystemManager.getInstance();
		List<HexAugment> opts = mgr.getCurrentOptions();
		HexAugment hex = (opts != null && index < opts.size()) ? opts.get(index) : null;

		float cw = panel.width() - 4;
		float ch = panel.height() - 4;

		// 名称（按稀有度配色）
		String name = hex != null ? hex.name : "（空）";
		RenderedTextBlock nameBlock = PixelScene.renderTextBlock(name, 8);
		nameBlock.hardlight(hex != null ? hex.getColor() : 0x666666);
		nameBlock.setPos((panel.width() - nameBlock.width()) / 2 - 2, PAD);
		panel.content().add(nameBlock);

		// 稀有度标签
		RenderedTextBlock rarityBlock = PixelScene.renderTextBlock(rarityTag(hex != null ? hex.rarity : ""), 6);
		rarityBlock.hardlight(hex != null ? hex.getColor() : 0x444444);
		rarityBlock.setPos((panel.width() - rarityBlock.width()) / 2 - 2, PAD + 10);
		panel.content().add(rarityBlock);

		// 描述
		RenderedTextBlock descBlock = PixelScene.renderTextBlock(hex != null ? hex.desc : "", 6);
		descBlock.hardlight(0xBBBBBB);
		descBlock.maxWidth((int) (cw - PAD * 2));
		descBlock.setPos((panel.width() - descBlock.width()) / 2 - 2, PAD + 20);
		panel.content().add(descBlock);

		// 选择按钮
		final HexAugment finalHex = hex;
		RedButton selectBtn = new RedButton("选择", 8) {
			@Override
			protected void onClick() {
				if (finalHex != null) {
					HexSystemManager.getInstance().applySelected(finalHex);
				}
			}
		};
		selectBtn.setRect(cw/2 - 20 , ch - 18, 28, 12);
		panel.content().add(selectBtn);

		// 刷新按钮（每张卡片本次仅可用一次）
		final int idx = index;
		IconButton refreshBtn = new IconButton(Icons.get(Icons.REPEAT)) {
			@Override
			protected void onClick() {
				refreshPanel(idx);
			}
		};
		refreshBtn.enable(!mgr.isCardRefreshed(index));
		refreshBtn.setRect(cw/2 + 7, ch - 20, 16, 16);
		panel.content().add(refreshBtn);
	}

	// --------------- 刷新逻辑 ---------------

	private void refreshPanel(int index) {
		HexSystemManager mgr = HexSystemManager.getInstance();
		if (mgr.isCardRefreshed(index)) {
			return;
		}

		HexAugment newHex = mgr.refreshCard(index);
		if (newHex == null) {
			return;
		}

		// 重建该面板内容
		getPanel(index).resetContent();
		buildPanelContent(index);
	}

	// --------------- 辅助方法 ---------------

	private String rarityTag(String rarity) {
		if (rarity == null) return "";
		switch (rarity.toLowerCase()) {
			case "epic":   return "[ 史诗 ]";
			case "rare":   return "[ 稀有 ]";
			case "common": return "[ 普通 ]";
			default:       return "[" + rarity + "]";
		}
	}

	// --------------- HexSelectedListener 回调 ---------------

	@Override
	public void onHexSelected(HexAugment augment) {
		GameScene.show(new WndMessage("已获得海克斯强化：" + augment.name));
		hide();
	}

	@Override
	public void onHexRefreshed(int index, HexAugment newHex) {
		// 面板已就地刷新，无需额外处理
	}

	@Override
	public void destroy() {
		if (HexSystemManager.getInstance().getHexPool() != null) {
			HexSystemManager.getInstance().setListener(null);
		}
		super.destroy();
	}

	// --------------- 静态入口 ---------------

	public static void show() {
		GameScene.show(new HexChoiceWindow());
	}
}