package gtibd.crops.crop.ic2;

import gtibd.crops.crop.CropBed;
import gtibd.crops.crop.CropContent;
import gtibd.crops.crop.Ic2CropCard;
import gtibd.crops.crop.Ic2CropType;
import gtibd.crops.math.CropProperties;
import net.minecraft.world.item.ItemStack;

/** Ported from IndustrialCraft 2 2.9.40. */
public class CropHops extends Ic2CropCard {
    public CropHops(Ic2CropType cropType) {
        super(cropType);
    }

    @Override
    public CropProperties getProperties() {
        return new CropProperties(5, 2, 2, 0, 1, 1);
    }

    @Override
    public String[] getAttributes() {
        return new String[]{"Green", "Ingredient", "Wheat"};
    }

    @Override
    public int getGrowthDuration(CropBed crop) {
        return 600;
    }

    @Override
    public boolean canGrow(CropBed crop) {
        return crop.getCurrentAge() < this.getMaxAge() && crop.getLightLevel() >= 9;
    }

    @Override
    public ItemStack getGain(CropBed crop) {
        return new ItemStack(CropContent.HOPS.get());
    }

    @Override
    public int getAgeAfterHarvest(CropBed crop) {
        return 2;
    }
}
