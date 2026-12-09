package com.horizonzero.item;

import com.horizonzero.world.HorizonState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class RadioItem extends Item {
    public RadioItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && world instanceof ServerWorld serverWorld) {
            HorizonState state = HorizonState.getServerState(serverWorld);
            String discovered = state.getNextUnreportedDiscovery();

            if (discovered != null) {
                state.markReported(discovered);
                world.playSound(null, user.getBlockPos(), SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 1.0f, 1.4f);
                user.sendMessage(Text.literal("§a[РАЦИЯ «ГРАНИТ»] Переданы разведданные об объекте: §f" + discovered + " §a(" + state.radioCount + "/10)"), false);
                user.sendMessage(Text.literal("§7Не забудьте отнести сам снимок и аудиозапись на базу!"), true);
                state.checkCompletion(serverWorld);
            } else {
                world.playSound(null, user.getBlockPos(), SoundEvents.BLOCK_NOTE_BLOCK_BIT.value(), SoundCategory.PLAYERS, 0.8f, 0.6f);
                user.sendMessage(Text.literal("§6[СВОДКА] §fДоклады: §a" + state.radioCount + "/10 §f| Фото на базе: §b" + state.photoCount + "/10 §f| Звук: §e" + state.audioCount + "/10 §7(Сделайте новое фото)"), false);
            }
            user.getItemCooldownManager().set(this, 20);
        }
        return TypedActionResult.success(stack, world.isClient());
    }
}
