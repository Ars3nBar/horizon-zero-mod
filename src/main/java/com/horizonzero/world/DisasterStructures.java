package com.horizonzero.world;

import com.horizonzero.item.ModItems;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.WrittenBookContentComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.RawFilteredPair;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;

import java.util.List;

public class DisasterStructures {

    public static void buildRuinedBunker(ServerWorld world, BlockPos center) {
        int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, center.getX(), center.getZ());
        BlockPos b = new BlockPos(center.getX(), y, center.getZ());

        // Огромный полуразрушенный комплекс 28x28
        for (int x = -14; x <= 14; x++) {
            for (int z = -14; z <= 14; z++) {
                world.setBlockState(b.add(x, 0, z), Blocks.CRACKED_STONE_BRICKS.getDefaultState());
                for (int h = 1; h <= 7; h++) {
                    boolean wall = (Math.abs(x) == 14 || Math.abs(z) == 14 || x == 0 || z == 0);
                    if (x * x + z * z < 49) {
                        world.setBlockState(b.add(x, h, z), Blocks.AIR.getDefaultState());
                    } else if (wall && (x + z + h) % 5 != 0) {
                        world.setBlockState(b.add(x, h, z), Blocks.GRAY_CONCRETE.getDefaultState());
                    } else if (h == 7 && (x + z) % 3 != 0) {
                        world.setBlockState(b.add(x, h, z), Blocks.STONE_BRICK_SLAB.getDefaultState());
                    }
                }
            }
        }

        // Серверная с уликами (4 физические улики)
        BlockPos serverChest = b.add(-10, 1, -10);
        world.setBlockState(serverChest, Blocks.CHEST.getDefaultState());
        if (world.getBlockEntity(serverChest) instanceof ChestBlockEntity chest) {
            chest.setStack(0, new ItemStack(ModItems.FIELD_EVIDENCE, 4));
            chest.setStack(1, new ItemStack(Items.IRON_CHESTPLATE));
            chest.setStack(2, new ItemStack(Items.BREAD, 16));
        }
    }

    public static void buildAbandonedConvoy(ServerWorld world, BlockPos center) {
        int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, center.getX(), center.getZ());
        BlockPos c = new BlockPos(center.getX(), y, center.getZ());

        for (int truck = 0; truck < 2; truck++) {
            int offsetZ = truck * 16;
            for (int x = -2; x <= 2; x++) {
                for (int z = 0; z <= 8; z++) {
                    world.setBlockState(c.add(x, 1, z + offsetZ), Blocks.GREEN_TERRACOTTA.getDefaultState());
                    if (z >= 2) {
                        world.setBlockState(c.add(x, 2, z + offsetZ), Blocks.GREEN_CONCRETE.getDefaultState());
                        world.setBlockState(c.add(x, 3, z + offsetZ), Blocks.GREEN_CONCRETE.getDefaultState());
                    }
                }
            }
            world.setBlockState(c.add(-2, 1, offsetZ), Blocks.GLOWSTONE.getDefaultState());
            world.setBlockState(c.add(2, 1, offsetZ), Blocks.GLOWSTONE.getDefaultState());
        }

        // Ящик с последними 2 физическими уликами (итого 4 + 4 + 2 = 10)
        BlockPos convoyChest = c.add(0, 2, 5);
        world.setBlockState(convoyChest, Blocks.CHEST.getDefaultState());
        if (world.getBlockEntity(convoyChest) instanceof ChestBlockEntity chest) {
            chest.setStack(0, new ItemStack(ModItems.FIELD_EVIDENCE, 2));
            chest.setStack(1, new ItemStack(Items.ENDER_PEARL, 4));
        }
    }

    public static ItemStack createInstructionBook() {
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        WrittenBookContentComponent content = new WrittenBookContentComponent(
                RawFilteredPair.of("Протокол Горизонт-0"),
                "Штаб Север-9",
                0,
                List.of(
                        RawFilteredPair.of(Text.literal("ОПЕРАТОР, ПРОЧТИ СРОЧНО:\n\nПериметр захвачен 10 Колоссами. Они уходят за облака. Чтобы завершить миссию, собери доказательства.")),
                        RawFilteredPair.of(Text.literal("ЗАДАЧА ПРОХОЖДЕНИЯ:\n1. Сделай 10 ФОТО Колоссов на камеру.\n2. Запиши 10 ЗВУКОВ на диктофон.\n3. Найди 10 УЛИК на местах катастроф и отправь по РАЦИИ.")),
                        RawFilteredPair.of(Text.literal("СДАЧА ДАННЫХ:\nВсе 10 фото и 10 аудиозаписей принеси на базу и нажми ими ПКМ по Изумрудному Терминалу.\n\nУлики ищи в разбитом самолёте, руинах бункера и конвое."))
                ),
                true
        );
        book.set(DataComponentTypes.WRITTEN_BOOK_CONTENT, content);
        return book;
    }

    public static ItemStack createPilotLogBook() {
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        WrittenBookContentComponent content = new WrittenBookContentComponent(
                RawFilteredPair.of("Бортовой журнал 404"),
                "КВС Волков",
                0,
                List.of(
                        RawFilteredPair.of(Text.literal("Высота 1800 метров. Мы летели над облаками, когда из тумана поднялась чёрная рука размером с небоскрёб. Она просто оторвала правое крыло..."))
                ),
                true
        );
        book.set(DataComponentTypes.WRITTEN_BOOK_CONTENT, content);
        return book;
    }
}
