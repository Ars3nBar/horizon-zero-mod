package com.horizonzero.entity.colossi;

import com.horizonzero.entity.BaseColossusEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class SilentIdolEntity extends BaseColossusEntity {
    public SilentIdolEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient) {
            PlayerEntity player = this.getWorld().getClosestPlayer(this, 400.0);
            if (player != null) {
                Vec3d look = player.getRotationVector().normalize();
                Vec3d toIdol = this.getPos().subtract(player.getEyePos()).normalize();
                // Когда игрок отвернулся — статуя еле заметно ползёт (0.03 блока/тик)
                if (look.dotProduct(toIdol) < 0.2) {
                    Vec3d step = player.getPos().subtract(this.getPos()).normalize().multiply(0.03);
                    this.setVelocity(step.x, this.getVelocity().y, step.z);
                } else {
                    this.setVelocity(0, this.getVelocity().y, 0);
                }
            }
        }
    }

    @Override
    public String getAnomalyTitle() { return "Объект-03: Безмолвный Истукан"; }

    @Override
    public int getVisualType() { return 3; }
}
