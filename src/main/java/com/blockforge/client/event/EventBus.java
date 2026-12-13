package com.blockforge.client.event;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class EventBus {
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface Subscribe {
        int priority() default 0;
    }

    public static class Event {
        private boolean cancelled = false;
        public boolean isCancelled() { return cancelled; }
        public void setCancelled(boolean cancelled) { this.cancelled = cancelled; }
    }

    private record Listener(Object target, Method method, int priority) {}

    private final Map<Class<?>, CopyOnWriteArrayList<Listener>> registry = new ConcurrentHashMap<>();

    public void subscribe(Object subscriber) {
        for (Method method : subscriber.getClass().getDeclaredMethods()) {
            Subscribe annotation = method.getAnnotation(Subscribe.class);
            if (annotation == null || method.getParameterCount() != 1) continue;

            Class<?> eventType = method.getParameterTypes()[0];
            method.setAccessible(true);

            CopyOnWriteArrayList<Listener> listeners =
                registry.computeIfAbsent(eventType, k -> new CopyOnWriteArrayList<>());

            listeners.removeIf(l -> l.target == subscriber && l.method.equals(method));
            listeners.add(new Listener(subscriber, method, annotation.priority()));
            listeners.sort(Comparator.comparingInt(Listener::priority).reversed());
        }
    }

    public void unsubscribe(Object subscriber) {
        registry.values().forEach(list -> list.removeIf(l -> l.target == subscriber));
    }

    public <T extends Event> T post(T event) {
        List<Listener> listeners = registry.get(event.getClass());
        if (listeners == null || listeners.isEmpty()) return event;

        for (Listener listener : listeners) {
            try {
                listener.method.invoke(listener.target, event);
                if (event.isCancelled()) break;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return event;
    }
}