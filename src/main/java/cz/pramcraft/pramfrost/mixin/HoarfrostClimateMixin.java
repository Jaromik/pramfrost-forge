package cz.pramcraft.pramfrost.mixin;

import cz.pramcraft.pramfrost.HeartZones;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** V okruhu Jarního srdce Hoarfrost „nesněží“: neukládá pokrývku, závěje ani vločky. */
@Pseudo
@Mixin(targets = "com.pockyl.hoarfrost.compat.Climate", remap = false)
public abstract class HoarfrostClimateMixin {
    @Inject(method = "snowsAt", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void pramfrost$heartSnows(Level level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (level != null && pos != null && HeartZones.isWarm(level, pos)) cir.setReturnValue(false);
    }

    @Inject(method = "precipitationAt", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void pramfrost$heartPrecip(Level level, BlockPos pos, CallbackInfoReturnable<Biome.Precipitation> cir) {
        if (level != null && pos != null && HeartZones.isWarm(level, pos)) cir.setReturnValue(Biome.Precipitation.NONE);
    }
}
