package cz.pramcraft.pramfrost;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Vánoční dárek z Ho Ho Creepers má obsah natvrdo v kódu (netherit, Nether Star…).
 * Tady jeho otevření přebíráme a místo toho losujeme z loot tabulky
 * pramfrost:gameplay/christmas_gift, kterou jde měnit datapackem.
 */
public final class GiftHandler {
    private GiftHandler() {}

    static final ResourceLocation GIFT = new ResourceLocation("ho_ho_creepers", "christmas_gift");
    static final ResourceLocation TABLE = PramFrost.id("gameplay/christmas_gift");

    public static void onRightClickItem(PlayerInteractEvent.RightClickItem e) {
        ItemStack stack = e.getItemStack();
        if (!GIFT.equals(ForgeRegistries.ITEMS.getKey(stack.getItem()))) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (!(e.getLevel() instanceof ServerLevel sl)) return;
        Player p = e.getEntity();
        LootTable table = sl.getServer().getLootData().getLootTable(TABLE);
        LootParams params = new LootParams.Builder(sl)
                .withParameter(LootContextParams.ORIGIN, p.position())
                .withParameter(LootContextParams.THIS_ENTITY, p)
                .withLuck(p.getLuck())
                .create(LootContextParamSets.GIFT);
        for (ItemStack drop : table.getRandomItems(params)) {
            if (!p.getInventory().add(drop)) p.drop(drop, false);
        }
        if (!p.getAbilities().instabuild) stack.shrink(1);
        sl.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BUNDLE_DROP_CONTENTS, SoundSource.PLAYERS, 1f, 1f);
        sl.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.4f, 1.6f);
    }
}
