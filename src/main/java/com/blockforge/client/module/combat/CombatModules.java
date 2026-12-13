package com.blockforge.client.module.combat;

import com.blockforge.client.event.EventBus;
import com.blockforge.client.event.events.ClientEvents.ClientTickEvent;
import com.blockforge.client.gui.HudOverlayRenderer;
import com.blockforge.client.module.Category;
import com.blockforge.client.module.Module;
import com.blockforge.client.setting.Setting.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.SwordItem;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.Comparator;
import java.util.concurrent.ThreadLocalRandom;

public final class CombatModules {
    private CombatModules() {}

    public static class AutoClickerModule extends Module {
        private final NumberSetting cps = register(new NumberSetting("cps", "Target CPS", 12.0, 1.0, 20.0, 0.5));
        private final BooleanSetting randomize = register(new BooleanSetting("randomize", "Gaussian Jitter", true));
        private final BooleanSetting weaponOnly = register(new BooleanSetting("weaponOnly", "Weapon Only", true));
        private long nextClickAtMs = 0L;

        public AutoClickerModule() {
            super("AutoClicker", "Dispatches randomized left-click attacks.", Category.COMBAT, GLFW.GLFW_KEY_R);
        }

        @EventBus.Subscribe
        public void onTick(ClientTickEvent event) {
            if (!mc.options.attackKey.isPressed() || mc.currentScreen != null) return;
            if (weaponOnly.getValue() && !(mc.player.getMainHandStack().getItem() instanceof SwordItem
                    || mc.player.getMainHandStack().getItem() instanceof AxeItem)) return;

            long now = System.currentTimeMillis();
            if (now < nextClickAtMs) return;

            if (mc.crosshairTarget instanceof EntityHitResult hit) {
                mc.interactionManager.attackEntity(mc.player, hit.getEntity());
            }
            mc.player.swingHand(Hand.MAIN_HAND);
            HudOverlayRenderer.recordLeftClick();

            double baseMs = 1000.0 / cps.getValue();
            double jitter = randomize.getValue() ? ThreadLocalRandom.current().nextGaussian() * (baseMs * 0.14) : 0.0;
            nextClickAtMs = now + (long) Math.max(35.0, baseMs + jitter);
        }

        @Override
        public String getHudSuffix() { return String.format("[%.1f CPS]", cps.getValue()); }
    }

    public static class AimAssistModule extends Module {
        private final NumberSetting smoothness = register(new NumberSetting("smoothness", "Smoothness", 0.35, 0.05, 1.0, 0.05));
        private final NumberSetting fov = register(new NumberSetting("fov", "FOV Cone", 75.0, 15.0, 180.0, 5.0));
        private final NumberSetting range = register(new NumberSetting("range", "Range", 4.2, 3.0, 6.0, 0.1));

        public AimAssistModule() {
            super("AimAssist", "Smoothly interpolates aim toward entities in FOV.", Category.COMBAT, GLFW.GLFW_KEY_G);
        }

        @EventBus.Subscribe
        public void onTick(ClientTickEvent event) {
            if (mc.currentScreen != null) return;
            LivingEntity target = mc.world.getEntitiesByClass(LivingEntity.class,
                    mc.player.getBoundingBox().expand(range.getValue()),
                    e -> e != mc.player && e.isAlive())
                .stream()
                .min(Comparator.comparingDouble(e -> mc.player.squaredDistanceTo(e)))
                .orElse(null);

            if (target == null) return;
            Vec3d eye = mc.player.getEyePos();
            Vec3d tgt = target.getBoundingBox().getCenter();
            double dx = tgt.x - eye.x, dy = tgt.y - eye.y, dz = tgt.z - eye.z;
            float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
            float targetPitch = (float) (-Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz))));

            float yawDiff = MathHelper.wrapDegrees(targetYaw - mc.player.getYaw());
            if (Math.abs(yawDiff) > fov.getValue()) return;

            float factor = smoothness.getValue().floatValue();
            mc.player.setYaw(mc.player.getYaw() + yawDiff * factor);
            mc.player.setPitch(MathHelper.lerp(factor, mc.player.getPitch(), targetPitch));
        }

        @Override
        public String getHudSuffix() { return String.format("[%.2f]", smoothness.getValue()); }
    }

    public static class ReachModule extends Module {
        public final NumberSetting distance = register(new NumberSetting("distance", "Reach Distance", 3.4, 3.0, 6.0, 0.05));
        public final NumberSetting hitboxExpand = register(new NumberSetting("hitboxExpand", "Hitbox Margin", 0.08, 0.0, 0.4, 0.02));

        public ReachModule() {
            super("Reach", "Extends entity interaction raycast distance.", Category.COMBAT, 0);
        }

        @Override
        public String getHudSuffix() { return String.format("[%.2fm]", distance.getValue()); }
    }
}