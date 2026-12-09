package com.horizonzero.entity.colossi;

import com.horizonzero.entity.BaseColossusEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

public class PerimeterKeeperEntity extends BaseColossusEntity {
    public PerimeterKeeperEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new MeleeAttackGoal(this, 0.7, false));
        this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, false));
    }

    @Override
    public String getAnomalyTitle() { return "Объект-07: Хранитель Периметра"; }

    @Override
    public int getVisualType() { return 7; }
}
