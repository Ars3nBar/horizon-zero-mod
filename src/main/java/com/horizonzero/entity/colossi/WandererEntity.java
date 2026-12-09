package com.horizonzero.entity.colossi;

import com.horizonzero.entity.BaseColossusEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.world.World;

public class WandererEntity extends BaseColossusEntity {
    public WandererEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new WanderAroundFarGoal(this, 0.8));
    }

    @Override
    public String getAnomalyTitle() { return "Объект-01: Скиталец"; }

    @Override
    public int getVisualType() { return 1; }
}
