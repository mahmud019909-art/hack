package com.blockforge.client.mixin;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MinecraftClient.class)
public interface MinecraftClientAccessor {
    @Accessor("itemUseCooldown")
    int blockforge$getItemUseCooldown();

    @Accessor("itemUseCooldown")
    void blockforge$setItemUseCooldown(int cooldown);
}