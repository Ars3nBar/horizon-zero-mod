package com.horizonzero.command;

import com.horizonzero.entity.BaseColossusEntity;
import com.horizonzero.entity.ModEntities;
import com.horizonzero.world.HorizonState;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.entity.EntityType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

public class HorizonCommand {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("horizon")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("base")
                        .executes(ctx -> {
                            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                            ServerWorld world = player.getServerWorld();
                            HorizonState state = HorizonState.getServerState(world);
                            BlockPos bp = state.basePos;
                            player.teleport(world, bp.getX() + 0.5, bp.getY() + 1.0, bp.getZ() - 2.0, 0, 0);
                            player.sendMessage(Text.literal("§a[ГОРИЗОНТ-0] Телепортация на станцию «Север-9»."), false);
                            return 1;
                        }))
                .then(CommandManager.literal("spawn")
                        .then(CommandManager.argument("id", IntegerArgumentType.integer(1, 10))
                                .executes(ctx -> {
                                    int id = IntegerArgumentType.getInteger(ctx, "id");
                                    ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                    ServerWorld world = player.getServerWorld();
                                    EntityType<? extends BaseColossusEntity> type = ModEntities.ALL_COLOSSI.get(id - 1);

                                    Vec3d look = player.getRotationVector();
                                    int sx = (int) (player.getX() + look.x * 120);
                                    int sz = (int) (player.getZ() + look.z * 120);
                                    int sy = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, sx, sz);

                                    BaseColossusEntity colossus = type.create(world);
                                    if (colossus != null) {
                                        colossus.refreshPositionAndAngles(sx + 0.5, sy, sz + 0.5, player.getYaw() + 180, 0);
                                        world.spawnEntity(colossus);
                                        player.sendMessage(Text.literal("§e[ГОРИЗОНТ-0] Призван объект: §f" + colossus.getAnomalyTitle()), false);
                                    }
                                    return 1;
                                }))));
    }
}
