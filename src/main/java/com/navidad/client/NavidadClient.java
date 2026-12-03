package com.navidad.client;

import com.navidad.ShakePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.EntityType;

public class NavidadClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(ShakePayload.TYPE,
                (payload, context) -> ScreenShake.start(payload.ticks(), payload.strength()));
        ClientTickEvents.END_CLIENT_TICK.register(ScreenShake::tick);

        EntityModelLayerRegistry.registerModelLayer(XmasModels.LAYER, XmasModels::create);

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (type == EntityType.ZOMBIE || type == EntityType.SKELETON || type == EntityType.CREEPER) {
                agregar(renderer, helper, context);
            }
        });
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void agregar(LivingEntityRenderer renderer,
                                LivingEntityFeatureRendererRegistrationCallback.RegistrationHelper helper,
                                EntityRendererProvider.Context context) {
        helper.register(new XmasLayer(renderer, context.getModelSet().bakeLayer(XmasModels.LAYER)));
    }
}
