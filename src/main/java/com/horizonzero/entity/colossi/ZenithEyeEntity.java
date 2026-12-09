package com.horizonzero.entity.colossi;

import com.horizonzero.entity.BaseColossusEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.world.World;

public class ZenithEyeEntity extends BaseColossusEntity {
    public ZenithEyeEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient) {
            double targetY = this.getWorld().getTopY() + 180.0;
            if (this.getY() < targetY) {
                this.setVelocity(0, 0.25, 0);
            } else {
                this.setVelocity(Math.sin(this.age * 0.01) * 0.15, Math.sin(this.age * 0.05) * 0.05, Math.cos(this.age * 0.01) * 0.15);
            }
        }
    }

    @Override
    public String getAnomalyTitle() { return "Объект-02: Око Зенита"; }

    @Override
    public int getVisualType() { return 2; }
}
