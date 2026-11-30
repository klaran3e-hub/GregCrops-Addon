package gtibd.crops.crop.ic2;

import gtibd.crops.crop.CropBed;
import gtibd.crops.crop.Ic2CropCard;
import gtibd.crops.crop.Ic2CropType;
import gtibd.crops.math.CropProperties;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Ported from IndustrialCraft 2 2.9.40. */
public class CropRedWheat extends Ic2CropCard {
    public CropRedWheat(Ic2CropType cropType) {
        super(cropType);
    }

    @Override
    public String getDiscoveredBy() {
        return "raa1337";
    }

    @Override
    public CropProperties getProperties() {
        return new CropProperties(6, 3, 0, 0, 2, 0);
    }

    @Override
    public String[] getAttributes() {
        return new String[]{"Red", "Redstone", "Wheat"};
    }

    @Override
    public boolean canGrow(CropBed crop) {
        return crop.getCurrentAge() < this.getMaxAge() && crop.getLightLevel() <= 10 && crop.getLightLevel() >= 5;
    }

    @Override
    public double dropGainChance() {
        return 0.5;
    }

    @Override
    public List<ItemStack> harvestExamples() {
        return List.of(new ItemStack(Items.REDSTONE), new ItemStack(Items.WHEAT));
    }

    @Override
    public ItemStack getGain(CropBed crop) {
        BlockPos coords = crop.getPosition();
        if (crop.getWorld().getBestNeighborSignal(coords) > 0 || crop.getWorld().random.nextBoolean()) {
            return new ItemStack(Items.REDSTONE, 1);
        }
        return new ItemStack(Items.WHEAT, 1);
    }

    @Override
    public boolean isRedstoneSignalEmitter(CropBed crop) {
        return true;
    }

    @Override
    public int getEmittedRedstoneSignal(CropBed crop) {
        return crop.getCurrentAge() == this.getMaxAge() ? 15 : 0;
    }

    @Override
    public int getEmittedLight(CropBed crop) {
        return crop.getCurrentAge() == this.getMaxAge() ? 7 : 0;
    }

    @Override
    public int getGrowthDuration(CropBed crop) {
        return 600;
    }

    @Override
    public int getAgeAfterHarvest(CropBed crop) {
        return 1;
    }
}
