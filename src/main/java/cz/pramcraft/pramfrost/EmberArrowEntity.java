package cz.pramcraft.pramfrost;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Žhavý šíp: letí hořící, takže zapálí cíl (a třeba i táborák nebo svíčku). */
public class EmberArrowEntity extends AbstractArrow {
    public EmberArrowEntity(EntityType<? extends EmberArrowEntity> type, Level level) { super(type, level); }

    public EmberArrowEntity(Level level, LivingEntity owner) {
        super(PramFrost.EMBER_ARROW_ENTITY.get(), owner, level);
        setSecondsOnFire(100);
    }

    public EmberArrowEntity(Level level, double x, double y, double z) {
        super(PramFrost.EMBER_ARROW_ENTITY.get(), x, y, z, level);
        setSecondsOnFire(100);
    }

    @Override
    protected void doPostHurtEffects(LivingEntity target) {
        super.doPostHurtEffects(target);
        target.setSecondsOnFire(4);
    }

    @Override
    protected ItemStack getPickupItem() { return new ItemStack(PramFrost.EMBER_ARROW.get()); }
}
