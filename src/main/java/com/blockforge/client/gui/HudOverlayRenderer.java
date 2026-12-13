package com.blockforge.client.gui;

import com.blockforge.client.event.EventBus;
import com.blockforge.client.event.events.ClientEvents.RenderHudEvent;
import com.blockforge.client.module.Module;
import com.blockforge.client.module.ModuleManager;
import com.blockforge.client.module.render.HudModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

public class HudOverlayRenderer {
    private static final int ACCENT = 0xFF818CF8;
    private final ModuleManager moduleManager;
    private static final Deque<Long> leftClicks = new ArrayDeque<>();
    private static final Deque<Long> rightClicks = new ArrayDeque<>();

    public HudOverlayRenderer(ModuleManager moduleManager) {
        this.moduleManager = moduleManager;
    }

    public static void recordLeftClick() { leftClicks.addLast(System.currentTimeMillis()); }
    public static void recordRightClick() { rightClicks.addLast(System.currentTimeMillis()); }

    private int getCps(Deque<Long> queue) {
        long cutoff = System.currentTimeMillis() - 1000L;
        while (!queue.isEmpty() && queue.peekFirst() < cutoff) queue.pollFirst();
        return queue.size();
    }

    @EventBus.Subscribe
    public void onRenderHud(RenderHudEvent event) {
        HudModule hud = moduleManager.get(HudModule.class);
        if (hud == null || !hud.isEnabled()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        TextRenderer tr = mc.textRenderer;
        DrawContext ctx = event.getContext();
        int screenW = mc.getWindow().getScaledWidth();

        if (hud.showCps.getValue()) {
            String cpsText = String.format("CPS  L:%d  R:%d", getCps(leftClicks), getCps(rightClicks));
            ctx.fill(8, 8, 16 + tr.getWidth(cpsText), 22, 0xAA0B0E14);
            ctx.drawTextWithShadow(tr, cpsText, 12, 11, 0xFFE2E8F0);
        }

        if (hud.showArrayList.getValue()) {
            List<Module> active = moduleManager.getEnabled().stream()
                .filter(m -> m != hud)
                .sorted(Comparator.comparingInt((Module m) ->
                    tr.getWidth(m.getName() + m.getHudSuffix())).reversed())
                .toList();

            int y = 8;
            for (Module m : active) {
                String label = m.getName() + (m.getHudSuffix().isEmpty() ? "" : " " + m.getHudSuffix());
                int w = tr.getWidth(label);
                ctx.fill(screenW - w - 12, y - 1, screenW - 4, y + 10, 0x990B0E14);
                ctx.fill(screenW - 5, y - 1, screenW - 4, y + 10, ACCENT);
                ctx.drawTextWithShadow(tr, label, screenW - w - 8, y, ACCENT);
                y += 11;
            }
        }
    }
}