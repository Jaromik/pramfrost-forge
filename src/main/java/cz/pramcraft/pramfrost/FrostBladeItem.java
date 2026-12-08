package cz.pramcraft.pramfrost;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import javax.annotation.Nullable;
import java.util.List;

public class FrostBladeItem extends SwordItem {
    public FrostBladeItem(Tier tier, int dmg, float speed, Properties props) { super(tier, dmg, speed, props); }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        Frost.chill(target, 60, 40);
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("tooltip.pramfrost.frost_blade").withStyle(ChatFormatting.AQUA));
    }
}
