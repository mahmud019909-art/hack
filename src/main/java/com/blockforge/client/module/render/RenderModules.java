package com.blockforge.client.module.render;

import com.blockforge.client.event.EventBus;
import com.blockforge.client.event.events.ClientEvents.ClientTickEvent;
import com.blockforge.client.module.Category;
import com.blockforge.client.module.Module;
import com.blockforge.client.setting.Setting.*;
import org.lwjgl.glfw.GLFW;

public final class RenderModules {
    private RenderModules() {}

    public static class FullbrightModule extends Module {
        private final NumberSetting gamma = register(new NumberSetting("gamma", "Gamma Level", 12.0, 1.0, 16.0, 0.5));
        private double previousGamma = 1.0;

        public FullbrightModule() {
            super("Fullbright", "Elevates world lightmap gamma.", Category.RENDER, GLFW.GLFW_KEY_B);
        }

        @Override
        protected void onEnable() {
            previousGamma = mc.options.getGamma().getValue();
        }

        @EventBus.Subscribe
        public void onTick(ClientTickEvent event) {
            mc.options.getGamma().setValue(gamma.getValue());
        }

        @Override
        protected void onDisable() {
            mc.options.getGamma().setValue(previousGamma);
        }
    }

    public static class EspModule extends Module {
        public final ModeSetting style = register(new ModeSetting("style", "Highlight Style", "Box3D", "Box3D", "2DBrackets", "ShaderGlow"));
        public final BooleanSetting players = register(new BooleanSetting("players", "Players", true));
        public final BooleanSetting hostile = register(new BooleanSetting("hostile", "Hostile Mobs", true));
        public final BooleanSetting tracers = register(new BooleanSetting("tracers", "Tracers", false));
        public final NumberSetting lineWidth = register(new NumberSetting("lineWidth", "Line Width", 1.5, 1.0, 4.0, 0.5));

        public EspModule() {
            super("ESP", "Highlights entity bounding boxes through terrain.", Category.RENDER, GLFW.GLFW_KEY_Y);
        }

        @Override
        public String getHudSuffix() { return "[" + style.getValue() + "]"; }
    }

    public static class HudModule extends Module {
        public final BooleanSetting showArrayList = register(new BooleanSetting("arrayList", "Active Module List", true));
        public final BooleanSetting showCps = register(new BooleanSetting("cpsCounter", "CPS Counter", true));
        public final BooleanSetting showCoords = register(new BooleanSetting("coordinates", "Coordinates", true));

        public HudModule() {
            super("HUD", "On-screen active modules and CPS telemetry.", Category.RENDER, GLFW.GLFW_KEY_H);
            setEnabled(true);
        }
    }
}