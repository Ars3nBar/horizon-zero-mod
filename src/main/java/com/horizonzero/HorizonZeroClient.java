package com.horizonzero;

import com.horizonzero.client.ColossusRenderer;
import com.horizonzero.entity.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class HorizonZeroClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.COLOSSUS, ColossusRenderer::new);
    }
}
