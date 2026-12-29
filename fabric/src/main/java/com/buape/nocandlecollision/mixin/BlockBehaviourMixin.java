package com.buape.nocandlecollision.mixin;

import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockBehaviour.class)
abstract class BlockBehaviourMixin {
    @Shadow @Final @Mutable protected boolean hasCollision;

    // Set this before Minecraft builds the per-state collision caches.
    @Inject(method = "<init>", at = @At("RETURN"))
    private void noCandleCollision$disableCollision(CallbackInfo ci) {
        if ((Object) this instanceof CandleBlock) {
            hasCollision = false;
        }
    }
}
