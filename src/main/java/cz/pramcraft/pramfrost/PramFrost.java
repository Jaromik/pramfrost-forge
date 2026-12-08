package cz.pramcraft.pramfrost;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.AbstractProjectileDispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Supplier;

@Mod(PramFrost.MODID)
public class PramFrost {
    public static final String MODID = "pramfrost";

    public static ResourceLocation id(String path) { return new ResourceLocation(MODID, path); }

    public static final TagKey<Block> ICY = TagKey.create(Registries.BLOCK, id("icy"));

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    public static final DeferredRegister<BlockEntityType<?>> BES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    // ---------- bloky ----------
    public static final RegistryObject<Block> ICE_CRYSTAL_ORE = BLOCKS.register("ice_crystal_ore",
        () -> new DropExperienceBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
            .strength(3.0f, 3.0f).requiresCorrectToolForDrops().sound(SoundType.STONE).lightLevel(s -> 2), UniformInt.of(1, 4)));
    public static final RegistryObject<Block> DEEPSLATE_ICE_CRYSTAL_ORE = BLOCKS.register("deepslate_ice_crystal_ore",
        () -> new DropExperienceBlock(BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE)
            .strength(4.5f, 3.0f).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE).lightLevel(s -> 2), UniformInt.of(1, 4)));
    public static final RegistryObject<Block> DEEPSLATE_EMBER_ORE = BLOCKS.register("deepslate_ember_ore",
        () -> new DropExperienceBlock(BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE)
            .strength(4.5f, 3.0f).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE).lightLevel(s -> 5), UniformInt.of(3, 7)));
    public static final RegistryObject<Block> ICE_CRYSTAL_BLOCK = BLOCKS.register("ice_crystal_block",
        () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(1.5f)
            .requiresCorrectToolForDrops().sound(SoundType.AMETHYST).lightLevel(s -> 7)));
    public static final RegistryObject<Block> CRYSTAL_LAMP = BLOCKS.register("crystal_lamp",
        () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(0.8f)
            .sound(SoundType.AMETHYST).lightLevel(s -> 15)));
    public static final RegistryObject<Block> EMBER_BLOCK = BLOCKS.register("ember_block",
        () -> new EmberBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(3.0f, 6.0f)
            .requiresCorrectToolForDrops().sound(SoundType.STONE).lightLevel(s -> 9)));
    public static final RegistryObject<Block> EMBER_LANTERN = BLOCKS.register("ember_lantern",
        () -> new LanternBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
            .forceSolidOn().requiresCorrectToolForDrops().strength(3.5f).sound(SoundType.LANTERN)
            .lightLevel(s -> 14).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final RegistryObject<Block> CRYSTAL_ORNAMENT = BLOCKS.register("crystal_ornament",
        () -> new AmethystClusterBlock(6, 4, BlockBehaviour.Properties.of()
            .mapColor(MapColor.ICE).noOcclusion().strength(0.3f).sound(SoundType.AMETHYST_CLUSTER)
            .lightLevel(s -> 6).pushReaction(PushReaction.DESTROY)));
    public static final RegistryObject<Block> HEART_OF_SPRING = BLOCKS.register("heart_of_spring",
        () -> new HeartOfSpringBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(5.0f, 1200.0f)
            .requiresCorrectToolForDrops().sound(SoundType.AMETHYST)
            .lightLevel(s -> s.getValue(HeartOfSpringBlock.ACTIVE) ? 15 : 6)));

    public static final RegistryObject<BlockEntityType<HeartBlockEntity>> HEART_BE = BES.register("heart_of_spring",
        () -> BlockEntityType.Builder.of(HeartBlockEntity::new, HEART_OF_SPRING.get()).build(null));

    // ---------- materiály ----------
    public static final Tier FROST_TIER = new ForgeTier(2, 280, 6.5f, 2.0f, 16, BlockTags.NEEDS_IRON_TOOL,
        () -> Ingredient.of(PramFrost.ICE_CRYSTAL.get()));

    public static final ArmorMaterial SKATES_MATERIAL = new ArmorMaterial() {
        @Override public int getDurabilityForType(ArmorItem.Type t) { return 13 * 12; }
        @Override public int getDefenseForType(ArmorItem.Type t) { return 1; }
        @Override public int getEnchantmentValue() { return 12; }
        @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_LEATHER; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.of(PramFrost.ICE_CRYSTAL.get()); }
        @Override public String getName() { return MODID + ":ice_skates"; }
        @Override public float getToughness() { return 0f; }
        @Override public float getKnockbackResistance() { return 0f; }
    };

    // ---------- předměty ----------
    public static final RegistryObject<Item> ICE_CRYSTAL = ITEMS.register("ice_crystal", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> EMBER_SHARD = ITEMS.register("ember_shard", () -> new FuelItem(new Item.Properties(), 2400));

    public static final RegistryObject<Item> ICE_PICK = ITEMS.register("ice_pick",
        () -> new IcePickItem(FROST_TIER, 1, -2.8f, new Item.Properties()));
    public static final RegistryObject<Item> FROST_BLADE = ITEMS.register("frost_blade",
        () -> new FrostBladeItem(FROST_TIER, 3, -2.4f, new Item.Properties()));
    public static final RegistryObject<Item> ICE_ARROW = ITEMS.register("ice_arrow", () -> new IceArrowItem(new Item.Properties()));
    public static final RegistryObject<Item> HAND_WARMER = ITEMS.register("hand_warmer",
        () -> new HandWarmerItem(new Item.Properties().durability(HandWarmerItem.LIFETIME_SECONDS)));
    public static final RegistryObject<Item> ICE_SKATES = ITEMS.register("ice_skates",
        () -> new IceSkatesItem(SKATES_MATERIAL, new Item.Properties()));
    public static final RegistryObject<Item> EMBER_ARROW = ITEMS.register("ember_arrow", () -> new EmberArrowItem(new Item.Properties()));

    public static final RegistryObject<Item> HEART_ITEM = ITEMS.register("heart_of_spring",
        () -> new HeartOfSpringBlock.HeartItem(HEART_OF_SPRING.get(), new Item.Properties().rarity(Rarity.EPIC)));

    static {
        for (RegistryObject<Block> b : List.of(ICE_CRYSTAL_ORE, DEEPSLATE_ICE_CRYSTAL_ORE, DEEPSLATE_EMBER_ORE,
                ICE_CRYSTAL_BLOCK, CRYSTAL_LAMP, CRYSTAL_ORNAMENT, EMBER_LANTERN))
            ITEMS.register(b.getId().getPath(), () -> new BlockItem(b.get(), new Item.Properties()));
        ITEMS.register("ember_block", () -> new FuelBlockItem(EMBER_BLOCK.get(), new Item.Properties(), 21600));
    }

    // ---------- entity ----------
    public static final RegistryObject<EntityType<IceArrowEntity>> ICE_ARROW_ENTITY = ENTITIES.register("ice_arrow",
        () -> EntityType.Builder.<IceArrowEntity>of(IceArrowEntity::new, MobCategory.MISC)
            .sized(0.5f, 0.5f).clientTrackingRange(4).updateInterval(20).build("ice_arrow"));
    public static final RegistryObject<EntityType<EmberArrowEntity>> EMBER_ARROW_ENTITY = ENTITIES.register("ember_arrow",
        () -> EntityType.Builder.<EmberArrowEntity>of(EmberArrowEntity::new, MobCategory.MISC)
            .sized(0.5f, 0.5f).clientTrackingRange(4).updateInterval(20).build("ember_arrow"));

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
        .title(Component.translatable("itemGroup.pramfrost"))
        .icon(() -> new ItemStack(ICE_CRYSTAL.get()))
        .displayItems((params, out) -> ITEMS.getEntries().forEach(e -> out.accept(e.get())))
        .build());

    public PramFrost() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        HeartConfig.load();
        BLOCKS.register(modBus); ITEMS.register(modBus); BES.register(modBus); ENTITIES.register(modBus); TABS.register(modBus);
        modBus.addListener(this::setup);
        MinecraftForge.EVENT_BUS.addListener(IceSkatesItem::onPlayerTick);
        MinecraftForge.EVENT_BUS.addListener(GiftHandler::onRightClickItem);
    }

    private void setup(FMLCommonSetupEvent e) {
        e.enqueueWork(() -> {
            DispenserBlock.registerBehavior(ICE_ARROW.get(), new AbstractProjectileDispenseBehavior() {
                @Override protected Projectile getProjectile(Level level, Position pos, ItemStack stack) {
                    IceArrowEntity a = new IceArrowEntity(level, pos.x(), pos.y(), pos.z());
                    a.pickup = AbstractArrow.Pickup.ALLOWED;
                    return a;
                }
            });
            DispenserBlock.registerBehavior(EMBER_ARROW.get(), new AbstractProjectileDispenseBehavior() {
                @Override protected Projectile getProjectile(Level level, Position pos, ItemStack stack) {
                    EmberArrowEntity a = new EmberArrowEntity(level, pos.x(), pos.y(), pos.z());
                    a.pickup = AbstractArrow.Pickup.ALLOWED;
                    return a;
                }
            });
        });
    }

    /** Předmět, který jde spálit v peci (náhrada za NeoForge data map furnace_fuels). */
    public static class FuelItem extends Item {
        private final int burn;
        public FuelItem(Properties p, int burn) { super(p); this.burn = burn; }
        @Override public int getBurnTime(ItemStack stack, @Nullable RecipeType<?> type) { return burn; }
    }

    public static class FuelBlockItem extends BlockItem {
        private final int burn;
        public FuelBlockItem(Block b, Properties p, int burn) { super(b, p); this.burn = burn; }
        @Override public int getBurnTime(ItemStack stack, @Nullable RecipeType<?> type) { return burn; }
    }
}
