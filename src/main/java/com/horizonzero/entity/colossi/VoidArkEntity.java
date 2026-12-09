package com.horizonzero.entity.colossi;

import com.horizonzero.entity.BaseColossusEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.world.World;

public class VoidArkEntity extends BaseColossusEntity {
    public VoidArkEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient) {
            if (this.getY() < 260.0) {
                this.setVelocity(0, 0.2, 0);
            } else {
                this.setVelocity(0.08, 0, 0.08);
            }
        }
    }

    @Override
    public String getAnomalyTitle() { return "Объект-04: Ковчег Пустоты"; }

    @Override
    public int getVisualType() { return 4; }
}
