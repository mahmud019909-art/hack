package com.blockforge.client.event.events;

import com.blockforge.client.event.EventBus;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class ClientEvents {
    private ClientEvents() {}

    public static class ClientTickEvent extends EventBus.Event {
        private final MinecraftClient client;
        public ClientTickEvent(MinecraftClient client) { this.client = client; }
        public MinecraftClient getClient() { return client; }
    }

    public static class KeyPressEvent extends EventBus.Event {
        private final int keyCode;
        public KeyPressEvent(int keyCode) { this.keyCode = keyCode; }
        public int getKeyCode() { return keyCode; }
    }

    public static class RenderHudEvent extends EventBus.Event {
        private final DrawContext context;
        private final float tickDelta;
        public RenderHudEvent(DrawContext context, float tickDelta) {
            this.context = context;
            this.tickDelta = tickDelta;
        }
        public DrawContext getContext() { return context; }
        public float getTickDelta() { return tickDelta; }
    }
}