package com.shatteredpixel.shatteredpixeldungeon.events;

import com.watabou.utils.DeviceCompat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Event bus manager.
 * Handles event registration, unregistration, and dispatching.
 * Supports priority-based subscriber ordering.
 */
public class EventManager {

    // Event type -> subscriber list
    private static final Map<Class<? extends GameEvent>, List<Subscriber>> subscribers = new ConcurrentHashMap<>();

    private static boolean initialized = false;

    /**
     * Initialize the event system.
     * Directly calls the compile-time generated index class.
     * Should be called once during game initialization.
     */
    public static void init() {
        if (initialized) {
            return;
        }

        long startTime = System.currentTimeMillis();

        // 直接静态调用编译期生成的索引类（见 event-processor 模块）。
        // 这里刻意不再用 Class.forName + Method.invoke，原因有二：
        //  1. R8 在 release 构建中会把"只有反射引用"的 registerAll 及其订阅方法当作死代码裁剪，
        //     导致正式包的事件系统静默失效（桌面端无 R8，所以本地难以发现）；
        //  2. 注解处理器没有运行时应当是编译错误，而不是运行时才发现订阅表为空。
        EventSubscriberIndex.registerAll();

        initialized = true;

        DeviceCompat.log("EventManager",
                "Initialization complete - time: " + (System.currentTimeMillis() - startTime) + "ms, event types: " + subscribers.size());
    }

    /**
     * Register a subscriber (called by the generated index class).
     *
     * @param eventType   Event type
     * @param ownerClass  Subscriber class (used by {@link #unregister(Class)})
     * @param handler     Handler, generated as {@code e -> Owner.method((EventType) e)}
     * @param priority    Priority (higher number = executed first)
     */
    public static void registerSubscriber(
            Class<? extends GameEvent> eventType,
            Class<?> ownerClass,
            EventHandler handler,
            int priority) {

        if (eventType == null || handler == null) {
            return;
        }

        List<Subscriber> list = subscribers.get(eventType);
        if (list == null) {
            list = new ArrayList<>();
            subscribers.put(eventType, list);
        }
        list.add(new Subscriber(handler, priority, ownerClass));

        // Sort ascending; emit() iterates backwards so high priority executes first.
        // 用 Collections.sort 而不是 List.sort/Comparator.comparingInt，保持 API 19 兼容。
        Collections.sort(list, new Comparator<Subscriber>() {
            @Override
            public int compare(Subscriber a, Subscriber b) {
                return Integer.compare(a.getPriority(), b.getPriority());
            }
        });
    }

    /**
     * Unregister all subscriptions for a class.
     *
     * @param clazz Class to unregister
     */
    public static void unregister(Class<?> clazz) {
        for (List<Subscriber> subscriberList : subscribers.values()) {
            subscriberList.removeIf(subscriber -> subscriber.getOwnerClass().equals(clazz));
        }
    }

    /**
     * Emit an event.
     * Calls all subscriber methods in priority order (high priority first).
     *
     * @param event Event to emit
     */
    public static void emit(GameEvent event) {
        List<Subscriber> subscriberList = subscribers.get(event.getClass());

        if (subscriberList == null || subscriberList.isEmpty()) {
            return;
        }

        // Iterate backwards: list is sorted ascending, so high priority is at the end
        for (int i = subscriberList.size() - 1; i >= 0; i--) {
            if (event.isCancelled()) {
                break;
            }

            try {
                subscriberList.get(i).getHandler().handle(event);
            } catch (RuntimeException e) {
                DeviceCompat.log("EventManager", "Event handling error: " + e);
                e.printStackTrace();
            }
        }
    }

    /**
     * Clear all subscriptions and reset initialization state.
     */
    public static void clear() {
        subscribers.clear();
        initialized = false;
    }
}
