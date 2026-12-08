package cz.pramcraft.pramfrost;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/** Společné „zmrazení“ pro čepel i šípy. */
public final class Frost {
    private Frost() {}
    public static void chill(LivingEntity target, int freezeTicks, int slowTicks) {
        if (target.level().isClientSide || !target.canFreeze()) return;
        int cap = target.getTicksRequiredToFreeze() + 40;
        target.setTicksFrozen(Math.min(cap, target.getTicksFrozen() + freezeTicks));
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, slowTicks, 0));
    }
}
