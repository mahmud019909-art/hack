package com.blockforge.client.gui;

import com.blockforge.client.module.ModuleManager;
import com.blockforge.client.module.render.RenderModules.EspModule;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class EspWorldRenderer {
    private static final int ESP_COLOR = 0xFF818CF8;
    private final ModuleManager moduleManager;

    public EspWorldRenderer(ModuleManager moduleManager) {
        this.moduleManager = moduleManager;
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            EspModule esp = moduleManager.get(EspModule.class);
            if (esp == null || !esp.isEnabled()) return;
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.world == null || mc.player == null || context.consumers() == null) return;

            Vec3d cam = context.camera().getPos();
            float r = ((ESP_COLOR >> 16) & 0xFF) / 255.0f;
            float g = ((ESP_COLOR >> 8) & 0xFF) / 255.0f;
            float b = (ESP_COLOR & 0xFF) / 255.0f;

            for (Entity entity : mc.world.getEntities()) {
                if (entity == mc.player) continue;
                boolean isPlayer = entity instanceof PlayerEntity && esp.players.getValue();
                boolean isHostile = entity instanceof HostileEntity && esp.hostile.getValue();
                if (!isPlayer && !isHostile) continue;

                Box box = entity.getBoundingBox().offset(-cam.x, -cam.y, -cam.z);
                VertexConsumer lines = context.consumers().getBuffer(net.minecraft.client.render.RenderLayer.getLines());
                WorldRenderer.drawBox(
                    context.matrixStack().peek(),
                    lines,
                    box,
                    isHostile ? 0.98f : r,
                    isHostile ? 0.44f : g,
                    isHostile ? 0.52f : b,
                    1.0f
                );
            }
        });
    }
}