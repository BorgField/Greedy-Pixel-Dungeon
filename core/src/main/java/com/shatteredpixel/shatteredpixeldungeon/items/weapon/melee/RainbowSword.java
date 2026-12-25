package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Attr;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageSegment;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageType;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemTag;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

import java.util.ArrayList;

/** 测试模式用的多元素武器。普通攻击和虹射线共用显式伤害段管线。 */
public class RainbowSword extends MeleeWeapon {

    public static final String AC_RAINBOW_RAY = "RAINBOW_RAY";
    public static final String AC_PRISM = "PRISM";
    private static final String KEY_TYPE = "current_damage_type";

    /** 棱镜可选择的当前伤害类型。 */
    private static final DamageType[] PRISM_TYPES = {
            DamageType.PHYSICAL, DamageType.FIRE, DamageType.ICE, DamageType.POISON,
            DamageType.ACID, DamageType.ELECTRIC, DamageType.MAGICAL, DamageType.TRUE
    };

    private DamageType currentType = DamageType.PHYSICAL;
    private boolean castingRainbowRay;

    {
        image = ItemSpriteSheet.GREATSWORD;
        hitSound = Assets.Sounds.HIT_STRONG;
        tier = 5;
        handedType = HandedType.ONE_HANDED;
        family = WeaponFamily.SWORD;
        addTag(ItemTag.MAGIC);
    }

    @Override
    public DamageType damageType() {
        return castingRainbowRay ? DamageType.MAGICAL : currentType;
    }

    @Override
    public int min(int lvl) {
        return 10 + lvl * 2;
    }

    @Override
    public int max(int lvl) {
        return 30 + lvl * 5;
    }

    @Override
    public String defaultAction() {
        usesTargeting = Dungeon.hero != null && isEquipped(Dungeon.hero);
        return usesTargeting ? AC_RAINBOW_RAY : AC_EQUIP;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.remove(AC_ABILITY);
        if (isEquipped(hero)) {
            actions.add(AC_RAINBOW_RAY);
            actions.add(AC_PRISM);
        }
        return actions;
    }

    @Override
    public String actionName(String action, Hero hero) {
        if (AC_RAINBOW_RAY.equals(action)) {
            return Messages.upperCase(Messages.get(this, "ability_name"));
        }
        if (AC_PRISM.equals(action)) {
            return Messages.upperCase(Messages.get(this, "prism_name"));
        }
        return super.actionName(action, hero);
    }

    @Override
    public void execute(Hero hero, String action) {
        if (AC_PRISM.equals(action)) {
            openPrism(hero);
            return;
        }
        if (!AC_RAINBOW_RAY.equals(action)) {
            super.execute(hero, action);
            return;
        }
        if (!isEquipped(hero)) {
            GLog.w(Messages.get(this, "ability_need_equip"));
            return;
        }
        if (hero.belongings.thrownWeapon != null) {
            GLog.w(Messages.get(this, "ability_busy"));
            return;
        }
        usesTargeting = true;
        GameScene.selectCell(new CellSelector.Listener() {
            @Override
            public void onSelect(Integer cell) {
                if (cell != null) {
                    rainbowRay(hero, cell);
                }
            }

            @Override
            public String prompt() {
                return Messages.get(RainbowSword.this, "prompt");
            }
        });
    }

    private void rainbowRay(final Hero hero, int target) {
        if (hero.belongings.thrownWeapon != null) {
            GLog.w(Messages.get(this, "ability_busy"));
            return;
        }
        if (target == hero.pos || !Dungeon.level.insideMap(target)) {
            GLog.w(Messages.get(this, "ability_no_target"));
            return;
        }
        Ballistica ray = new Ballistica(hero.pos, target, Ballistica.MAGIC_BOLT);
        final Char enemy = Actor.findChar(ray.collisionPos);
        if (enemy == null || enemy == hero || hero.isCharmedBy(enemy)
                || !Dungeon.level.heroFOV[enemy.pos]) {
            GLog.w(Messages.get(this, "ability_no_target"));
            return;
        }

        hero.busy();
        hero.sprite.zap(enemy.pos, new Callback() {
            @Override
            public void call() {
                if (hero.belongings.thrownWeapon != null) {
                    GLog.w(Messages.get(RainbowSword.this, "ability_busy"));
                    hero.next();
                    return;
                }
                hero.sprite.parent.add(new Beam.LightRay(hero.sprite.center(), enemy.sprite.center()));
                KindOfWeapon previousWeapon = hero.belongings.abilityWeapon;
                boolean previousCasting = castingRainbowRay;
                float delay;
                try {
                    hero.belongings.abilityWeapon = RainbowSword.this;
                    castingRainbowRay = true;
                    if (hero.attack(enemy, 1f, 0f, Char.INFINITE_ACCURACY)) {
                        Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
                    }
                    delay = hero.attackDelay();
                } finally {
                    castingRainbowRay = previousCasting;
                    hero.belongings.abilityWeapon = previousWeapon;
                }
                Invisibility.dispel();
                hero.spendAndNext(delay);
            }
        });
    }

