package com.blockforge.client;

import com.blockforge.client.config.ConfigManager;
import com.blockforge.client.event.EventBus;
import com.blockforge.client.event.events.ClientEvents.ClientTickEvent;
import com.blockforge.client.event.events.ClientEvents.KeyPressEvent;
import com.blockforge.client.event.events.ClientEvents.RenderHudEvent;
import com.blockforge.client.gui.ClickGuiScreen;
import com.blockforge.client.gui.EspWorldRenderer;
import com.blockforge.client.gui.HudOverlayRenderer;
import com.blockforge.client.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class BlockForgeClient implements ClientModInitializer {
    public static final String MOD_ID = "blockforge";
    public static final EventBus EVENT_BUS = new EventBus();
    public static final ModuleManager MODULE_MANAGER = new ModuleManager();
    public static final ConfigManager CONFIG_MANAGER = new ConfigManager(MODULE_MANAGER);

    private static KeyBinding clickGuiKey;
    private static ClickGuiScreen clickGuiScreen;

    @Override
    public void onInitializeClient() {
        MODULE_MANAGER.registerAll();
        CONFIG_MANAGER.load();

        clickGuiScreen = new ClickGuiScreen(MODULE_MANAGER, CONFIG_MANAGER);
        EVENT_BUS.subscribe(new HudOverlayRenderer(MODULE_MANAGER));
        EVENT_BUS.subscribe(new EspWorldRenderer(MODULE_MANAGER));

        clickGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.blockforge.clickgui",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            KeyBinding.Category.create(Identifier.of(MOD_ID, "client"))
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;

            while (clickGuiKey.wasPressed()) {
                client.setScreen(client.currentScreen instanceof ClickGuiScreen ? null : clickGuiScreen);
            }

            EVENT_BUS.post(new ClientTickEvent(client));
        });

        // Minecraft 1.21.11 HudElementRegistry layered after vanilla hotbar/chat
        HudElementRegistry.attachElementAfter(
            VanillaHudElements.CHAT,
            Identifier.of(MOD_ID, "hud_overlay"),
            (drawContext, renderTickCounter) -> {
                MinecraftClient client = MinecraftClient.getInstance();
                if (client.player == null || client.options.hudHidden) return;
                EVENT_BUS.post(new RenderHudEvent(drawContext, renderTickCounter.getTickProgress(true)));
            }
        );

        Runtime.getRuntime().addShutdownHook(new Thread(CONFIG_MANAGER::save));
    }

    public static void onRawKeyPress(int keyCode, int action) {
        if (action != GLFW.GLFW_PRESS) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.currentScreen != null) return;

        KeyPressEvent event = new KeyPressEvent(keyCode);
        EVENT_BUS.post(event);
        if (!event.isCancelled()) {
            MODULE_MANAGER.handleKeyPress(keyCode);
        }
    }
}