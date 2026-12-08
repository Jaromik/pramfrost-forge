package cz.pramcraft.pramfrost;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.lang.reflect.Method;

/**
 * Žhavý blok: hřeje (přes Cold Sweat config) a rozpouští sníh v okolí.
 * Každé 2 s projde oblast 9×9 bloků, od 1 bloku pod sebou po 3 nad sebou.
 * Rozpouští sněhové vrstvy, sypký sníh a sníh z Snow Real Magic (vrátí původní blok).
 * Postavené sněhové bloky nechává být.
 */
public class EmberBlock extends Block {
    static final int RADIUS = 4, DOWN = 1, UP = 3, INTERVAL = 40;

    public EmberBlock(Properties p) { super(p); }

    @Override
    @SuppressWarnings("deprecation")
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        super.onPlace(state, level, pos, old, moved);
        if (!level.isClientSide) level.scheduleTick(pos, this, INTERVAL);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource rnd) {
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int dy = -DOWN; dy <= UP; dy++)
            for (int dx = -RADIUS; dx <= RADIUS; dx++)
                for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                    m.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    if (!level.isLoaded(m)) continue;
                    melt(level, m.immutable(), level.getBlockState(m));
                }
        level.scheduleTick(pos, this, INTERVAL);
    }

    public static void melt(ServerLevel level, BlockPos p, BlockState s) {
        if (s.is(Blocks.SNOW) || s.is(Blocks.POWDER_SNOW)) {
            level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
            return;
        }
        BlockState raw = srmRaw(level, p, s);
        if (raw != null && raw != s) level.setBlock(p, raw, 3);
    }

    // ---- Snow Real Magic (volitelně, přes reflexi) ----
    private static Class<?> srmIface; private static Method srmGetRaw; private static boolean srmTried;
    static BlockState srmRaw(ServerLevel level, BlockPos p, BlockState s) {
        if (!srmTried) {
            srmTried = true;
            try {
                srmIface = Class.forName("snownee.snow.block.SnowVariant");
                try { srmGetRaw = srmIface.getMethod("srm$getRaw", BlockState.class, net.minecraft.world.level.BlockGetter.class, BlockPos.class); }
                catch (NoSuchMethodException ex) { srmGetRaw = srmIface.getMethod("getRaw", BlockState.class, net.minecraft.world.level.BlockGetter.class, BlockPos.class); }
            } catch (Throwable t) { srmIface = null; }
        }
        if (srmIface == null || !srmIface.isInstance(s.getBlock())) return null;
        try { return (BlockState) srmGetRaw.invoke(s.getBlock(), s, level, p); }
        catch (Throwable t) { return null; }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rnd) {
        if (rnd.nextInt(4) == 0 && level.getBlockState(pos.above()).isAir())
            level.addParticle(ParticleTypes.SMALL_FLAME, pos.getX() + rnd.nextDouble(), pos.getY() + 1.02, pos.getZ() + rnd.nextDouble(), 0, 0.01, 0);
    }
}
