package gtibd.crops.crop;

import gtibd.crops.GregCrops;
import gtibd.crops.machine.CropFluids;
import gtibd.crops.machine.CropMachines;
import gtibd.crops.math.CropGenetics;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class CropContent {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, GregCrops.ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, GregCrops.ID);
    private static final DeferredRegister<BlockEntityType<?>> TILES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, GregCrops.ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, GregCrops.ID);
    private static final DeferredRegister<RecipeSerializer<?>> RECIPES = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, GregCrops.ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, GregCrops.ID);
    private static final Map<String, RegistryObject<CropPlantBlock>> PLANTS = new LinkedHashMap<>();

    public static final RegistryObject<CropStickBlock> CROP_STICK = BLOCKS.register("crop_stick", CropStickBlock::new);
    public static final RegistryObject<Item> STICK_ITEM = ITEMS.register("crop_stick", () -> new BlockItem(CROP_STICK.get(), new Item.Properties()));
    public static final RegistryObject<Item> SEED_BAG = ITEMS.register("crop_seed_bag", CropSeedItem::new);
    public static final RegistryObject<Item> WEED = simple("weed");
    public static final RegistryObject<Item> COFFEE_BEANS = simple("coffee_beans");
    public static final RegistryObject<Item> COFFEE_POWDER = simple("coffee_powder");
    public static final RegistryObject<Item> HOPS = simple("hops");
    public static final RegistryObject<Item> GRIN_POWDER = simple("grin_powder");
    public static final RegistryObject<Item> TERRA_WART = ITEMS.register("terra_wart", TerraWartItem::new);
    public static final RegistryObject<Item> SCRAP = simple("scrap");
    public static final RegistryObject<Item> EMPTY_MUG = simple("empty_mug");
    public static final RegistryObject<Item> COFFEE_MUG = ITEMS.register("coffee_mug", () -> new CoffeeMug(CoffeeMug.Type.COFFEE));
    public static final RegistryObject<Item> DARK_COFFEE_MUG = ITEMS.register("dark_coffee_mug", () -> new CoffeeMug(CoffeeMug.Type.DARK));
    public static final RegistryObject<Item> COLD_COFFEE_MUG = ITEMS.register("cold_coffee_mug", () -> new CoffeeMug(CoffeeMug.Type.COLD));
    public static final RegistryObject<Item> WEEDING_TROWEL = ITEMS.register("weeding_trowel", WeedingTrowel::new);
    public static final RegistryObject<Item> HYDRATION_CELL = ITEMS.register("hydration_cell", () -> new CropTreatmentItem(false));
    public static final RegistryObject<Item> WEED_EX_CELL = ITEMS.register("weed_ex_cell", () -> new CropTreatmentItem(true));
    public static final RegistryObject<Item> WATER_CELL = simple("water_cell");
    public static final RegistryObject<Item> SALTY_ROOT = simple("salty_root");
    public static final RegistryObject<Item> CROP_ANALYZER = ITEMS.register("crop_analyzer", CropAnalyzerItem::new);
    static final RegistryObject<MenuType<CropAnalyzerMenu>> ANALYZER_MENU =
            MENUS.register("crop_analyzer", () -> IForgeMenuType.create(CropAnalyzerMenu::read));
    static final RegistryObject<RecipeSerializer<FluidShapelessRecipe>> FLUID_SHAPELESS =
            RECIPES.register("fluid_shapeless", FluidShapelessRecipe.Serializer::new);

    public static final RegistryObject<BlockEntityType<CropBed>> CROP_BED = TILES.register("crop", () ->
            BlockEntityType.Builder.of(CropBed::new, BLOCKS.getEntries().stream().map(RegistryObject::get)
                    .filter(CropBedBlock.class::isInstance).toArray(Block[]::new)).build(null));

    static {
        for (Ic2CropType crop : Ic2CropType.values()) {
            registerPlant("ic2:" + crop.id(), crop.id() + "_crop", crop == Ic2CropType.redWheat ? crop.maxAge() : -1);
        }
        for (String id : GtCropCatalog.IDS) registerPlant("gregtech:" + id, "gt5_" + id + "_crop", -1);
        registerPlant("goodgenerator:saltroot", "saltroot_crop", -1);
        registerPlant("miscutils:hemp", "hemp_crop", -1);
        GtCropDrop.register();
        TABS.register("crops", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.gtibdcrops.crops"))
                .icon(() -> STICK_ITEM.get().getDefaultInstance())
                .displayItems((parameters, output) -> {
                    ITEMS.getEntries().forEach(item -> {
                        if (item != SEED_BAG) output.accept(item.get());
                    });
                    output.accept(CropFluids.WEED_EX_BUCKET.get());
                    for (CropCard crop : CropCards.all()) {
                        output.accept(CropSeedItem.create(crop, new CropGenetics(1, 1, 1), 4));
                    }
                    CropMachines.fillCreativeTab(output);
                }).build());
    }

    private CropContent() {}

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TILES.register(bus);
        TABS.register(bus);
        RECIPES.register(bus);
        MENUS.register(bus);
    }

    public static void registerGtCropCards() {
        GtCropCatalog.register();
    }

    static void registerPlant(String key, String blockId, int lightAge) {
        PLANTS.put(key, BLOCKS.register(blockId, () -> new CropPlantBlock(key, lightAge)));
    }

    static CropPlantBlock plant(CropCard card) {
        return PLANTS.get(card.key()).get();
    }

    private static RegistryObject<Item> simple(String id) {
        return ITEMS.register(id, () -> new Item(new Item.Properties()));
    }

    static RegistryObject<Item> registerItem(String id, Supplier<Item> factory) {
        return ITEMS.register(id, factory);
    }

    public static TagKey<Block> blockTag(String name) {
        return TagKey.create(Registries.BLOCK, new ResourceLocation("forge", name));
    }

    public static ItemStack gtItem(String name) {
        return item("gtceu", name);
    }

    public static void useWeedExCharge(ItemStack stack) {
        if (stack.getItem() instanceof CropTreatmentItem treatment) treatment.useCharge(stack);
    }

    public static boolean isFertilizer(ItemStack stack) {
        return !stack.isEmpty() && stack.is(gtItem("fertilizer").getItem());
    }

    public static ItemStack item(String namespace, String name) {
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(namespace, name));
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }
}
