package com.horizonzero.entity.colossi;

import com.horizonzero.entity.BaseColossusEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.world.World;

public class SilenceSphereEntity extends BaseColossusEntity {
    public SilenceSphereEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient && this.getY() < 150.0) {
            this.setVelocity(0, 0.1, 0);
        } else {
            this.setVelocity(0, 0, 0);
        }
    }

    @Override
    public String getAnomalyTitle() { return "Объект-08: Сфера Тишины"; }

    @Override
    public int getVisualType() { return 8; }
}
