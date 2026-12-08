package cz.pramcraft.pramfrost;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Optional;

/**
 * Jarní srdce: na vrcholu pyramidy (rohy / okraje / vnitřek podle configu) hřeje hráče v okruhu
 * efektem Warmth z Cold Sweat a postupně rozpouští sníh na povrchu.
 */
public class HeartBlockEntity extends BlockEntity {
    private int tier = 0;
    private int checkCooldown = 0;
    private int cursor = 0;

    public HeartBlockEntity(BlockPos pos, BlockState state) { super(PramFrost.HEART_BE.get(), pos, state); }

    public void recheckSoon() { checkCooldown = 0; }

    /** Najde první špatný blok ve vrstvě (pro nápovědu hráči). null = vrstva je v pořádku. */
    public static net.minecraft.network.chat.Component findProblem(Level level, BlockPos pos, int layer) {
        int y = pos.getY() - layer;
        for (int dx = -layer; dx <= layer; dx++)
            for (int dz = -layer; dz <= layer; dz++) {
                BlockPos p = new BlockPos(pos.getX() + dx, y, pos.getZ() + dz);
                BlockState s = level.getBlockState(p);
                boolean ex = Math.abs(dx) == layer, ez = Math.abs(dz) == layer;
                String role; java.util.List<String> want; boolean ok;
                if (ex && ez) { role = "corner"; want = HeartConfig.corner; ok = HeartConfig.isCorner(s); }
                else if (ex || ez) { role = "edge"; want = HeartConfig.edge; ok = HeartConfig.isEdge(s); }
                else { role = "inner"; want = HeartConfig.inner; ok = HeartConfig.isInner(s); }
                if (!ok) {
                    net.minecraft.network.chat.Component wantName = want.isEmpty() ? net.minecraft.network.chat.Component.literal("?")
                        : BuiltInRegistries.BLOCK.get(new ResourceLocation(want.get(0))).getName();
                    return net.minecraft.network.chat.Component.translatable("message.pramfrost.heart.problem", layer,
                        net.minecraft.network.chat.Component.translatable("message.pramfrost.heart." + role),
                        p.getX(), p.getY(), p.getZ(), wantName, s.getBlock().getName());
                }
            }
        return null;
    }

    public static int computeTier(Level level, BlockPos pos) {
        int max = HeartConfig.tierRadius.length, t = 0;
        for (int layer = 1; layer <= max; layer++) {
            int y = pos.getY() - layer;
            if (y < level.getMinBuildHeight()) break;
            boolean ok = true;
            for (int dx = -layer; dx <= layer && ok; dx++)
                for (int dz = -layer; dz <= layer && ok; dz++) {
                    BlockPos p = new BlockPos(pos.getX() + dx, y, pos.getZ() + dz);
                    if (!level.isLoaded(p)) { ok = false; break; }
                    BlockState s = level.getBlockState(p);
                    boolean ex = Math.abs(dx) == layer, ez = Math.abs(dz) == layer;
                    if (ex && ez) ok = HeartConfig.isCorner(s);
                    else if (ex || ez) ok = HeartConfig.isEdge(s);
                    else ok = HeartConfig.isInner(s);
                }
            if (!ok) break;
            t = layer;
        }
        return t;
    }

    private static MobEffect warmth; private static boolean warmthTried;
    private static Optional<MobEffect> warmth() {
        if (!warmthTried) {
            warmthTried = true;
            warmth = net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("cold_sweat", "warmth"));
        }
        return Optional.ofNullable(warmth);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, HeartBlockEntity be) {
        if (!(level instanceof ServerLevel sl)) return;
        if (--be.checkCooldown <= 0) {
            be.checkCooldown = 100;
            int t = computeTier(level, pos);
            if (t != be.tier) { be.tier = t; be.cursor = 0; }
            boolean active = t > 0;
            int st = Math.min(t, 8);
            if (state.getValue(HeartOfSpringBlock.ACTIVE) != active || state.getValue(HeartOfSpringBlock.TIER) != st)
                level.setBlock(pos, state.setValue(HeartOfSpringBlock.ACTIVE, active).setValue(HeartOfSpringBlock.TIER, st), 3);
        }
        if (be.tier <= 0) return;
        int r = HeartConfig.tierRadius[be.tier - 1];

        // achievement za plně postavenou pyramidu
        if (be.tier == HeartConfig.tierRadius.length && level.getGameTime() % 100 == 0) {
            for (ServerPlayer p : sl.players()) {
                double dx = p.getX() - (pos.getX() + 0.5), dz = p.getZ() - (pos.getZ() + 0.5);
                if (dx * dx + dz * dz <= (double) r * r && Math.abs(p.getY() - pos.getY()) <= r) Adv.award(p, "spring_in_winter");
            }
        }

        // teplo pro hráče v okruhu (válcová oblast)
        if (level.getGameTime() % 20 == 0 && HeartConfig.warmthStrength > 0) {
            warmth().ifPresent(w -> {
                for (ServerPlayer p : sl.players()) {
                    double dx = p.getX() - (pos.getX() + 0.5), dz = p.getZ() - (pos.getZ() + 0.5);
                    if (dx * dx + dz * dz <= (double) r * r && Math.abs(p.getY() - pos.getY()) <= r)
                        p.addEffect(new MobEffectInstance(w, 80, HeartConfig.warmthStrength - 1, true, false, true));
                }
            });
        }

        // postupné rozpouštění sněhu na povrchu
        if (HeartConfig.meltSnow) {
            int side = 2 * r + 1, total = side * side;
            BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
            for (int i = 0; i < HeartConfig.columnsPerTick; i++) {
                int idx = be.cursor; be.cursor = (be.cursor + 1) % total;
                int dx = idx % side - r, dz = idx / side - r;
                if (dx * dx + dz * dz > r * r) continue;
                int x = pos.getX() + dx, z = pos.getZ() + dz;
                if (!sl.hasChunk(x >> 4, z >> 4)) continue;
                int top = sl.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
                for (int y = top; y >= top - 4; y--) {
                    m.set(x, y, z);
                    EmberBlock.melt(sl, m.immutable(), sl.getBlockState(m));
                }
            }
        }
    }

    @Override
    public void onLoad() { super.onLoad(); if (level != null) HeartZones.add(level, worldPosition); }
    @Override
    public void setRemoved() { super.setRemoved(); if (level != null) HeartZones.remove(level, worldPosition); }
    @Override
    public void onChunkUnloaded() { super.onChunkUnloaded(); if (level != null) HeartZones.remove(level, worldPosition); }

    @Override
    protected void saveAdditional(net.minecraft.nbt.CompoundTag tag) {
        super.saveAdditional(tag); tag.putInt("Tier", tier);
    }
    @Override
    public void load(net.minecraft.nbt.CompoundTag tag) {
        super.load(tag); tier = tag.getInt("Tier");
    }
}
