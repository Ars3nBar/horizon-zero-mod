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
            boolean transmitted = false;

            for (int i = 0; i < user.getInventory().size(); i++) {
                ItemStack invStack = user.getInventory().getStack(i);
                if (invStack.isOf(ModItems.FIELD_EVIDENCE)) {
                    invStack.decrement(1);
                    state.addRadioEvidence();
                    transmitted = true;
                    break;
                }
            }

            if (transmitted) {
                world.playSound(null, user.getBlockPos(), SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 1.0f, 1.4f);
                user.sendMessage(Text.literal("§a[РАЦИЯ «ГРАНИТ»] Улика успешно передана на базу! (" + state.radioCount + "/10)"), false);
                state.checkCompletion(serverWorld);
            } else {
                world.playSound(null, user.getBlockPos(), SoundEvents.BLOCK_NOTE_BLOCK_BIT.value(), SoundCategory.PLAYERS, 0.8f, 0.6f);
                user.sendMessage(Text.literal("§6[СВОДКА БАЗЫ] §fПо рации: §a" + state.radioCount + "/10 §f| Фото: §b" + state.photoCount + "/10 §f| Звук: §e" + state.audioCount + "/10"), false);
            }
            user.getItemCooldownManager().set(this, 20);
        }
        return TypedActionResult.success(stack, world.isClient());
    }
}
