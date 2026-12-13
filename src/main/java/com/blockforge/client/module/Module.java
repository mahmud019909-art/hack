package com.blockforge.client.module;

import com.blockforge.client.BlockForgeClient;
import com.blockforge.client.setting.Setting;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Module {
    protected final MinecraftClient mc = MinecraftClient.getInstance();

    private final String name;
    private final String description;
    private final Category category;
    private final List<Setting<?>> settings = new ArrayList<>();

    private boolean enabled;
    private int keybind;

    protected Module(String name, String description, Category category, int defaultKeybind) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.keybind = defaultKeybind;
    }

    protected <T extends Setting<?>> T register(T setting) {
        settings.add(setting);
        return setting;
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public void setEnabled(boolean state) {
        if (this.enabled == state) return;
        this.enabled = state;
        if (state) {
            BlockForgeClient.EVENT_BUS.subscribe(this);
            onEnable();
        } else {
            BlockForgeClient.EVENT_BUS.unsubscribe(this);
            onDisable();
        }
    }

    protected void onEnable() {}
    protected void onDisable() {}

    public String getHudSuffix() { return ""; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public boolean isEnabled() { return enabled; }
    public int getKeybind() { return keybind; }
    public void setKeybind(int keybind) { this.keybind = keybind; }
    public List<Setting<?>> getSettings() { return Collections.unmodifiableList(settings); }

    public String getKeyName() {
        if (keybind <= 0) return "NONE";
        String name = GLFW.glfwGetKeyName(keybind, 0);
        return name != null ? name.toUpperCase() : "KEY_" + keybind;
    }
}