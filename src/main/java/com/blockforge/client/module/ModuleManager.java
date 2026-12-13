package com.blockforge.client.module;

import com.blockforge.client.module.combat.*;
import com.blockforge.client.module.movement.*;
import com.blockforge.client.module.render.*;
import com.blockforge.client.module.utility.*;

import java.util.*;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();
    private final Map<Class<? extends Module>, Module> byClass = new LinkedHashMap<>();

    public void registerAll() {
        // Combat
        add(new AutoClickerModule());
        add(new AimAssistModule());
        add(new ReachModule());

        // Movement
        add(new AutoSprintModule());
        add(new SpeedModule());
        add(new FlyModule());
        add(new FrictionModule());

        // Render
        add(new FullbrightModule());
        add(new EspModule());
        add(new HudModule());

        // Utility
        add(new FastPlaceModule());
        add(new AutoToolModule());
        add(new InventoryManagerModule());
    }

    private void add(Module module) {
        modules.add(module);
        byClass.put(module.getClass(), module);
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T get(Class<T> clazz) {
        return (T) byClass.get(clazz);
    }

    public List<Module> getAll() {
        return Collections.unmodifiableList(modules);
    }

    public List<Module> getByCategory(Category category) {
        return modules.stream().filter(m -> m.getCategory() == category).toList();
    }

    public List<Module> getEnabled() {
        return modules.stream().filter(Module::isEnabled).toList();
    }

    public void handleKeyPress(int keyCode) {
        if (keyCode <= 0) return;
        for (Module module : modules) {
            if (module.getKeybind() == keyCode) {
                module.toggle();
            }
        }
    }
}