package com.blockforge.client.gui;

import com.blockforge.client.config.ConfigManager;
import com.blockforge.client.module.Category;
import com.blockforge.client.module.Module;
import com.blockforge.client.module.ModuleManager;
import com.blockforge.client.setting.Setting;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

public class ClickGuiScreen extends Screen {
    private static final int PANEL_WIDTH = 132;
    private static final int HEADER_HEIGHT = 20;
    private static final int MODULE_HEIGHT = 16;
    private static final int ACCENT_COLOR = 0xFF6366F1; // Obsidian Indigo
    private static final int SECONDARY_COLOR = 0xFF818CF8;

    private final ModuleManager moduleManager;
    private final ConfigManager configManager;
    private final Set<Module> expandedModules = new HashSet<>();

    private Category draggingCategory = null;
    private int dragOffsetX, dragOffsetY;
    private Module listeningKeybindModule = null;
    private Setting.NumberSetting draggingSlider = null;
    private int sliderOriginX;

    // 3D scroll animation state
    private float targetScroll = 0.0f;
    private float currentScroll = 0.0f;
    private float scrollVelocity = 0.0f;

    public ClickGuiScreen(ModuleManager moduleManager, ConfigManager configManager) {
        super(Text.literal("BlockForge ClickGUI"));
        this.moduleManager = moduleManager;
        this.configManager = configManager;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        targetScroll = MathHelper.clamp(targetScroll + (float) (verticalAmount * 22.0), -180.0f, 180.0f);
        scrollVelocity = (float) (verticalAmount * 8.0);
        return true;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x880B0E14);

        // Smooth frame-rate independent 3D scroll damping
        float prevScroll = currentScroll;
        currentScroll = MathHelper.lerp(Math.min(1.0f, delta * 0.35f), currentScroll, targetScroll);
        scrollVelocity = MathHelper.lerp(Math.min(1.0f, delta * 0.25f), scrollVelocity, currentScroll - prevScroll);

        float centerX = width * 0.5f;
        float centerY = height * 0.5f;

        for (Category category : Category.values()) {
            int[] state = configManager.getPanelState(category);
            int px = state[0];
            int py = state[1] + Math.round(currentScroll * 0.45f);
            boolean collapsed = state[2] == 1;

            if (draggingCategory == category) {
                px = mouseX - dragOffsetX;
                py = mouseY - dragOffsetY - Math.round(currentScroll * 0.45f);
                state[0] = px;
                state[1] = py;
                py = state[1] + Math.round(currentScroll * 0.45f);
            }

            // 3D depth foreshortening & scroll-driven tilt in 1.21.11 Matrix3x2fStack
            float panelCenterX = px + PANEL_WIDTH * 0.5f;
            float panelCenterY = py + HEADER_HEIGHT * 0.5f;
            float normX = (panelCenterX - centerX) / Math.max(1.0f, centerX);
            float depthScale = MathHelper.clamp(1.0f + (currentScroll * 0.00055f) - Math.abs(normX) * 0.03f, 0.88f, 1.08f);
            float perspectiveShearY = MathHelper.clamp(scrollVelocity * 0.008f * normX, -0.045f, 0.045f);

            var matrices = ctx.getMatrices();
            matrices.pushMatrix();
            matrices.translate(panelCenterX, panelCenterY);
            matrices.scale(depthScale, depthScale);
            matrices.translate(-panelCenterX, -panelCenterY + perspectiveShearY * 18.0f);

            // Panel header
            ctx.fill(px, py, px + PANEL_WIDTH, py + HEADER_HEIGHT, 0xF0121620);
            ctx.fill(px, py + HEADER_HEIGHT - 1, px + PANEL_WIDTH, py + HEADER_HEIGHT, ACCENT_COLOR);
            ctx.drawTextWithShadow(textRenderer, category.getDisplayName(), px + 8, py + 6, 0xFFFFFFFF);

            if (!collapsed) {
                int yCursor = py + HEADER_HEIGHT;
                for (Module module : moduleManager.getByCategory(category)) {
                    int bg = module.isEnabled() ? (ACCENT_COLOR & 0x33FFFFFF) | 0x26000000 : 0xEB10141D;
                    ctx.fill(px, yCursor, px + PANEL_WIDTH, yCursor + MODULE_HEIGHT, bg);
                    int textColor = module.isEnabled() ? SECONDARY_COLOR : 0xFFCBD5E1;
                    ctx.drawTextWithShadow(textRenderer, module.getName(), px + 8, yCursor + 4, textColor);

                    String bindLabel = listeningKeybindModule == module ? "[...]" : "[" + module.getKeyName() + "]";
                    ctx.drawTextWithShadow(textRenderer, bindLabel, px + PANEL_WIDTH - textRenderer.getWidth(bindLabel) - 6, yCursor + 4, 0xFF64748B);
                    yCursor += MODULE_HEIGHT;

                    if (expandedModules.contains(module)) {
                        for (Setting<?> setting : module.getSettings()) {
                            ctx.fill(px, yCursor, px + PANEL_WIDTH, yCursor + 14, 0xF50B0E14);
                            if (setting instanceof Setting.NumberSetting num) {
                                double ratio = (num.getValue() - num.getMin()) / (num.getMax() - num.getMin());
                                ctx.fill(px + 4, yCursor + 1, px + 4 + (int) ((PANEL_WIDTH - 8) * ratio), yCursor + 13, ACCENT_COLOR & 0x55FFFFFF);
                                if (draggingSlider == num) {
                                    double pct = Math.max(0.0, Math.min(1.0, (mouseX - sliderOriginX) / (double) (PANEL_WIDTH - 8)));
                                    num.setValue(num.getMin() + pct * (num.getMax() - num.getMin()));
                                }
                                ctx.drawTextWithShadow(textRenderer, num.getName() + ": " + num.getValue(), px + 8, yCursor + 3, 0xFFE2E8F0);
                            } else if (setting instanceof Setting.BooleanSetting bool) {
                                String val = bool.getValue() ? "ON" : "OFF";
                                ctx.drawTextWithShadow(textRenderer, bool.getName() + " [" + val + "]", px + 8, yCursor + 3, bool.getValue() ? SECONDARY_COLOR : 0xFF94A3B8);
                            } else if (setting instanceof Setting.ModeSetting mode) {
                                ctx.drawTextWithShadow(textRenderer, mode.getName() + ": " + mode.getValue(), px + 8, yCursor + 3, 0xFFE2E8F0);
                            }
                            yCursor += 14;
                        }
                    }
                }
            }

            matrices.popMatrix();
        }
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();

