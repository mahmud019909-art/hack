package com.blockforge.client.module.movement;

import com.blockforge.client.event.EventBus;
import com.blockforge.client.event.events.ClientEvents.ClientTickEvent;
import com.blockforge.client.module.Category;
import com.blockforge.client.module.Module;
import com.blockforge.client.setting.Setting.*;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public final class MovementModules {
    private MovementModules() {}

    public static class AutoSprintModule extends Module {
        private final ModeSetting mode = register(new ModeSetting("mode", "Sprint Mode", "Legit", "Legit", "Omni"));

        public AutoSprintModule() {
            super("AutoSprint", "Maintains sprint state automatically.", Category.MOVEMENT, GLFW.GLFW_KEY_V);
        }

        @EventBus.Subscribe
        public void onTick(ClientTickEvent event) {
            Vec2f move = mc.player.input.getMovementInput();
            boolean moving = mode.getValue().equals("Omni")
                ? (move.y != 0 || move.x != 0)
                : move.y > 0;
            if (moving && !mc.player.isSneaking() && mc.player.getHungerManager().getFoodLevel() > 6) {
                mc.player.setSprinting(true);
            }
        }

        @Override
        public String getHudSuffix() { return "[" + mode.getValue() + "]"; }
    }

    public static class SpeedModule extends Module {
        private final ModeSetting mode = register(new ModeSetting("mode", "Motion Mode", "Strafe", "Strafe", "Bhop", "Vanilla"));
        private final NumberSetting multiplier = register(new NumberSetting("multiplier", "Multiplier", 1.45, 1.0, 3.5, 0.05));
        private final BooleanSetting autoJump = register(new BooleanSetting("autoJump", "Auto Jump", true));

        public SpeedModule() {
            super("Speed", "Modulates horizontal strafe velocity.", Category.MOVEMENT, GLFW.GLFW_KEY_X);
        }

        @EventBus.Subscribe
        public void onTick(ClientTickEvent event) {
            Vec2f move = mc.player.input.getMovementInput();
            if (move.y == 0 && move.x == 0) return;
            if (autoJump.getValue() && mc.player.isOnGround()) mc.player.jump();
            double speed = 0.2873 * multiplier.getValue();
            float yaw = (float) Math.toRadians(mc.player.getYaw());
            mc.player.setVelocity(-Math.sin(yaw) * speed, mc.player.getVelocity().y, Math.cos(yaw) * speed);
        }

        @Override
        public String getHudSuffix() { return "[" + mode.getValue() + " " + multiplier.getValue() + "x]"; }
    }

    public static class FlyModule extends Module {
        private final NumberSetting flightSpeed = register(new NumberSetting("flightSpeed", "Flight Speed", 1.2, 0.5, 5.0, 0.1));
        private final BooleanSetting antiKick = register(new BooleanSetting("antiKick", "Anti-Kick Pulse", true));
        private int tickCounter = 0;

        public FlyModule() {
            super("Fly", "Client-side flight suspension.", Category.MOVEMENT, GLFW.GLFW_KEY_F);
        }

        @EventBus.Subscribe
        public void onTick(ClientTickEvent event) {
            mc.player.getAbilities().allowFlying = true;
            mc.player.getAbilities().flying = true;
            mc.player.getAbilities().setFlySpeed(0.05f * flightSpeed.getValue().floatValue());
            if (antiKick.getValue() && ++tickCounter % 40 == 0) {
                Vec3d v = mc.player.getVelocity();
                mc.player.setVelocity(v.x, -0.04, v.z);
            }
        }

        @Override
        protected void onDisable() {
            if (mc.player != null && !mc.player.isCreative() && !mc.player.isSpectator()) {
                mc.player.getAbilities().allowFlying = false;
                mc.player.getAbilities().flying = false;
            }
        }
    }

    public static class FrictionModule extends Module {
        public final NumberSetting groundFriction = register(new NumberSetting("groundFriction", "Ground Slip", 0.60, 0.40, 0.98, 0.02));
        public final NumberSetting airDrag = register(new NumberSetting("airDrag", "Air Control", 0.91, 0.75, 1.0, 0.01));
        public final BooleanSetting noWebSlow = register(new BooleanSetting("noWebSlow", "No Cobweb Drag", true));
        public FrictionModule() {
            super("Friction", "Overrides surface slipperiness and air drag.", Category.MOVEMENT, 0);
        }
    }
}