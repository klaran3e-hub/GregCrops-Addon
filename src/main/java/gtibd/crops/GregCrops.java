package gtibd.crops;

import gtibd.crops.crop.CropBed;
import gtibd.crops.crop.CropCards;
import gtibd.crops.crop.CropContent;
import gtibd.crops.crop.Ic2Crops;
import gtibd.crops.machine.CropFluids;
import gtibd.crops.machine.CropMachines;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(GregCrops.ID)
public final class GregCrops {
    public static final String ID = "gtibdcrops";

    public GregCrops() {
        var modBus = FMLJavaModLoadingContext.get().getModEventBus();
        CropContent.register(modBus);
        CropFluids.register(modBus);
        CropMachines.register(modBus);
        modBus.addListener(this::setup);
        MinecraftForge.EVENT_BUS.addListener(this::clickCrop);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(ID, path);
    }

    private void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            Ic2Crops.register();
            CropContent.registerGtCropCards();
            CropCards.finishRegistration();
        });
    }

    private void clickCrop(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getEntity().getAbilities().instabuild ||
                (event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START &&
                        event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.CLIENT_HOLD)) {
            return;
        }
        if (event.getLevel().getBlockEntity(event.getPos()) instanceof CropBed bed && bed.handlesLeftClick()) {
            if (!event.getLevel().isClientSide) bed.leftClick(event.getEntity());
            event.setUseBlock(Event.Result.DENY);
            event.setCanceled(true);
        }
    }
}
