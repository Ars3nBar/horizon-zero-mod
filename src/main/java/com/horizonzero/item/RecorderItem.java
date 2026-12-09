package com.horizonzero.item;

import com.horizonzero.entity.BaseColossusEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.List;

public class RecorderItem extends Item {
    public RecorderItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient) {
            Box area = user.getBoundingBox().expand(350.0);
            List<BaseColossusEntity> giants = world.getEntitiesByClass(BaseColossusEntity.class, area, e -> true);

            if (!giants.isEmpty()) {
                BaseColossusEntity nearest = giants.get(0);
                ItemStack audio = new ItemStack(ModItems.AUDIO_EVIDENCE);
                String name = nearest.getAnomalyTitle();
                audio.set(DataComponentTypes.CUSTOM_NAME, Text.literal("§eАудиозапись: " + name));

                if (!user.getInventory().insertStack(audio)) {
                    user.dropItem(audio, false);
                }
                world.playSound(null, user.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.0f, 0.5f);
                user.sendMessage(Text.literal("§e[ДИКТОФОН] Инфразвук записан: §f" + name), true);
                user.getItemCooldownManager().set(this, 60);
            } else {
                world.playSound(null, user.getBlockPos(), SoundEvents.UI_BUTTON_CLICK.value(), SoundCategory.PLAYERS, 0.6f, 0.7f);
                user.sendMessage(Text.literal("§7[ДИКТОФОН] Только помехи... Подойдите ближе к Колоссу (менее 350 м)."), true);
                user.getItemCooldownManager().set(this, 20);
            }
        }
        return TypedActionResult.success(stack, world.isClient());
    }
}
