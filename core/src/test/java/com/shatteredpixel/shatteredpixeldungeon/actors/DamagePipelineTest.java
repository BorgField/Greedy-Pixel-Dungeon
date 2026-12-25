package com.shatteredpixel.shatteredpixeldungeon.actors;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class DamagePipelineTest {

    @Test
    public void roundTotalRoundsOnlyAfterSummingAllSegments() {
        List<DamageSegment> segments = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            segments.add(new DamageSegment(DamageType.PHYSICAL, ElementType.NONE, 1.4f));
        }

        assertEquals(10, DamagePipeline.roundTotal(segments));
    }

    @Test
    public void defendClampsNegativeDamageAndDefense() {
        assertEquals(5f, DamagePipeline.defend(5f, 0f), 0f);
        assertEquals(5f, DamagePipeline.defend(5f, -10f), 0f);
        assertEquals(0f, DamagePipeline.defend(5f, 8f), 0f);
        assertEquals(0f, DamagePipeline.defend(-5f, 0f), 0f);
    }

    @Test
    public void roundTotalAppliesPerSegmentDefenseBeforeOneFinalRound() {
        List<DamageSegment> segments = new ArrayList<>();
        DamageSegment first = new DamageSegment(DamageType.PHYSICAL, ElementType.NONE, 2.4f);
        first.defenseRoll = 1;
        DamageSegment second = new DamageSegment(DamageType.PHYSICAL, ElementType.NONE, 2.4f);
        second.defenseRoll = -3;
        segments.add(first);
        segments.add(second);

        assertEquals(4, DamagePipeline.roundTotal(segments));
    }

    @Test
    public void criticalChanceAddsAndClampsAtBothBounds() {
        assertEquals(0.75f, DamagePipeline.criticalChance(0.25f, 0.5f), 0f);
        assertEquals(1f, DamagePipeline.criticalChance(0.8f, 0.5f), 0f);
        assertEquals(0f, DamagePipeline.criticalChance(-0.8f, 0.1f), 0f);
        assertEquals(1f, DamagePipeline.criticalChance(1.5f, -0.2f), 0f);
    }

    @Test
    public void nonFiniteInputsAreHandledSafely() {
        assertEquals(0f, DamagePipeline.defend(Float.NaN, 0f), 0f);
        assertEquals(0f, DamagePipeline.defend(Float.POSITIVE_INFINITY, 0f), 0f);
        assertEquals(0f, DamagePipeline.defend(5f, Float.POSITIVE_INFINITY), 0f);
        assertEquals(0f, DamagePipeline.criticalChance(Float.NaN, Float.POSITIVE_INFINITY), 0f);
        assertEquals(0f, DamagePipeline.criticalMultiplier(Float.NaN), 0f);
        assertEquals(0f, DamagePipeline.criticalMultiplier(Float.POSITIVE_INFINITY), 0f);

        List<DamageSegment> segments = new ArrayList<>();
        segments.add(new DamageSegment(DamageType.PHYSICAL, ElementType.NONE, Float.POSITIVE_INFINITY));
        assertEquals(0, DamagePipeline.roundTotal(segments));
    }

    @Test
    public void defenseLowerBoundIsRoundedTwentyPercentOfNonNegativeDefense() {
        assertEquals(0, DamagePipeline.defenseLowerBound(-5));
        assertEquals(1, DamagePipeline.defenseLowerBound(3));
        assertEquals(1, DamagePipeline.defenseLowerBound(7));
        assertEquals(2, DamagePipeline.defenseLowerBound(8));
    }
}
