package com.horizonzero.item;

import com.horizonzero.entity.BaseColossusEntity;
import com.horizonzero.world.HorizonState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

public class CameraItem extends Item {
    public CameraItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && world instanceof ServerWorld serverWorld) {
            world.playSound(null, user.getBlockPos(), SoundEvents.UI_BUTTON_CLICK.value(), SoundCategory.PLAYERS, 1.0f, 1.8f);

            Vec3d start = user.getEyePos();
            Vec3d look = user.getRotationVector();
            Vec3d end = start.add(look.multiply(900.0));
            Box searchBox = new Box(start, end).expand(55.0);

            List<BaseColossusEntity> giants = world.getEntitiesByClass(BaseColossusEntity.class, searchBox, e -> true);
            BaseColossusEntity target = null;
            double bestDist = Double.MAX_VALUE;

            for (BaseColossusEntity giant : giants) {
                double dist = start.distanceTo(giant.getPos());
                if (dist < bestDist) {
                    bestDist = dist;
                    target = giant;
                }
            }

            if (target != null) {
                String name = target.getAnomalyTitle();
                HorizonState state = HorizonState.getServerState(serverWorld);
                state.markDiscovered(name);

                ItemStack photo = new ItemStack(ModItems.PHOTO_EVIDENCE);
                photo.set(DataComponentTypes.CUSTOM_NAME, Text.literal("§bСнимок: " + name));
                if (!user.getInventory().insertStack(photo)) {
                    user.dropItem(photo, false);
                }
                user.sendMessage(Text.literal("§a[КАМЕРА] Объект обнаружен: §f" + name + " §7(" + (int) bestDist + " м) — можно доложить по рации!"), true);
                user.getItemCooldownManager().set(this, 40);
            } else {
                user.sendMessage(Text.literal("§c[КАМЕРА] В объективе нет аномальных объектов."), true);
                user.getItemCooldownManager().set(this, 15);
            }
        }
        return TypedActionResult.success(stack, world.isClient());
    }
}
