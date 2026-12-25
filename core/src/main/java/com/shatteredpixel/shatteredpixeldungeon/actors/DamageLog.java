package com.shatteredpixel.shatteredpixeldungeon.actors;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.DeviceCompat;

import java.util.List;
import java.util.Locale;

/**
 * 伤害结算可读日志。
 * 控制台始终输出（tag: DamageLog）；测试模式下同时显示在游戏日志中。
 */
public final class DamageLog {

    private static final String TAG = "DamageLog";

    private DamageLog() {}

    /** 记录一次命中攻击的分段结算明细与实际生命值变化。 */
    public static void logAttack(Char attacker, Char defender, List<DamageSegment> segments,
                                 int reportedDamage, int hpBefore) {
        if (attacker == null || defender == null || segments == null || segments.isEmpty()) {
            return;
        }

        int segmentedTotal = DamagePipeline.roundTotal(segments);
        int critCount = 0;
        StringBuilder detail = new StringBuilder("[伤害段] ");
        for (int i = 0; i < segments.size(); i++) {
            DamageSegment s = segments.get(i);
            if (s == null) {
                continue;
            }
            if (i > 0) {
                detail.append(" | ");
            }
            if (s.critical) {
                critCount++;
            }
            detail.append(typeName(s.damageType)).append(' ')
                    .append(number(s.damage))
                    .append("→").append(s.effectiveDamage);
            if (s.defenseRoll > 0) {
                detail.append("(防").append(s.defenseRoll).append(')');
            }
            if (s.critical) {
                detail.append("(暴击)");
            }
        }

        int hpAfter = Math.max(0, defender.HP);
        int hpLost = Math.max(0, hpBefore - hpAfter);
        String summary = "[伤害] " + name(attacker) + " → " + name(defender)
                + " | " + segments.size() + "段"
                + " | 分段合计 " + segmentedTotal
                + " → 传入 " + reportedDamage
                + " | 实际掉血 " + hpLost
                + " (HP " + Math.max(0, hpBefore) + "→" + hpAfter + ")"
                + (critCount > 0 ? " | 暴击段 " + critCount : "");

        output(summary);
        output(detail.toString());
    }

    /** 记录一次未命中的攻击。 */
    public static void logMiss(Char attacker, Char defender) {
        if (attacker == null || defender == null) {
            return;
        }
        output("[伤害] " + name(attacker) + " → " + name(defender) + " | 未命中");
    }

    private static void output(String text) {
        if (Gdx.app != null) {
            DeviceCompat.log(TAG, text);
        }
        if (Gdx.app != null && Dungeon.isChallenged(Challenges.TEST_MODE)) {
            GLog.i(text);
        }
    }

    private static String typeName(DamageType type) {
        if (type == null) {
            return "未知";
        }
        switch (type) {
            case PHYSICAL: return "物理";
            case PHYSICAL_NO_BLOCK: return "物理(破甲)";
            case MAGICAL: return "法术";
            case TRUE: return "真伤";
            case FIRE: return "火";
            case ICE: return "冰";
            case POISON: return "毒";
            case ACID: return "酸";
            case ELECTRIC: return "电";
            case WATER: return "水";
            case BLEEDING: return "流血";
            case HUNGER: return "饥饿";
            case PICK: return "镐";
            case DEFERRED: return "延迟";
            case CORRUPTION: return "腐败";
            case AMULET: return "护符";
            case OTHER:
            default: return type.name();
        }
    }

    private static String number(float value) {
        float safe = (Float.isNaN(value) || Float.isInfinite(value)) ? 0f : value;
        if (safe == Math.rint(safe)) {
            return Long.toString((long) safe);
        }
        return String.format(Locale.US, "%.1f", safe);
    }

    private static String name(Char ch) {
        try {
            String n = ch.name();
            return n == null || n.isEmpty() ? ch.getClass().getSimpleName() : n;
        } catch (RuntimeException e) {
            return ch.getClass().getSimpleName();
        }
    }
}
