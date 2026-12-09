package com.horizonzero.entity;

import com.horizonzero.HorizonZeroMod;
import com.horizonzero.entity.colossi.*;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import java.util.List;

public class ModEntities {
    public static final EntityType<WandererEntity> WANDERER = register("wanderer", WandererEntity::new, 24.0f, 320.0f);
    public static final EntityType<ZenithEyeEntity> ZENITH_EYE = register("zenith_eye", ZenithEyeEntity::new, 90.0f, 35.0f);
    public static final EntityType<SilentIdolEntity> SILENT_IDOL = register("silent_idol", SilentIdolEntity::new, 36.0f, 260.0f);
    public static final EntityType<VoidArkEntity> VOID_ARK = register("void_ark", VoidArkEntity::new, 110.0f, 140.0f);
    public static final EntityType<AbyssBeaconEntity> ABYSS_BEACON = register("abyss_beacon", AbyssBeaconEntity::new, 28.0f, 420.0f);
    public static final EntityType<SkyLeviathanEntity> SKY_LEVIATHAN = register("sky_leviathan", SkyLeviathanEntity::new, 35.0f, 45.0f);
    public static final EntityType<PerimeterKeeperEntity> PERIMETER_KEEPER = register("perimeter_keeper", PerimeterKeeperEntity::new, 22.0f, 290.0f);
    public static final EntityType<SilenceSphereEntity> SILENCE_SPHERE = register("silence_sphere", SilenceSphereEntity::new, 120.0f, 120.0f);
    public static final EntityType<SpireEntity> SPIRE = register("spire", SpireEntity::new, 18.0f, 650.0f);
    public static final EntityType<EntityZeroEntity> ENTITY_ZERO = register("entity_zero", EntityZeroEntity::new, 45.0f, 500.0f);

    public static final List<EntityType<? extends BaseColossusEntity>> ALL_COLOSSI = List.of(
            WANDERER, ZENITH_EYE, SILENT_IDOL, VOID_ARK, ABYSS_BEACON,
            SKY_LEVIATHAN, PERIMETER_KEEPER, SILENCE_SPHERE, SPIRE, ENTITY_ZERO
    );

    private static <T extends BaseColossusEntity> EntityType<T> register(String name, EntityType.EntityFactory<T> factory, float width, float height) {
        EntityType<T> type = Registry.register(
                Registries.ENTITY_TYPE,
                Identifier.of(HorizonZeroMod.MOD_ID, name),
                EntityType.Builder.create(factory, SpawnGroup.MONSTER)
                        .dimensions(width, height)
                        .maxTrackingRange(64)
                        .build()
        );
        FabricDefaultAttributeRegistry.register(type, BaseColossusEntity.createColossusAttributes());
        return type;
    }

    public static void registerModEntities() {
        HorizonZeroMod.LOGGER.info("Регистрация 10 гигантских Колоссов...");
    }
}

