package gtibd.crops.crop;

import gtibd.crops.GregCrops;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StemBlock;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = GregCrops.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class CropRenderColors {
    private CropRenderColors() {}

    @SubscribeEvent
    public static void register(RegisterColorHandlersEvent.Block event) {
        BlockColors colors = event.getBlockColors();
        event.register((state, level, position, index) ->
                colors.getColor(Blocks.SUGAR_CANE.defaultBlockState(), level, position, index), block("reed_crop"));
        registerStem(event, "melon_crop", Blocks.MELON_STEM);
        registerStem(event, "pumpkin_crop", Blocks.PUMPKIN_STEM);
    }

    private static void registerStem(RegisterColorHandlersEvent.Block event, String id, Block vanillaStem) {
        event.register((state, level, position, index) -> {
            int age = Mth.clamp(Math.round(state.getValue(CropPlantBlock.AGE) * 7 / 3.0f), 0, 7);
            return event.getBlockColors().getColor(vanillaStem.defaultBlockState().setValue(StemBlock.AGE, age),
                    level, position, index);
        }, block(id));
    }

    private static Block block(String id) {
        return ForgeRegistries.BLOCKS.getValue(GregCrops.id(id));
    }
}
