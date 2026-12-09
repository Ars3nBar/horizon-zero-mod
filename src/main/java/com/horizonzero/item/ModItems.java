package com.horizonzero.item;

import com.horizonzero.HorizonZeroMod;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class ModItems {
    public static final Item RADIO = registerItem("radio", new RadioItem(new Item.Settings().maxCount(1)));
    public static final Item CAMERA = registerItem("camera", new CameraItem(new Item.Settings().maxCount(1)));
    public static final Item RECORDER = registerItem("recorder", new RecorderItem(new Item.Settings().maxCount(1)));

    public static final Item PHOTO_EVIDENCE = registerItem("photo_evidence", new Item(new Item.Settings().maxCount(16)));
    public static final Item AUDIO_EVIDENCE = registerItem("audio_evidence", new Item(new Item.Settings().maxCount(16)));
    public static final Item FIELD_EVIDENCE = registerItem("field_evidence", new Item(new Item.Settings().maxCount(16)));

    public static final ItemGroup HORIZON_GROUP = Registry.register(
            Registries.ITEM_GROUP,
            Identifier.of(HorizonZeroMod.MOD_ID, "main"),
            FabricItemGroup.builder()
                    .displayName(Text.translatable("itemGroup.horizonzero.main"))
                    .icon(() -> new ItemStack(RADIO))
                    .entries((displayContext, entries) -> {
                        entries.add(RADIO);
                        entries.add(CAMERA);
                        entries.add(RECORDER);
                        entries.add(PHOTO_EVIDENCE);
                        entries.add(AUDIO_EVIDENCE);
                        entries.add(FIELD_EVIDENCE);
                    }).build()
    );

    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(HorizonZeroMod.MOD_ID, name), item);
    }

    public static void registerModItems() {
        HorizonZeroMod.LOGGER.info("Регистрация снаряжения оперативника...");
    }
}
