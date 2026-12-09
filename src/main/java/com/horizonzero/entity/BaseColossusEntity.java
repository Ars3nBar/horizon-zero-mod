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
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.015) // Тектоническое, почти незаметное движение
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 2.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 512.0);
    }

    public abstract String getAnomalyTitle();
    public abstract int getVisualType();

    @Override
    public boolean shouldRender(double distance) {
        return distance < 1200.0 * 1200.0;
    }

    @Override
    public boolean cannotDespawn() {
        return true; // Никогда не исчезают сами по себе
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return false; // Неуязвимы для обычного оружия
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient) {
            // Атмосферный инфразвук и лёгкая дымка раз в 10 секунд
            if (this.age % 200 == 0) {
                PlayerEntity nearest = this.getWorld().getClosestPlayer(this, 220.0);
                if (nearest != null) {
                    this.getWorld().playSound(null, nearest.getBlockPos(), SoundEvents.ENTITY_WARDEN_HEARTBEAT, SoundCategory.HOSTILE, 1.2f, 0.35f);
                    if (this.squaredDistanceTo(nearest) < 90.0 * 90.0) {
                        nearest.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 60, 0, false, false));
                    }
                }
            }

            // Радиационный/инфразвуковой урон только если стоять прямо под объектом (< 18 блоков) раз в 30 секунд (600 тиков)
            // Чтобы убить игрока без брони, потребуется ~10 минут чистого АФК под самым Колоссом
            if (this.age % 600 == 0) {
                PlayerEntity victim = this.getWorld().getClosestPlayer(this, 18.0);
                if (victim != null && !victim.isCreative() && !victim.isSpectator()) {
                    victim.damage(this.getDamageSources().sonicBoom(this), 2.0f);
                }
            }
        }
    }
}
