package gtibd.crops.machine;

import gtibd.crops.GregCrops;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class CropFluids {
    private static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, GregCrops.ID);
    private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, GregCrops.ID);
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, GregCrops.ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, GregCrops.ID);
    public static final int WEED_EX_TINT = -16298220;

    private static final RegistryObject<FluidType> WEED_EX_TYPE = TYPES.register("weed_ex", () -> new FluidType(
            FluidType.Properties.create().density(1000).viscosity(1000).temperature(300).lightLevel(0)) {
        @Override
        public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
            consumer.accept(new IClientFluidTypeExtensions() {
                @Override
                public ResourceLocation getStillTexture() { return GregCrops.id("blocks/fluid/weed_ex_still"); }
                @Override
                public ResourceLocation getFlowingTexture() { return getStillTexture(); }
                @Override
                public int getTintColor() { return WEED_EX_TINT; }
            });
        }
    });
    public static final RegistryObject<ForgeFlowingFluid.Source> WEED_EX = FLUIDS.register("weed_ex", () -> new ForgeFlowingFluid.Source(properties()));
    private static final RegistryObject<ForgeFlowingFluid.Flowing> FLOWING_WEED_EX = FLUIDS.register("flowing_weed_ex", () -> new ForgeFlowingFluid.Flowing(properties()));
    private static final RegistryObject<LiquidBlock> WEED_EX_BLOCK = BLOCKS.register("weed_ex", () ->
            new LiquidBlock(WEED_EX, BlockBehaviour.Properties.of().liquid().noCollission().noLootTable().strength(100)));
    public static final RegistryObject<Item> WEED_EX_BUCKET = ITEMS.register("weed_ex_bucket", () ->
            new BucketItem(WEED_EX, new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));

    private CropFluids() {}

    private static ForgeFlowingFluid.Properties properties() {
        return new ForgeFlowingFluid.Properties(WEED_EX_TYPE, WEED_EX, FLOWING_WEED_EX).block(WEED_EX_BLOCK).bucket(WEED_EX_BUCKET);
    }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        FLUIDS.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
    }
}
