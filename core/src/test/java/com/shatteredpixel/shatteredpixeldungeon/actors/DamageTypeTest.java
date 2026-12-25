package com.shatteredpixel.shatteredpixeldungeon.actors;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class DamageTypeTest {

    @Test
    public void elementTypesMapToTheirOwnAttributes() {
        assertEquals(Attr.FIRE_DAMAGE, DamageType.FIRE.damageAttr());
        assertEquals(Attr.FIRE_DEFENSE, DamageType.FIRE.defenseAttr());
        assertEquals(Attr.ICE_DAMAGE, DamageType.ICE.damageAttr());
        assertEquals(Attr.ICE_DEFENSE, DamageType.ICE.defenseAttr());
        assertEquals(Attr.POISON_DAMAGE, DamageType.POISON.damageAttr());
        assertEquals(Attr.POISON_DEFENSE, DamageType.POISON.defenseAttr());
        assertEquals(Attr.ACID_DAMAGE, DamageType.ACID.damageAttr());
        assertEquals(Attr.ACID_DEFENSE, DamageType.ACID.defenseAttr());
        assertEquals(Attr.ELECTRIC_DAMAGE, DamageType.ELECTRIC.damageAttr());
        assertEquals(Attr.ELECTRIC_DEFENSE, DamageType.ELECTRIC.defenseAttr());
    }

    @Test
    public void physicalAndTrueDamageHaveNoElementalDefense() {
        assertNull(DamageType.PHYSICAL.damageAttr());
        assertNull(DamageType.PHYSICAL.defenseAttr());
        assertFalse(DamageType.PHYSICAL.hasElementalDefense());
        assertNull(DamageType.TRUE.damageAttr());
        assertNull(DamageType.TRUE.defenseAttr());
        assertTrue(DamageType.TRUE.ignoresArmor());
        assertTrue(DamageType.TRUE.isTrueDamage());
    }

    @Test
    public void magicUsesMagicAttributesAndMagicalFlag() {
        assertEquals(Attr.MAGIC_DAMAGE, DamageType.MAGICAL.damageAttr());
        assertEquals(Attr.MAGIC_DEFENSE, DamageType.MAGICAL.defenseAttr());
        assertTrue(DamageType.MAGICAL.isMagical());
        assertFalse(DamageType.FIRE.isMagical());
        assertFalse(DamageType.ELECTRIC.isMagical());
    }
}
