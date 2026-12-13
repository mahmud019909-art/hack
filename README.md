# BlockForge Client (Minecraft 1.21.11 Fabric)

Client-side utility mod generated from BlockForge Studio with 3D ClickGUI scrolling, EventBus, and JSON ConfigManager.

## Build the Mod JAR

1. Install **Java 21 (JDK 21)** and **Gradle** (or add a Gradle wrapper via `gradle wrapper`).
2. Inside this folder, run:
   ```bash
   gradle build
   ```
3. Find the compiled mod at:
   `build/libs/blockforge-client-1.0.0.jar`

## Install into Minecraft 1.21.11

1. Install **Fabric Loader** for Minecraft `1.21.11` and place **Fabric API** in `.minecraft/mods/`.
2. Copy `blockforge-client-1.0.0.jar` into `.minecraft/mods/`.
3. Optionally copy `config/blockforge-client.json` into `.minecraft/config/blockforge-client.json` to preserve your ClickGUI layout, keybinds, and theme.
4. Launch Minecraft and press **Right Shift** to open the 3D ClickGUI.