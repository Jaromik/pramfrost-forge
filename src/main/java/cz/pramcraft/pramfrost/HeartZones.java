package cz.pramcraft.pramfrost;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/** Seznam načtených Jarních srdcí (zvlášť pro klienta a server), aby šlo rychle zjistit „je tu teplo?“. */
public final class HeartZones {
    private static final Map<Level, Set<Long>> HEARTS = java.util.Collections.synchronizedMap(new WeakHashMap<>());

    static void add(Level level, BlockPos pos) { HEARTS.computeIfAbsent(level, l -> ConcurrentHashMap.newKeySet()).add(pos.asLong()); }
    static void remove(Level level, BlockPos pos) { Set<Long> s = HEARTS.get(level); if (s != null) s.remove(pos.asLong()); }

    public static int radiusFor(BlockState s) {
        if (!(s.getBlock() instanceof HeartOfSpringBlock)) return 0;
        int t = s.getValue(HeartOfSpringBlock.TIER);
        if (t <= 0) return 0;
        int[] r = HeartConfig.tierRadius;
        return r[Math.min(t, r.length) - 1];
    }

    /** true, pokud je pozice v dosahu aktivního srdce (vodorovně kruh, svisle ± okruh). */
    public static boolean isWarm(Level level, BlockPos pos) {
        Set<Long> set = HEARTS.get(level);
        if (set == null || set.isEmpty()) return false;
        for (long l : set) {
            BlockPos h = BlockPos.of(l);
            int r = Math.abs(h.getX() - pos.getX()) + Math.abs(h.getZ() - pos.getZ()) > 600 ? 0 : -1;
            if (r == 0 || !level.isLoaded(h)) continue;
            r = radiusFor(level.getBlockState(h));
            if (r <= 0) continue;
            long dx = h.getX() - pos.getX(), dz = h.getZ() - pos.getZ();
            if (dx * dx + dz * dz <= (long) r * r && Math.abs(h.getY() - pos.getY()) <= r + 16) return true;
        }
        return false;
    }
}
