package gtibd.crops.machine;

import gtibd.crops.GregCrops;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

/**
 * Crop Harvester status for Jade. GregTech's own providers already draw the energy bar,
 * the cycle progress and "Working Disabled" from the machine's capabilities.
 */
@WailaPlugin
public final class CropMachineJade implements IWailaPlugin, IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    private static final ResourceLocation UID = GregCrops.id("crop_manager");
    private static final String STATUS = "CropManagerStatus";

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(this, CropMachine.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(this, CropMachineBlock.class);
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof CropMachine machine) data.putByte(STATUS, (byte) machine.status().ordinal());
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains(STATUS) || !(accessor.getBlock() instanceof CropMachineBlock block)) return;
        CropMachine.Status status = CropMachine.Status.of(data.getByte(STATUS));
        if (status == CropMachine.Status.PAUSED) return;
        tooltip.add(status.text());
        if (status == CropMachine.Status.WORKING) {
            tooltip.add(Component.translatable("gtibdcrops.crop_manager.energy.draw", block.kind.draw()));
        }
    }

    @Override
    public ResourceLocation getUid() { return UID; }
}
