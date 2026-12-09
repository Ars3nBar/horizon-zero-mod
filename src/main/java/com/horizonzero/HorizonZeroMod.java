package com.horizonzero;

import com.horizonzero.command.HorizonCommand;
import com.horizonzero.entity.ModEntities;
import com.horizonzero.item.ModItems;
import com.horizonzero.item.RecorderItem;
import com.horizonzero.world.WorldEventHandler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HorizonZeroMod implements ModInitializer {
    public static final String MOD_ID = "horizonzero";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Запуск протокола Горизонт-0 v1.1...");
        ModItems.registerModItems();
        ModEntities.registerModEntities();
        WorldEventHandler.register();

        ServerTickEvents.END_SERVER_TICK.register(RecorderItem::tickRecorders);
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            HorizonCommand.register(dispatcher);
        });
    }
}
