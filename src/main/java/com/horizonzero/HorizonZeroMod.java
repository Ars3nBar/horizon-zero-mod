package com.horizonzero;

import com.horizonzero.entity.ModEntities;
import com.horizonzero.item.ModItems;
import com.horizonzero.world.WorldEventHandler;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HorizonZeroMod implements ModInitializer {
    public static final String MOD_ID = "horizonzero";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Запуск протокола Горизонт-0...");
        ModItems.registerModItems();
        ModEntities.registerModEntities();
        WorldEventHandler.register();
    }
}
