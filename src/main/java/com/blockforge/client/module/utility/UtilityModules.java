package com.blockforge.client.module.utility;

import com.blockforge.client.event.EventBus;
import com.blockforge.client.event.events.ClientEvents.ClientTickEvent;
import com.blockforge.client.mixin.MinecraftClientAccessor;
import com.blockforge.client.module.Category;
import com.blockforge.client.module.Module;
import com.blockforge.client.setting.Setting.*;
import net.minecraft.block.BlockState;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.SwordItem;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.hit.BlockHitResult;
import org.lwjgl.glfw.GLFW;

public final class UtilityModules {
    private UtilityModules() {}

    public static class FastPlaceModule extends Module {
        private final NumberSetting delay = register(new NumberSetting("delay", "Use Delay", 0.0, 0.0, 4.0, 1.0));
        private final BooleanSetting blocksOnly = register(new BooleanSetting("blocksOnly", "Blocks Only", true));

        public FastPlaceModule() {
            super("FastPlace", "Reduces right-click block placement cooldown.", Category.UTILITY, GLFW.GLFW_KEY_P);
        }

        @EventBus.Subscribe
        public void onTick(ClientTickEvent event) {
            if (blocksOnly.getValue() && !(mc.player.getMainHandStack().getItem() instanceof BlockItem)) return;
            MinecraftClientAccessor accessor = (MinecraftClientAccessor) mc;
            int targetDelay = delay.getValue().intValue();
            if (accessor.blockforge$getItemUseCooldown() > targetDelay) {
                accessor.blockforge$setItemUseCooldown(targetDelay);
            }
        }
    }

    public static class AutoToolModule extends Module {
        private final BooleanSetting switchBack = register(new BooleanSetting("switchBack", "Restore Slot", true));
        private int previousSlot = -1;

        public AutoToolModule() {
            super("AutoTool", "Selects optimal hotbar tool for mined block.", Category.UTILITY, GLFW.GLFW_KEY_T);
        }

        @EventBus.Subscribe
        public void onTick(ClientTickEvent event) {
            if (!mc.options.attackKey.isPressed() || !(mc.crosshairTarget instanceof BlockHitResult hit)) {
                if (switchBack.getValue() && previousSlot != -1) {
                    mc.player.getInventory().setSelectedSlot(previousSlot);
                    previousSlot = -1;
                }
                return;
            }
            BlockState state = mc.world.getBlockState(hit.getBlockPos());
            int currentSlot = mc.player.getInventory().getSelectedSlot();
            int bestSlot = currentSlot;
            float bestSpeed = 1.0f;
            for (int i = 0; i < 9; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                float speed = stack.getMiningSpeedMultiplier(state);
                if (speed > bestSpeed) {
                    bestSpeed = speed;
                    bestSlot = i;
                }
            }
            if (bestSlot != currentSlot) {
                if (previousSlot == -1) previousSlot = currentSlot;
                mc.player.getInventory().setSelectedSlot(bestSlot);
            }
        }
    }

    public static class InventoryManagerModule extends Module {
        private final NumberSetting delayMs = register(new NumberSetting("delayMs", "Slot Delay", 90.0, 20.0, 250.0, 10.0));
        private final NumberSetting swordSlot = register(new NumberSetting("swordSlot", "Sword Slot", 1.0, 1.0, 9.0, 1.0));
        private final NumberSetting pickSlot = register(new NumberSetting("pickSlot", "Pickaxe Slot", 2.0, 1.0, 9.0, 1.0));
        private long lastActionMs = 0L;

        public InventoryManagerModule() {
            super("InventoryManager", "Sorts hotbar slots and equips best armor.", Category.UTILITY, GLFW.GLFW_KEY_I);
        }

        @EventBus.Subscribe
        public void onTick(ClientTickEvent event) {
            if (!(mc.currentScreen instanceof InventoryScreen)) return;
            long now = System.currentTimeMillis();
            if (now - lastActionMs < delayMs.getValue()) return;

            int targetSword = swordSlot.getValue().intValue() - 1;
            int targetPick = pickSlot.getValue().intValue() - 1;

            for (int slot = 9; slot < 36; slot++) {
                ItemStack stack = mc.player.getInventory().getStack(slot);
                if (stack.isEmpty()) continue;
                if (stack.getItem() instanceof SwordItem && !(mc.player.getInventory().getStack(targetSword).getItem() instanceof SwordItem)) {
                    mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot, targetSword, SlotActionType.SWAP, mc.player);
                    lastActionMs = now;
                    return;
                }
                if (stack.getItem() instanceof PickaxeItem && !(mc.player.getInventory().getStack(targetPick).getItem() instanceof PickaxeItem)) {
                    mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot, targetPick, SlotActionType.SWAP, mc.player);
                    lastActionMs = now;
                    return;
                }
            }
        }
    }
}