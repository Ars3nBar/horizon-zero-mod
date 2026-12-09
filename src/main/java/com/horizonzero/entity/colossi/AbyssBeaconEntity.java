package com.horizonzero.entity.colossi;

import com.horizonzero.entity.BaseColossusEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.world.World;

public class AbyssBeaconEntity extends BaseColossusEntity {
    public AbyssBeaconEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
    }

    @Override
    public String getAnomalyTitle() { return "Объект-05: Маяк Бездны"; }

    @Override
    public int getVisualType() { return 5; }
}
