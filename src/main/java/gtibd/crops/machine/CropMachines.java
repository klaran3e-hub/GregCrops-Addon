package gtibd.crops.machine;

import gtibd.crops.GregCrops;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class CropMachines {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, GregCrops.ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, GregCrops.ID);
    private static final DeferredRegister<BlockEntityType<?>> TILES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, GregCrops.ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, GregCrops.ID);
    private static final Map<CropMachineKind, RegistryObject<CropMachineBlock>> MACHINES = new EnumMap<>(CropMachineKind.class);

    static final RegistryObject<BlockEntityType<CropMachine>> TILE = TILES.register("crop_machine", () ->
            BlockEntityType.Builder.of(CropMachine::new, MACHINES.values().stream().map(RegistryObject::get).toArray(Block[]::new)).build(null));
    public static final RegistryObject<MenuType<CropMachineMenu>> MENU = MENUS.register("crop_machine", () ->
            IForgeMenuType.create(CropMachineMenu::read));

    static {
        for (CropMachineKind kind : CropMachineKind.values()) {
            RegistryObject<CropMachineBlock> block = BLOCKS.register(kind.id, () -> new CropMachineBlock(kind));
            MACHINES.put(kind, block);
            ITEMS.register(kind.id, () -> new BlockItem(block.get(), new Item.Properties()));
        }
    }

    private CropMachines() {}

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TILES.register(bus);
        MENUS.register(bus);
    }

    public static void fillCreativeTab(CreativeModeTab.Output output) {
        ITEMS.getEntries().forEach(item -> output.accept(item.get()));
        output.accept(CropFluids.WEED_EX_BUCKET.get());
    }
}
