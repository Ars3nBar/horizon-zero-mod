package com.horizonzero.entity.colossi;

import com.horizonzero.entity.BaseColossusEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.world.World;

public class SkyLeviathanEntity extends BaseColossusEntity {
    public SkyLeviathanEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient) {
            if (this.getY() < 340.0) {
                this.setVelocity(0, 0.08, 0);
            } else {
                this.setVelocity(Math.cos(this.age * 0.002) * 0.04, 0, Math.sin(this.age * 0.002) * 0.04);
            }
        }
    }

    @Override
    public String getAnomalyTitle() { return "Объект-06: Небесный Левиафан"; }

    @Override
    public int getVisualType() { return 6; }
}
