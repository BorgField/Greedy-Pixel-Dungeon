package com.shatteredpixel.shatteredpixeldungeon.events;

/**
 * 事件处理器。
 *
 * <p>由注解处理器在编译期生成 {@code e -> Owner.method((EventType) e)} 形式的 lambda，
 * 因此派发过程是纯静态调用，不依赖反射：
 * <ul>
 *     <li>R8/ProGuard 能追踪到真实的调用点，不会把订阅方法当作死代码裁剪；</li>
 *     <li>省掉每次派发的 {@code Method.invoke} 开销。</li>
 * </ul>
 *
 * <p>注意：这里不用 {@code java.util.function.Consumer}，因为项目的 minSdk 为 19，
 * 而 {@code java.util.function} 需要 API 24（或开启 core library desugaring）。
 */
public interface EventHandler {
    void handle(GameEvent event);
}
