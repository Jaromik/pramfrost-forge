package cz.pramcraft.pramfrost;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.block.state.BlockState;

/** Ledový cepín: krumpáč na úrovni železa, led a sníh (tag pramfrost:icy) těží extrémně rychle. */
public class IcePickItem extends PickaxeItem {
    public IcePickItem(Tier tier, int dmg, float speed, Properties p) { super(tier, dmg, speed, p); }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return state.is(PramFrost.ICY) ? 16.0f : super.getDestroySpeed(stack, state);
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return state.is(PramFrost.ICY) || super.isCorrectToolForDrops(stack, state);
    }
}
