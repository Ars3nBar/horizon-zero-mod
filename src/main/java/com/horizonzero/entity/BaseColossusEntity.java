package com.horizonzero.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

public abstract class BaseColossusEntity extends HostileEntity {
    protected BaseColossusEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
        this.ignoreCameraFrustum = true;
    }

    public static DefaultAttributeContainer.Builder createColossusAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 10000.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.22)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 14.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 256.0);
    }

    public abstract String getAnomalyTitle();
    public abstract int getVisualType();

    @Override
    public boolean shouldRender(double distance) {
        return distance < 1000.0 * 1000.0;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return false; // Колоссов нельзя убить обычным мечом
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient && this.age % 80 == 0) {
            PlayerEntity nearest = this.getWorld().getClosestPlayer(this, 160.0);
            if (nearest != null) {
                this.getWorld().playSound(null, nearest.getBlockPos(), SoundEvents.ENTITY_WARDEN_HEARTBEAT, SoundCategory.HOSTILE, 1.5f, 0.4f);
                if (this.squaredDistanceTo(nearest) < 75.0 * 75.0) {
                    nearest.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 100, 0, false, false));
                }
                if (this.squaredDistanceTo(nearest) < 35.0 * 35.0 && !nearest.isCreative()) {
                    nearest.damage(this.getDamageSources().sonicBoom(this), 8.0f);
                }
            }
        }
    }
}