        for (Category category : Category.values()) {
            int[] state = configManager.getPanelState(category);
            int px = state[0];
            int py = state[1] + Math.round(currentScroll * 0.45f);

            if (mouseX >= px && mouseX <= px + PANEL_WIDTH && mouseY >= py && mouseY <= py + HEADER_HEIGHT) {
                if (button == 0) {
                    draggingCategory = category;
                    dragOffsetX = (int) mouseX - px;
                    dragOffsetY = (int) mouseY - py;
                } else if (button == 1) {
                    state[2] = state[2] == 1 ? 0 : 1;
                }
                return true;
            }
            if (state[2] == 1) continue;

            int yCursor = py + HEADER_HEIGHT;
            for (Module module : moduleManager.getByCategory(category)) {
                if (mouseX >= px && mouseX <= px + PANEL_WIDTH && mouseY >= yCursor && mouseY <= yCursor + MODULE_HEIGHT) {
                    if (button == 0) module.toggle();
                    else if (button == 1) {
                        if (!expandedModules.add(module)) expandedModules.remove(module);
                    } else if (button == 2) {
                        listeningKeybindModule = module;
                    }
                    return true;
                }
                yCursor += MODULE_HEIGHT;
                if (expandedModules.contains(module)) {
                    for (Setting<?> setting : module.getSettings()) {
                        if (mouseX >= px && mouseX <= px + PANEL_WIDTH && mouseY >= yCursor && mouseY <= yCursor + 14) {
                            if (setting instanceof Setting.BooleanSetting b) b.toggle();
                            else if (setting instanceof Setting.ModeSetting m) m.cycle();
                            else if (setting instanceof Setting.NumberSetting n) {
                                draggingSlider = n;
                                sliderOriginX = px + 4;
                            }
                            return true;
                        }
                        yCursor += 14;
                    }
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseReleased(Click click) {
        draggingCategory = null;
        draggingSlider = null;
        return super.mouseReleased(click);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (listeningKeybindModule != null) {
            int keyCode = input.key();
            listeningKeybindModule.setKeybind(keyCode == GLFW.GLFW_KEY_ESCAPE ? 0 : keyCode);
            listeningKeybindModule = null;
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void close() {
        configManager.save();
        super.close();
    }
}