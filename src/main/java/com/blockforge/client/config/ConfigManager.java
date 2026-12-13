package com.blockforge.client.config;

import com.blockforge.client.module.Category;
import com.blockforge.client.module.Module;
import com.blockforge.client.module.ModuleManager;
import com.blockforge.client.setting.Setting;
import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;

public class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path configPath = FabricLoader.getInstance().getConfigDir().resolve("blockforge-client.json");
    private final ModuleManager moduleManager;

    private String activeThemeId = "obsidian-indigo";
    private final Map<Category, int[]> panelCoords = new EnumMap<>(Category.class);

    public ConfigManager(ModuleManager moduleManager) {
        this.moduleManager = moduleManager;
        for (Category cat : Category.values()) {
            panelCoords.put(cat, new int[]{cat.getDefaultX(), cat.getDefaultY(), 0});
        }
    }

    public void save() {
        JsonObject root = new JsonObject();
        root.addProperty("formatVersion", 1);
        root.addProperty("themeId", activeThemeId);

        JsonObject panelsJson = new JsonObject();
        panelCoords.forEach((cat, coords) -> {
            JsonObject p = new JsonObject();
            p.addProperty("x", coords[0]);
            p.addProperty("y", coords[1]);
            p.addProperty("collapsed", coords[2] == 1);
            panelsJson.add(cat.getDisplayName(), p);
        });
        root.add("panels", panelsJson);

        JsonObject modulesJson = new JsonObject();
        for (Module module : moduleManager.getAll()) {
            JsonObject modObj = new JsonObject();
            modObj.addProperty("enabled", module.isEnabled());
            modObj.addProperty("keybind", module.getKeybind());

            JsonObject settingsObj = new JsonObject();
            for (Setting<?> setting : module.getSettings()) {
                if (setting instanceof Setting.BooleanSetting b) settingsObj.addProperty(b.getId(), b.getValue());
                else if (setting instanceof Setting.NumberSetting n) settingsObj.addProperty(n.getId(), n.getValue());
                else if (setting instanceof Setting.ModeSetting m) settingsObj.addProperty(m.getId(), m.getValue());
            }
            modObj.add("settings", settingsObj);
            modulesJson.add(module.getName(), modObj);
        }
        root.add("modules", modulesJson);

        try {
            Files.createDirectories(configPath.getParent());
            Files.writeString(configPath, GSON.toJson(root));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void load() {
        if (!Files.exists(configPath)) {
            save();
            return;
        }
        try {
            JsonObject root = JsonParser.parseString(Files.readString(configPath)).getAsJsonObject();
            if (root.has("themeId")) activeThemeId = root.get("themeId").getAsString();

            if (root.has("panels")) {
                JsonObject panelsJson = root.getAsJsonObject("panels");
                for (Category cat : Category.values()) {
                    if (!panelsJson.has(cat.getDisplayName())) continue;
                    JsonObject p = panelsJson.getAsJsonObject(cat.getDisplayName());
                    panelCoords.put(cat, new int[]{
                        p.get("x").getAsInt(),
                        p.get("y").getAsInt(),
                        p.get("collapsed").getAsBoolean() ? 1 : 0
                    });
                }
            }

            if (root.has("modules")) {
                JsonObject modulesJson = root.getAsJsonObject("modules");
                for (Module module : moduleManager.getAll()) {
                    if (!modulesJson.has(module.getName())) continue;
                    JsonObject modObj = modulesJson.getAsJsonObject(module.getName());
                    module.setKeybind(modObj.get("keybind").getAsInt());
                    module.setEnabled(modObj.get("enabled").getAsBoolean());

                    if (modObj.has("settings")) {
                        JsonObject settingsObj = modObj.getAsJsonObject("settings");
                        for (Setting<?> setting : module.getSettings()) {
                            if (!settingsObj.has(setting.getId())) continue;
                            JsonElement el = settingsObj.get(setting.getId());
                            if (setting instanceof Setting.BooleanSetting b) b.setValue(el.getAsBoolean());
                            else if (setting instanceof Setting.NumberSetting n) n.setValue(el.getAsDouble());
                            else if (setting instanceof Setting.ModeSetting m) m.setValue(el.getAsString());
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public int[] getPanelState(Category category) { return panelCoords.get(category); }
    public String getActiveThemeId() { return activeThemeId; }
    public void setActiveThemeId(String themeId) { this.activeThemeId = themeId; }
}