    private void openPrism(final Hero hero) {
        if (!isEquipped(hero)) {
            GLog.w(Messages.get(this, "prism_need_equip"));
            return;
        }
        String[] options = new String[PRISM_TYPES.length];
        for (int i = 0; i < PRISM_TYPES.length; i++) {
            DamageType type = PRISM_TYPES[i];
            options[i] = typeName(type)
                    + (type == currentType ? Messages.get(this, "prism_current_suffix") : "");
        }
        GameScene.show(new WndOptions(
                Messages.titleCase(Messages.get(this, "prism_name")),
                Messages.get(this, "prism_prompt"),
                options) {
            @Override
            protected void onSelect(int index) {
                if (index < 0 || index >= PRISM_TYPES.length) return;
                currentType = PRISM_TYPES[index];
                GLog.i(Messages.get(RainbowSword.this, "prism_set", typeName(currentType)));
                updateQuickslot();
            }
        });
    }

    private String typeName(DamageType type) {
        if (type == null) {
            return Messages.get(this, "type_physical");
        }
        switch (type) {
            case PHYSICAL: return Messages.get(this, "type_physical");
            case MAGICAL: return Messages.get(this, "type_magical");
            case TRUE: return Messages.get(this, "type_true");
            case FIRE: return Messages.get(this, "type_fire");
            case ICE: return Messages.get(this, "type_ice");
            case POISON: return Messages.get(this, "type_poison");
            case ACID: return Messages.get(this, "type_acid");
            case ELECTRIC: return Messages.get(this, "type_electric");
            default: return type.name();
        }
    }

    /** 让 Char 的通用攻击管线使用武器提供的显式伤害段。每一段都是单一 DamageType。 */
    @Override
    public boolean buildAttackDamageSegments(Char.DamageContext ctx) {
        ctx.segments.clear();
        float chance = Math.max(0f, Math.min(1f,
                ctx.attacker.mods.resolveF(Attr.CRITICAL_CHANCE, 0f) + 0.5f));
        float multiplier = ctx.attacker.mods.resolveF(Attr.CRITICAL_MULTIPLIER, 1.5f);
        if (castingRainbowRay) {
            // 彩虹射线：法术 + 五种元素，六种独立伤害且不能暴击
            DamageType[] types = {DamageType.MAGICAL, DamageType.FIRE, DamageType.ICE,
                    DamageType.POISON, DamageType.ACID, DamageType.ELECTRIC};
            float damagePerSegment = ctx.baseDamage / types.length;
            ctx.baseDamage = 0f;
            for (DamageType type : types) {
                float damage = damagePerSegment;
                Attr damageAttr = type.damageAttr();
                if (damageAttr != null) {
                    damage += ctx.attacker.mods.resolveF(damageAttr, 0f);
                }
                DamageSegment segment = new DamageSegment(type, damage)
                        .critical(false, 0f, multiplier);
                ctx.segments.add(segment);
                ctx.baseDamage += segment.damage;
            }
        } else {
            // 普通攻击：棱镜选定的单一伤害类型，默认物理
            float damage = ctx.baseDamage;
            Attr damageAttr = currentType.damageAttr();
            if (damageAttr != null) {
                damage += ctx.attacker.mods.resolveF(damageAttr, 0f);
            }
            DamageSegment segment = new DamageSegment(currentType, damage)
                    .critical(true, chance, multiplier);
            ctx.segments.add(segment);
            ctx.baseDamage = damage;
        }
        return true;
    }

    @Override
    public String statsInfo() {
        return Messages.get(this, "stats_desc", typeName(currentType));
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(KEY_TYPE, currentType.name());
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        String saved = bundle.getString(KEY_TYPE);
        currentType = DamageType.PHYSICAL;
        if (saved != null && !saved.isEmpty()) {
            try {
                currentType = DamageType.valueOf(saved);
            } catch (IllegalArgumentException ignored) {
                currentType = DamageType.PHYSICAL;
            }
        }
    }

    @Override
    public String info() {
        String info = super.info();
        if (Dungeon.hero == null || Dungeon.hero.heroClass != HeroClass.DUELIST) {
            info += "\n\n" + abilityInfo();
        }
        return info;
    }

    @Override
    public String targetingPrompt() {
        return Messages.get(this, "prompt");
    }

    @Override
    public String abilityInfo() {
        return Messages.get(this, "ability_desc");
    }
}
