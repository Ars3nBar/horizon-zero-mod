package com.horizonzero.world;

import com.horizonzero.entity.BaseColossusEntity;
import com.horizonzero.entity.ModEntities;
import com.horizonzero.item.ModItems;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.entity.EntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

public class WorldEventHandler {
    public static void register() {
        // 1. Однократная генерация базы, катастроф и 10 Колоссов при загрузке мира
        ServerWorldEvents.LOAD.register((server, world) -> {
            if (world.getRegistryKey() != World.OVERWORLD) return;

            HorizonState state = HorizonState.getServerState(world);
            if (!state.worldInitialized) {
                state.worldInitialized = true;
                BlockPos spawn = world.getSpawnPos();

                // Строим базу и 3 сюжетные локации с физическими уликами
                BlockPos terminal = StructureBuilder.buildRadioStation(world, spawn);
                state.basePos = terminal;

                StructureBuilder.buildCrashedPlane(world, spawn.add(260, 0, -220));
                DisasterStructures.buildRuinedBunker(world, spawn.add(-310, 0, 240));
                DisasterStructures.buildAbandonedConvoy(world, spawn.add(180, 0, 290));

                // Спавним ровно по 1 экземпляру каждого из 10 гигантских Колоссов по кругу от базы
                for (int i = 0; i < ModEntities.ALL_COLOSSI.size(); i++) {
                    EntityType<? extends BaseColossusEntity> type = ModEntities.ALL_COLOSSI.get(i);
                    double angle = (2 * Math.PI / ModEntities.ALL_COLOSSI.size()) * i;
                    double radius = 320.0 + (i * 45.0);
                    int cx = spawn.getX() + (int) (Math.cos(angle) * radius);
                    int cz = spawn.getZ() + (int) (Math.sin(angle) * radius);
                    int cy = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, cx, cz);

                    BaseColossusEntity colossus = type.create(world);
                    if (colossus != null) {
                        colossus.refreshPositionAndAngles(cx + 0.5, cy, cz + 0.5, (float) (i * 36), 0.0f);
                        world.spawnEntity(colossus);
                    }
                }
                state.markDirty();
            }
        });

        // 2. Сдача фотографий и аудиозаписей в Изумрудный Терминал на базе
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (!world.isClient && world instanceof ServerWorld serverWorld) {
                HorizonState state = HorizonState.getServerState(serverWorld);
                BlockPos clicked = hitResult.getBlockPos();

                if (clicked.equals(state.basePos)) {
                    ItemStack stack = player.getStackInHand(hand);

                    if (stack.isOf(ModItems.PHOTO_EVIDENCE)) {
                        if (state.photoCount < 10) {
                            stack.decrement(1);
                            state.addPhotoEvidence();
                            world.playSound(null, clicked, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.BLOCKS, 1.0f, 1.2f);
                            player.sendMessage(Text.literal("§b[ТЕРМИНАЛ] Снимок загружен в архив! (" + state.photoCount + "/10)"), false);
                            state.checkCompletion(serverWorld);
                        } else {
                            player.sendMessage(Text.literal("§a[ТЕРМИНАЛ] Все 10 снимков уже загружены!"), true);
                        }
                        return ActionResult.SUCCESS;
                    }

                    if (stack.isOf(ModItems.AUDIO_EVIDENCE)) {
                        if (state.audioCount < 10) {
                            stack.decrement(1);
                            state.addAudioEvidence();
                            world.playSound(null, clicked, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.BLOCKS, 1.0f, 0.8f);
                            player.sendMessage(Text.literal("§e[ТЕРМИНАЛ] Аудиозапись загружена в архив! (" + state.audioCount + "/10)"), false);
                            state.checkCompletion(serverWorld);
                        } else {
                            player.sendMessage(Text.literal("§a[ТЕРМИНАЛ] Все 10 аудиозаписей уже загружены!"), true);
                        }
                        return ActionResult.SUCCESS;
                    }

                    // Если нажать по терминалу пустой рукой — покажет общий прогресс
                    player.sendMessage(Text.literal("§6[АРХИВ СТАНЦИИ] §fФото: §b" + state.photoCount + "/10 §f| Звук: §e" + state.audioCount + "/10 §f| Рация: §a" + state.radioCount + "/10"), true);
                    return ActionResult.SUCCESS;
                }
            }
            return ActionResult.PASS;
        });
    }
}
