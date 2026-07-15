package com.shatteredpixel.shatteredpixeldungeon.custom.testmode;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.OptionSlider;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.lang.reflect.Field;
import java.util.ArrayList;

public class StrengthSetting extends TestItem {

    {
        image = ItemSpriteSheet.SEED_STARFLOWER;
    }

    private static final String AC_SET = "set";

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.add(AC_SET);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);
        if (action.equals(AC_SET)) {
            GameScene.show(new SettingsWindow());
        }
    }

    public static class SettingsWindow extends Window {
        private OptionSlider str;
        private OptionSlider level;

        private RenderedTextBlock text;
        private RedButton confirm;
        private RedButton cancel;

        public SettingsWindow() {
            super();
            str = new OptionSlider("Strength","1","30",1,30) {
                @Override
                protected void onChange() {
                    text.text("力量: " + str.getSelectedValue() + "，等级: " + level.getSelectedValue());
                }
            };
            str.setSelectedValue(Dungeon.hero.STR);
            str.setRect(0,0,120,24);
            add(str);

            level = new OptionSlider("Level","1","30",1,30) {
                @Override
                protected void onChange() {
                    text.text("力量: " + str.getSelectedValue() + "，等级: " + level.getSelectedValue());
                }
            };
            level.setSelectedValue(Dungeon.hero.lvl);
            level.setRect(0,str.bottom() + 5,120,24);
            add(level);

            text = PixelScene.renderTextBlock("力量: " + Dungeon.hero.STR + "，等级: " + Dungeon.hero.lvl,8);
            text.setPos((120 - text.width()) / 2,level.bottom() + 5);
            add(text);

            confirm = new RedButton("设置") {
                @Override
                public void onClick() {
                    super.onClick();
                    
                    try {
                        int oldLvl = Dungeon.hero.lvl;
                        int newLvl = level.getSelectedValue();
                        int newStr = str.getSelectedValue();
                        
                        // 使用反射获取私有字段
                        Field attackSkillField = Hero.class.getDeclaredField("attackSkill");
                        Field defenseSkillField = Hero.class.getDeclaredField("defenseSkill");
                        attackSkillField.setAccessible(true);
                        defenseSkillField.setAccessible(true);
                        
                        int oldAttackSkill = attackSkillField.getInt(Dungeon.hero);
                        int oldDefenseSkill = defenseSkillField.getInt(Dungeon.hero);
                        
                        // 设置力量和等级
                        Dungeon.hero.STR = newStr;
                        Dungeon.hero.lvl = newLvl;
                        
                        // 根据等级差值调整 attackSkill 和 defenseSkill
                        int lvlDiff = newLvl - oldLvl;
                        if (lvlDiff != 0) {
                            // 确保属性不会变成负数
                            int newAttackSkill = Math.max(1, oldAttackSkill + lvlDiff);
                            int newDefenseSkill = Math.max(1, oldDefenseSkill + lvlDiff);
                            
                            attackSkillField.setInt(Dungeon.hero, newAttackSkill);
                            defenseSkillField.setInt(Dungeon.hero, newDefenseSkill);
                        }
                        
                        // 更新最大生命值（会自动调整当前HP）
                        Dungeon.hero.updateHT(true);
                        
                        int finalAttackSkill = attackSkillField.getInt(Dungeon.hero);
                        int finalDefenseSkill = defenseSkillField.getInt(Dungeon.hero);
                        
                        GLog.i("设置完成！等级: " + newLvl + ", 力量: " + newStr + 
                               ", 命中: " + finalAttackSkill +
                               ", 闪避: " + finalDefenseSkill);
                    } catch (NoSuchFieldException | IllegalAccessException e) {
                        GLog.w("设置失败：" + e.getMessage());
                        e.printStackTrace();
                    }
                    
                    hide();
                }
            };
            confirm.setRect(0,text.bottom() + 3,59,20);
            add(confirm);

            cancel = new RedButton("取消") {
                @Override
                public void onClick() {
                    super.onClick();
                    hide();
                }
            };
            cancel.setRect(confirm.right() + 2,confirm.top(),59,20);
            add(cancel);

            resize(120, (int) (confirm.bottom() + 2));

        }

    }
}
