package com.shatteredpixel.shatteredpixeldungeon.custom.buffs.modifier;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * 纯逻辑测试：CombatModifier.adjustDamage 的 opt-in 分发、顺序与阻断语义。
 * 注意：这里故意传 null 伤害类型 —— DamageType 枚举的静态初始化会构造
 * FloatingText 的 TextureFilm，需要 GL/资源上下文，属于引擎内测试的职责。
 * 运行：gradlew :core:test --tests "*CombatModifierTest"
 */
public class CombatModifierTest {

	private static final class RecordingModifier extends ModifierTemplate {
		final List<String> log;
		final String name;
		final float add;
		final boolean block;

		RecordingModifier(List<String> log, String name, float add, boolean block) {
			this.log = log;
			this.name = name;
			this.add = add;
			this.block = block;
			this.affectTypedDmg = true;
		}

		@Override
		public void adjustDamage(DamageAdjust damage) {
			log.add(name + ":" + damage.phase);
			damage.damage += add;
			if (block) {
				damage.blocked = true;
			}
		}
	}

	private static DamageAdjust sample() {
		return new DamageAdjust(DamageAdjust.Phase.OUTGOING, null, null, null,
				null, 10f);
	}

	@Test
	public void modifiersRunInRegistrationOrder() {
		List<String> log = new ArrayList<>();
		RecordingModifier first = new RecordingModifier(log, "a", 2f, false);
		RecordingModifier second = new RecordingModifier(log, "b", 3f, false);

		CombatModifier.modifiers.add(first);
		CombatModifier.modifiers.add(second);
		try {
			DamageAdjust d = CombatModifier.INSTANCE.adjustDamage(sample());

			assertEquals(15f, d.damage, 0f);
			assertFalse(d.blocked);
			assertEquals(2, log.size());
			assertEquals("a:OUTGOING", log.get(0));
			assertEquals("b:OUTGOING", log.get(1));
		} finally {
			CombatModifier.modifiers.remove(first);
			CombatModifier.modifiers.remove(second);
		}
	}

	@Test
	public void blockedShortCircuitsRemainingModifiers() {
		List<String> log = new ArrayList<>();
		RecordingModifier first = new RecordingModifier(log, "a", 0f, true);
		RecordingModifier second = new RecordingModifier(log, "b", 99f, false);

		CombatModifier.modifiers.add(first);
		CombatModifier.modifiers.add(second);
		try {
			DamageAdjust d = CombatModifier.INSTANCE.adjustDamage(sample());

			assertTrue(d.blocked);
			assertEquals(0f, d.damage, 0f);
			assertEquals(1, log.size());
			assertEquals("a:OUTGOING", log.get(0));
		} finally {
			CombatModifier.modifiers.remove(first);
			CombatModifier.modifiers.remove(second);
		}
	}

	@Test
	public void nonOptInModifierIsIgnored() {
		List<String> log = new ArrayList<>();
		ModifierTemplate notOptedIn = new ModifierTemplate() {
			@Override
			public void adjustDamage(DamageAdjust damage) {
				log.add("should-not-run");
			}
		};

		CombatModifier.modifiers.add(notOptedIn);
		try {
			DamageAdjust d = CombatModifier.INSTANCE.adjustDamage(sample());
			assertEquals(10f, d.damage, 0f);
			assertTrue(log.isEmpty());
		} finally {
			CombatModifier.modifiers.remove(notOptedIn);
		}
	}

	@Test
	public void damageContextCarriesFields() {
		Object src = new Object();
		DamageAdjust d = new DamageAdjust(DamageAdjust.Phase.PRE_RESIST, null, null, src,
				null, 22.5f);

		assertEquals(DamageAdjust.Phase.PRE_RESIST, d.phase);
		assertEquals(22.5f, d.damage, 0f);
		assertSame(src, d.src);
		assertFalse(d.blocked);
	}
}
