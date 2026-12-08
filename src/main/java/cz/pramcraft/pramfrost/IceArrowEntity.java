package cz.pramcraft.pramfrost;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class IceArrowEntity extends AbstractArrow {
    public IceArrowEntity(EntityType<? extends IceArrowEntity> type, Level level) { super(type, level); }

    public IceArrowEntity(Level level, LivingEntity owner) {
        super(PramFrost.ICE_ARROW_ENTITY.get(), owner, level);
    }

    public IceArrowEntity(Level level, double x, double y, double z) {
        super(PramFrost.ICE_ARROW_ENTITY.get(), x, y, z, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide && !inGround && tickCount % 2 == 0)
            level().addParticle(ParticleTypes.SNOWFLAKE, getX(), getY(), getZ(), 0, 0, 0);
    }

    @Override
    protected void doPostHurtEffects(LivingEntity target) {
        super.doPostHurtEffects(target);
        Frost.chill(target, 100, 60);
    }

    @Override
    protected ItemStack getPickupItem() { return new ItemStack(PramFrost.ICE_ARROW.get()); }
}
