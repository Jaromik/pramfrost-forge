package cz.pramcraft.pramfrost;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

/** Brusle: na ledu +35 % rychlost, na pevné zemi -10 % (v bruslích se špatně chodí). */
public class IceSkatesItem extends ArmorItem {
    static final UUID MOD_UUID = UUID.fromString("6f1c2a4e-3b7d-4d6a-9c1e-5a2b8e7f0d31");
    static final String MOD_NAME = "pramfrost:ice_skates";
    static final double ON_ICE = 0.35, OFF_ICE = -0.10;

    public IceSkatesItem(ArmorMaterial mat, Properties props) { super(mat, Type.BOOTS, props); }

    public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Player p = e.player;
        AttributeInstance speed = p.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;
        boolean worn = p.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof IceSkatesItem;
        double amount = 0;
        if (worn && p.onGround() && !p.isPassenger() && !p.getAbilities().flying)
            amount = p.level().getBlockState(p.getOnPos()).is(BlockTags.ICE) ? ON_ICE : OFF_ICE;
        if (worn && amount == ON_ICE && p instanceof ServerPlayer sp) trackSkating(sp);
        else if (p instanceof ServerPlayer) p.getPersistentData().remove("pramfrost_skate_last");

        AttributeModifier cur = speed.getModifier(MOD_UUID);
        if (amount == 0) {
            if (cur != null) speed.removeModifier(MOD_UUID);
        } else if (cur == null || cur.getAmount() != amount) {
            if (cur != null) speed.removeModifier(MOD_UUID);
            speed.addTransientModifier(new AttributeModifier(MOD_UUID, MOD_NAME, amount, AttributeModifier.Operation.MULTIPLY_BASE));
        }
    }

    public static final double SKATER_DISTANCE = 1000;

    /** Sčítá vzdálenost ujetou v bruslích po ledu; po 1000 blocích udělí achievement. */
    static void trackSkating(ServerPlayer p) {
        if (Adv.has(p, "skater")) return;
        CompoundTag d = p.getPersistentData();
        if (d.contains("pramfrost_skate_last")) {
            CompoundTag last = d.getCompound("pramfrost_skate_last");
            double dx = p.getX() - last.getDouble("x"), dz = p.getZ() - last.getDouble("z");
            double step = Math.sqrt(dx * dx + dz * dz);
            if (step < 2) { // větší skok = teleport, nepočítat
                double total = d.getDouble("pramfrost_skated") + step;
                d.putDouble("pramfrost_skated", total);
                if (total >= SKATER_DISTANCE) Adv.award(p, "skater");
            }
        }
        CompoundTag now = new CompoundTag();
        now.putDouble("x", p.getX()); now.putDouble("z", p.getZ());
        d.put("pramfrost_skate_last", now);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("tooltip.pramfrost.ice_skates").withStyle(ChatFormatting.AQUA));
        tip.add(Component.translatable("tooltip.pramfrost.ice_skates.2").withStyle(ChatFormatting.GRAY));
    }
}
