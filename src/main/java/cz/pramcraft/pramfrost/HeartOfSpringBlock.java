package cz.pramcraft.pramfrost;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;
import java.util.List;

public class HeartOfSpringBlock extends BaseEntityBlock {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty TIER =
        net.minecraft.world.level.block.state.properties.IntegerProperty.create("tier", 0, 8);

    public HeartOfSpringBlock(Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any().setValue(ACTIVE, false).setValue(TIER, 0));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(ACTIVE, TIER); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }

    @Nullable @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new HeartBlockEntity(pos, state); }

    @Nullable @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return createTickerHelper(type, PramFrost.HEART_BE.get(), HeartBlockEntity::serverTick);
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof HeartBlockEntity be) {
            int tier = HeartBlockEntity.computeTier(level, pos);
            if (tier == 0)
                player.displayClientMessage(Component.translatable("message.pramfrost.heart.inactive").withStyle(ChatFormatting.GRAY), false);
            else
                player.displayClientMessage(Component.translatable("message.pramfrost.heart.active", tier,
                    HeartConfig.tierRadius.length, HeartConfig.tierRadius[tier - 1]).withStyle(ChatFormatting.GOLD), false);
            if (tier < HeartConfig.tierRadius.length) {
                Component problem = HeartBlockEntity.findProblem(level, pos, tier + 1);
                if (problem != null)
                    player.displayClientMessage(problem.copy().withStyle(ChatFormatting.YELLOW), false);
            }
            be.recheckSoon();
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rnd) {
        if (!state.getValue(ACTIVE)) {
            if (rnd.nextInt(6) == 0)
                level.addParticle(ParticleTypes.SMALL_FLAME, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 0, 0.005, 0);
            return;
        }
        for (int i = 0; i < 2; i++)
            level.addParticle(ParticleTypes.END_ROD, pos.getX() + 0.3 + rnd.nextDouble() * 0.4, pos.getY() + 1.1,
                pos.getZ() + 0.3 + rnd.nextDouble() * 0.4, (rnd.nextDouble() - 0.5) * 0.02, 0.12 + rnd.nextDouble() * 0.08, (rnd.nextDouble() - 0.5) * 0.02);
        if (rnd.nextInt(3) == 0)
            level.addParticle(ParticleTypes.CHERRY_LEAVES, pos.getX() + rnd.nextDouble() * 3 - 1, pos.getY() + 2 + rnd.nextDouble() * 2,
                pos.getZ() + rnd.nextDouble() * 3 - 1, 0, 0, 0);
    }

    public static class HeartItem extends net.minecraft.world.item.BlockItem {
        public HeartItem(Block b, Item.Properties p) { super(b, p); }
        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tip, TooltipFlag flag) {
            tip.add(Component.translatable("tooltip.pramfrost.heart").withStyle(ChatFormatting.GOLD));
            tip.add(Component.translatable("tooltip.pramfrost.heart.2").withStyle(ChatFormatting.GRAY));
            tip.add(Component.translatable("tooltip.pramfrost.heart.3").withStyle(ChatFormatting.GRAY));
        }
    }
}
