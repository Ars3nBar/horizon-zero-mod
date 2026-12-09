package com.horizonzero;

import com.horizonzero.client.ColossusRenderer;
import com.horizonzero.entity.BaseColossusEntity;
import com.horizonzero.entity.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.entity.EntityType;

public class HorizonZeroClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        for (EntityType<? extends BaseColossusEntity> type : ModEntities.ALL_COLOSSI) {
            EntityRendererRegistry.register(type, ColossusRenderer::new);
        }
    }
}
