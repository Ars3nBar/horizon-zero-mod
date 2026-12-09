package com.horizonzero.world;

import com.horizonzero.entity.BaseColossusEntity;
import com.horizonzero.entity.ModEntities;
import com.horizonzero.item.ModItems;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;

public class WorldEventHandler {
    public static void register() {
        // 1. Генерация базы прямо перед игроком при первом заходе в мир
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.player;
            ServerWorld world = player.getServerWorld();
            HorizonState state = HorizonState.getServerState(world);

            if (!state.worldInitialized) {
                state.worldInitialized = true;
                BlockPos pPos = player.getBlockPos();

                BlockPos terminal = StructureBuilder.buildRadioStation(world, pPos);
                state.basePos = terminal;

                BlockPos planePos = pPos.add(220, 0, -180);
                BlockPos bunkerPos = pPos.add(-240, 0, 190);
                BlockPos convoyPos = pPos.add(150, 0, 230);

                StructureBuilder.buildCrashedPlane(world, planePos);
                DisasterStructures.buildRuinedBunker(world, bunkerPos);
                DisasterStructures.buildAbandonedConvoy(world, convoyPos);

                // Спавним по 1 экземпляру каждого из 10 гигантов ближе к базе (180–360 м)
                for (int i = 0; i < ModEntities.ALL_COLOSSI.size(); i++) {
                    EntityType<? extends BaseColossusEntity> type = ModEntities.ALL_COLOSSI.get(i);
                    double angle = (2 * Math.PI / ModEntities.ALL_COLOSSI.size()) * i;
                    double radius = 180.0 + (i * 18.0);
                    int cx = pPos.getX() + (int) (Math.cos(angle) * radius);
                    int cz = pPos.getZ() + (int) (Math.sin(angle) * radius);
                    int cy = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, cx, cz);

                    BaseColossusEntity colossus = type.create(world);
                    if (colossus != null) {
                        colossus.refreshPositionAndAngles(cx + 0.5, cy, cz + 0.5, (float) (i * 36), 0.0f);
                        world.spawnEntity(colossus);
                    }
                }
                state.markDirty();
            }

            // При входе выводим координаты станции и мест катастроф
            BlockPos bp = state.basePos;
            player.sendMessage(Text.literal("§6[СТАНЦИЯ «СЕВЕР-9»] §fКоординаты базы: §aX=" + bp.getX() + " Y=" + bp.getY() + " Z=" + bp.getZ()), false);
            player.sendMessage(Text.literal("§7Команды: §f/horizon base §7(на базу) | §f/horizon spawn 1..10 §7(призвать Колосса)"), false);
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

                    player.sendMessage(Text.literal("§6[АРХИВ СТАНЦИИ] §fДоклады: §a" + state.radioCount + "/10 §f| Фото: §b" + state.photoCount + "/10 §f| Звук: §e" + state.audioCount + "/10"), true);
                    return ActionResult.SUCCESS;
                }
            }
            return ActionResult.PASS;
        });
    }
}
