package com.shatteredpixel.shatteredpixeldungeon.events;

/**
 * 订阅者包装类。
 * 保存派发用的处理器、优先级与所属类（用于按类反注册）。
 */
class Subscriber {

    private final EventHandler handler;
    private final int priority;
    private final Class<?> ownerClass;

    public Subscriber(EventHandler handler, int priority, Class<?> ownerClass) {
        this.handler = handler;
        this.priority = priority;
        this.ownerClass = ownerClass;
    }

    public EventHandler getHandler() {
        return handler;
    }

    public int getPriority() {
        return priority;
    }

    public Class<?> getOwnerClass() {
        return ownerClass;
    }
}
