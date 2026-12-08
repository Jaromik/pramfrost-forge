package cz.pramcraft.pramfrost;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import javax.annotation.Nullable;
import java.util.List;

/**
 * Ohřívací kamínek. Samotné hřátí dělá Cold Sweat (datapack item_temp),
 * tady jen postupně vychládá: v hotbaru ztrácí 1 bod výdrže za sekundu, pak se rozpadne.
 */
public class HandWarmerItem extends Item {
    public static final int LIFETIME_SECONDS = 600; // 10 minut v hotbaru

    public HandWarmerItem(Properties props) { super(props); }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!(level instanceof ServerLevel) || !(entity instanceof Player p) || p.getAbilities().instabuild) return;
        boolean inHotbar = slot >= 0 && slot < 9 && p.getInventory().getItem(slot) == stack;
        boolean inOffhand = p.getOffhandItem() == stack;
        if ((inHotbar || inOffhand) && level.getGameTime() % 20 == 0)
            stack.hurtAndBreak(1, p, pl -> {
                if (pl instanceof ServerPlayer sp) Adv.award(sp, "hot_potato");
            });
    }

    @Override
    public boolean isBarVisible(ItemStack stack) { return stack.isDamaged(); }

    @Override
    public int getBarColor(ItemStack stack) { return 0xFF8A2A; }

    @Override
    public boolean isEnchantable(ItemStack stack) { return false; }

    @Override
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) { return false; }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tip, TooltipFlag flag) {
        int left = stack.getMaxDamage() - stack.getDamageValue();
        tip.add(Component.translatable("tooltip.pramfrost.hand_warmer").withStyle(ChatFormatting.GOLD));
        tip.add(Component.translatable("tooltip.pramfrost.hand_warmer.left", left / 60, left % 60).withStyle(ChatFormatting.GRAY));
    }
}
