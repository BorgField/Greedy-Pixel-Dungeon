package com.shatteredpixel.shatteredpixeldungeon.actors;

import java.util.List;

/**
 * 伤害结算的无状态纯逻辑工具。
 *
 * <p>浮点输入中的 NaN 和无穷值视为无效值并安全地按零处理，避免无穷值
 * 经由整数舍入转换成异常大的伤害。有限值仍按正常规则计算。</p>
 */
public final class DamagePipeline {

    private DamagePipeline() {
        // Utility class.
    }

    /**
     * 扣除防御后的非负伤害。
     * 负防御按零处理，NaN 或无穷伤害按零处理。
     */
    public static float defend(float damage, float defense) {
        if (!finite(damage)) {
            return 0f;
        }
        if (defense == Float.POSITIVE_INFINITY) {
            return 0f;
        }
        float safeDefense = finite(defense) ? Math.max(0f, defense) : 0f;
        return Math.max(0f, damage - safeDefense);
    }

    /**
     * 汇总所有伤害段，在各段扣除防御并截去负值后只进行一次整数舍入。
     * 空列表、空段和无效伤害段按零处理。
     */
    public static int roundTotal(List<DamageSegment> segments) {
        if (segments == null || segments.isEmpty()) {
            return 0;
        }

        float total = 0f;
        for (DamageSegment segment : segments) {
            if (segment == null) {
                continue;
            }
            float effective = defend(segment.damage, segment.defenseRoll);
            if (finite(effective)) {
                total += effective;
                if (!finite(total)) {
                    return 0;
                }
            }
        }
        return Math.round(total);
    }

    /**
     * 合并攻击者和武器暴击率，并限制到零至一。
     * NaN 或无穷输入按零处理。
     */
    public static float criticalChance(float actorChance, float weaponChance) {
        float safeActorChance = finite(actorChance) ? actorChance : 0f;
        float safeWeaponChance = finite(weaponChance) ? weaponChance : 0f;
        return clamp01(safeActorChance + safeWeaponChance);
    }

    /**
     * 返回不小于零的暴击倍率。NaN 或无穷输入按零处理。
     */
    public static float criticalMultiplier(float value) {
        return finite(value) ? Math.max(0f, value) : 0f;
    }

    /**
     * 计算防御下限，为非负防御的百分之二十并四舍五入。
     */
    public static int defenseLowerBound(int defense) {
        return Math.round(Math.max(0, defense) * 0.2f);
    }

    private static float clamp01(float value) {
        if (Float.isNaN(value) || value <= 0f) {
            return 0f;
        }
        return value >= 1f ? 1f : value;
    }

    private static boolean finite(float value) {
        return !Float.isNaN(value) && !Float.isInfinite(value);
    }
}
