package com.horizonzero.item;

import com.horizonzero.entity.BaseColossusEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.*;

public class RecorderItem extends Item {
    private static final Map<UUID, Integer> ACTIVE_RECORDINGS = new HashMap<>();
    private static final Random RANDOM = new Random();

    public RecorderItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient) {
            if (ACTIVE_RECORDINGS.containsKey(user.getUuid())) {
                user.sendMessage(Text.literal("§e[ДИКТОФОН] Запись уже идёт..."), true);
                return TypedActionResult.fail(stack);
            }
            ACTIVE_RECORDINGS.put(user.getUuid(), 100); // 100 тиков = 5 секунд
            world.playSound(null, user.getBlockPos(), SoundEvents.UI_BUTTON_CLICK.value(), SoundCategory.PLAYERS, 0.8f, 1.2f);
            user.getItemCooldownManager().set(this, 105);
        }
        return TypedActionResult.success(stack, world.isClient());
    }

    public static void tickRecorders(MinecraftServer server) {
        if (ACTIVE_RECORDINGS.isEmpty()) return;

        Iterator<Map.Entry<UUID, Integer>> it = ACTIVE_RECORDINGS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Integer> entry = it.next();
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(entry.getKey());
            if (player == null) {
                it.remove();
                continue;
            }

            int ticksLeft = entry.getValue() - 1;
            entry.setValue(ticksLeft);

            // Обновляем красивый локальный эквалайзер каждые 2 тика
            if (ticksLeft % 2 == 0 && ticksLeft > 0) {
                String eq = buildEqualizerBar(ticksLeft);
                player.sendMessage(Text.literal(eq), true);
            }

            // Финал 5-секундной записи
            if (ticksLeft <= 0) {
                it.remove();
                ServerWorld world = player.getServerWorld();
                Box area = player.getBoundingBox().expand(400.0);
                List<BaseColossusEntity> giants = world.getEntitiesByClass(BaseColossusEntity.class, area, e -> true);

                if (!giants.isEmpty()) {
                    BaseColossusEntity nearest = giants.get(0);
                    String name = nearest.getAnomalyTitle();
                    ItemStack audio = new ItemStack(ModItems.AUDIO_EVIDENCE);
                    audio.set(DataComponentTypes.CUSTOM_NAME, Text.literal("§eАудиозапись: " + name));
                    if (!player.getInventory().insertStack(audio)) {
                        player.dropItem(audio, false);
                    }
                    world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.0f, 0.6f);
                    player.sendMessage(Text.literal("§a[ЗАПИСЬ ЗАВЕРШЕНА] §fПойман сигнал: §e" + name), true);
                } else {
                    world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_NOTE_BLOCK_BASS.value(), SoundCategory.PLAYERS, 0.8f, 0.5f);
                    player.sendMessage(Text.literal("§c[ЗАПИСЬ ЗАВЕРШЕНА] §7Аномальных звуков поблизости не обнаружено."), true);
                }
            }
        }
    }

    private static String buildEqualizerBar(int ticksLeft) {
        String[] bars = {"▁", "▂", "▃", "▄", "▅", "▆", "▇", "█"};
        StringBuilder sb = new StringBuilder("§c● REC §8[");
        for (int i = 0; i < 18; i++) {
            int level = RANDOM.nextInt(bars.length);
            String color = (level >= 6) ? "§c" : (level >= 3 ? "§e" : "§a");
            sb.append(color).append(bars[level]);
        }
        double sec = Math.ceil(ticksLeft / 20.0);
        sb.append("§8] §f").append((int) sec).append("с");
        return sb.toString();
    }
}
