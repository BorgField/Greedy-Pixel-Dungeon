package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Attr;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageSegment;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageType;
import com.shatteredpixel.shatteredpixeldungeon.actors.ElementType;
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
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

import java.util.ArrayList;

/** 测试模式用的多元素武器。普通攻击和虹射线共用显式伤害段管线。 */
public class RainbowSword extends MeleeWeapon {

    public static final String AC_RAINBOW_RAY = "RAINBOW_RAY";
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
        return castingRainbowRay ? DamageType.MAGICAL : DamageType.PHYSICAL;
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
        }
        return actions;
    }

    @Override
    public String actionName(String action, Hero hero) {
        if (AC_RAINBOW_RAY.equals(action)) {
            return Messages.upperCase(Messages.get(this, "ability_name"));
        }
        return super.actionName(action, hero);
    }

    @Override
    public void execute(Hero hero, String action) {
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

    /** 让 Char 的通用攻击管线使用武器提供的显式伤害段。 */
    @Override
    public boolean buildAttackDamageSegments(Char.DamageContext ctx) {
        ctx.segments.clear();
        float damagePerSegment = ctx.baseDamage / 7f;
        ctx.baseDamage = 0f;
        DamageType type = damageType();
        boolean canCritical = !castingRainbowRay;
        float chance = canCritical ? Math.max(0f, Math.min(1f,
                ctx.attacker.mods.resolveF(Attr.CRITICAL_CHANCE, 0f) + 0.5f)) : 0f;
        float multiplier = ctx.attacker.mods.resolveF(Attr.CRITICAL_MULTIPLIER, 1.5f);
        addSegment(ctx, type, ElementType.NONE, damagePerSegment, canCritical, chance, multiplier);
        addSegment(ctx, type, ElementType.FIRE, damagePerSegment, canCritical, chance, multiplier);
        addSegment(ctx, type, ElementType.ICE, damagePerSegment, canCritical, chance, multiplier);
        addSegment(ctx, type, ElementType.POISON, damagePerSegment, canCritical, chance, multiplier);
        addSegment(ctx, type, ElementType.ACID, damagePerSegment, canCritical, chance, multiplier);
        addSegment(ctx, type, ElementType.ELECTRIC, damagePerSegment, canCritical, chance, multiplier);
        addSegment(ctx, type, ElementType.MAGIC, damagePerSegment, canCritical, chance, multiplier);
        return true;
    }

    private void addSegment(Char.DamageContext ctx, DamageType type, ElementType element,
                            float damage, boolean canCritical, float chance, float multiplier) {
        if (element.isElemental()) {
            damage += ctx.attacker.mods.resolveF(element.damageAttr, 0f);
        }
        DamageSegment segment = new DamageSegment(type, element, damage)
                .critical(canCritical, chance, multiplier);
        ctx.segments.add(segment);
        ctx.baseDamage += segment.damage;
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
