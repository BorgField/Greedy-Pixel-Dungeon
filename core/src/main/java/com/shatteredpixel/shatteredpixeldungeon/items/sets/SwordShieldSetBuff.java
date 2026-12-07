package com.shatteredpixel.shatteredpixeldungeon.items.sets;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;

/**
 * 剑盾套装提供的加速。
 *
 * <p>继承 {@link Haste} 是为了复用引擎里"加速 ×3"的判定和图标，
 * 但作为独立类型存在，这样套装失效时可以精确地只移除它这一份：
 * <pre>Buff.detach(hero, SwordShieldSetBuff.class)</pre>
 * 而不会像旧实现那样 {@code detach(hero, Haste.class)} 把天赋/植物/神器
 * 提供的加速一起删掉。
 *
 * <p>注意：{@code Char.buff(Class)} 是精确类匹配，所以 {@code Char.speed()}
 * 已改为识别 Haste 的子类（{@code hasBuffType}）。
 * 文案（name/desc）会沿继承链回退到 Haste 的条目，无需额外配置。
 */
public class SwordShieldSetBuff extends Haste {
}
