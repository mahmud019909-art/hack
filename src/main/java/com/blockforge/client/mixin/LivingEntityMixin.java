package com.blockforge.client.mixin;

import com.blockforge.client.BlockForgeClient;
import com.blockforge.client.module.movement.MovementModules.FrictionModule;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "slowMovement", at = @At("HEAD"), cancellable = true)
    private void blockforge$onSlowMovement(BlockState state, Vec3d multiplier, CallbackInfo ci) {
        FrictionModule friction = BlockForgeClient.MODULE_MANAGER.get(FrictionModule.class);
        if (friction != null && friction.isEnabled() && friction.noWebSlow.getValue()) {
            ci.cancel();
        }
    }
}