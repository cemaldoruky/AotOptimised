package com.doruk.aotmod.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class AbnormalTitanEntity extends PureTitanEntity {
    public AbnormalTitanEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createTitanAttributes() {
        return PureTitanEntity.createTitanAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 150.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.38);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient && this.blindTicks == 0 && this.kneelTicks == 0 && this.getTarget() != null) {
            if (this.isOnGround() && this.age % 70 == 0 && this.squaredDistanceTo(this.getTarget()) < 400) {
                Vec3d dir = this.getTarget().getPos().subtract(this.getPos()).normalize();
                this.setVelocity(dir.x * 1.4, 0.85, dir.z * 1.4);
                this.velocityModified = true;
            }
        }
    }
}
