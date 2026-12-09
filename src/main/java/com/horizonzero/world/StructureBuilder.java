package com.horizonzero.world;

import com.horizonzero.item.ModItems;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;

public class StructureBuilder {

    public static BlockPos buildRadioStation(ServerWorld world, BlockPos spawn) {
        BlockPos base = spawn.add(14, 0, 14);
        int groundY = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, base.getX(), base.getZ());
        base = new BlockPos(base.getX(), groundY, base.getZ());

        // Фундамент 15x15 и очистка площадки
        for (int x = -7; x <= 7; x++) {
            for (int z = -7; z <= 7; z++) {
                for (int y = -3; y < 0; y++) {
                    world.setBlockState(base.add(x, y, z), Blocks.STONE_BRICKS.getDefaultState());
                }
                for (int y = 0; y <= 10; y++) {
                    world.setBlockState(base.add(x, y, z), Blocks.AIR.getDefaultState());
                }
                world.setBlockState(base.add(x, 0, z), Blocks.POLISHED_ANDESITE.getDefaultState());
            }
        }

        // Стены станции (13x13, высота 5 блоков)
        for (int y = 1; y <= 5; y++) {
            for (int x = -6; x <= 6; x++) {
                for (int z = -6; z <= 6; z++) {
                    boolean isWall = (x == -6 || x == 6 || z == -6 || z == 6);
                    if (isWall) {
                        if (y == 3 && (x % 3 == 0 || z % 3 == 0)) {
                            world.setBlockState(base.add(x, y, z), Blocks.TINTED_GLASS.getDefaultState());
                        } else {
                            world.setBlockState(base.add(x, y, z), Blocks.GRAY_CONCRETE.getDefaultState());
                        }
                    }
                }
            }
        }

        // Крыша с бортиком
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                world.setBlockState(base.add(x, 6, z), Blocks.SMOOTH_STONE_SLAB.getDefaultState());
            }
        }

        // Вход и освещение
        world.setBlockState(base.add(0, 1, -6), Blocks.AIR.getDefaultState());
        world.setBlockState(base.add(0, 2, -6), Blocks.AIR.getDefaultState());
        world.setBlockState(base.add(-4, 5, -4), Blocks.REDSTONE_LAMP.getDefaultState());
        world.setBlockState(base.add(-4, 6, -4), Blocks.REDSTONE_BLOCK.getDefaultState());
        world.setBlockState(base.add(4, 5, 4), Blocks.REDSTONE_LAMP.getDefaultState());
        world.setBlockState(base.add(4, 6, 4), Blocks.REDSTONE_BLOCK.getDefaultState());

        // Радиовышка на углу станции (+17 блоков)
        for (int y = 6; y <= 22; y++) {
            world.setBlockState(base.add(5, y, 5), Blocks.IRON_BARS.getDefaultState());
        }
        world.setBlockState(base.add(5, 23, 5), Blocks.REDSTONE_BLOCK.getDefaultState());

        // Терминал сдачи архива (Изумрудный блок)
        BlockPos terminalPos = base.add(0, 1, 4);
        world.setBlockState(terminalPos, Blocks.EMERALD_BLOCK.getDefaultState());
        world.setBlockState(base.add(-1, 1, 4), Blocks.IRON_BLOCK.getDefaultState());
        world.setBlockState(base.add(1, 1, 4), Blocks.IRON_BLOCK.getDefaultState());
        world.setBlockState(base.add(0, 2, 4), Blocks.LIGHTNING_ROD.getDefaultState());

        // Жилой отсек
        world.setBlockState(base.add(-5, 1, 4), Blocks.FURNACE.getDefaultState());
        world.setBlockState(base.add(-5, 1, 3), Blocks.CRAFTING_TABLE.getDefaultState());
        world.setBlockState(base.add(4, 1, -4), Blocks.RED_BED.getDefaultState());

        // Сундук со снаряжением
        BlockPos chestPos = base.add(-3, 1, 4);
        world.setBlockState(chestPos, Blocks.CHEST.getDefaultState());
        if (world.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            chest.setStack(0, DisasterStructures.createInstructionBook());
            chest.setStack(1, new ItemStack(ModItems.RADIO));
            chest.setStack(2, new ItemStack(ModItems.CAMERA));
            chest.setStack(3, new ItemStack(ModItems.RECORDER));
            chest.setStack(4, new ItemStack(Items.SPYGLASS));
            chest.setStack(5, new ItemStack(Items.COOKED_BEEF, 24));
            chest.setStack(6, new ItemStack(Items.TORCH, 32));
        }

        return terminalPos;
    }

    public static void buildCrashedPlane(ServerWorld world, BlockPos center) {
        int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, center.getX(), center.getZ());
        BlockPos p = new BlockPos(center.getX(), y, center.getZ());

        // Фюзеляж транспортного самолёта (длина 42 блока)
        for (int z = -20; z <= 22; z++) {
            int radius = (z > 15) ? 2 : (z < -14 ? 2 : 3);
            int tiltY = z / 8;
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dy = 0; dy <= radius * 2; dy++) {
                    boolean shell = (Math.abs(dx) == radius || dy == 0 || dy == radius * 2);
                    if (shell && !(z == 5 && Math.abs(dx) <= 1 && dy <= 3)) {
                        world.setBlockState(p.add(dx, dy + tiltY, z), Blocks.LIGHT_GRAY_CONCRETE.getDefaultState());
                    } else {
                        world.setBlockState(p.add(dx, dy + tiltY, z), Blocks.AIR.getDefaultState());
                    }
                }
            }
        }

        // Левое крыло и дымящийся двигатель
        for (int wingX = 4; wingX <= 22; wingX++) {
            for (int wz = -2; wz <= 3; wz++) {
                world.setBlockState(p.add(wingX, 3, wz), Blocks.IRON_BLOCK.getDefaultState());
            }
        }
        world.setBlockState(p.add(10, 2, -3), Blocks.CAMPFIRE.getDefaultState());

        // Оторванное правое крыло в стороне
        for (int wingX = -26; wingX <= -11; wingX++) {
            for (int wz = 6; wz <= 10; wz++) {
                world.setBlockState(p.add(wingX, 1, wz), Blocks.IRON_BLOCK.getDefaultState());
            }
        }
        world.setBlockState(p.add(-14, 1, 7), Blocks.CAMPFIRE.getDefaultState());

        // Кабина пилотов и чёрный ящик (4 физические улики)
        BlockPos lootChest = p.add(0, 3, 18);
        world.setBlockState(lootChest, Blocks.CHEST.getDefaultState());
        if (world.getBlockEntity(lootChest) instanceof ChestBlockEntity chest) {
            chest.setStack(0, new ItemStack(ModItems.FIELD_EVIDENCE, 4));
            chest.setStack(1, DisasterStructures.createPilotLogBook());
            chest.setStack(2, new ItemStack(Items.GOLDEN_APPLE, 2));
        }
    }
}
