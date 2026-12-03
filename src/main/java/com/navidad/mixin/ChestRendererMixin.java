package com.navidad.mixin;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Todos los cofres usan siempre la textura de cofre de regalo (la de Navidad). */
@Mixin(ChestRenderer.class)
public abstract class ChestRendererMixin {
    @Shadow
    private boolean xmasTextures;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void navidad$siempreRegalo(BlockEntityRendererProvider.Context context, CallbackInfo ci) {
        this.xmasTextures = true;
    }
}
