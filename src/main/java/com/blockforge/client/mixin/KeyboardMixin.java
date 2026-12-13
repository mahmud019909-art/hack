package com.blockforge.client.mixin;

import com.blockforge.client.BlockForgeClient;
import net.minecraft.client.Keyboard;
import net.minecraft.client.input.KeyInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
public class KeyboardMixin {
    @Inject(method = "onKey", at = @At("HEAD"))
    private void blockforge$onKey(long window, int action, KeyInput input, CallbackInfo ci) {
        BlockForgeClient.onRawKeyPress(input.key(), action);
    }
}