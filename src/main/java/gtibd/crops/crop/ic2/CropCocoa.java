package gtibd.crops.crop.ic2;

import gtibd.crops.crop.CropBed;
import gtibd.crops.crop.Ic2CropCard;
import gtibd.crops.crop.Ic2CropType;
import gtibd.crops.math.CropProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Ported from IndustrialCraft 2 2.9.40. */
public class CropCocoa extends Ic2CropCard {
    public CropCocoa(Ic2CropType cropType) {
        super(cropType);
    }

    @Override
    public String getDiscoveredBy() {
        return "Notch";
    }

    @Override
    public CropProperties getProperties() {
        return new CropProperties(3, 1, 3, 0, 4, 0);
    }

    @Override
    public String[] getAttributes() {
        return new String[]{"Brown", "Food", "Stem"};
    }

    @Override
    public boolean canGrow(CropBed crop) {
        return crop.getCurrentAge() <= this.getMaxAge() - 1 && crop.getStorageNutrients() >= 3;
    }

    @Override
    public int getWeightInfluences(CropBed crop, int humidity, int nutrients, int air) {
        return (int)((double)humidity * 0.8 + (double)nutrients * 1.3 + (double)air * 0.9);
    }

    @Override
    public ItemStack getGain(CropBed crop) {
        return new ItemStack(Items.COCOA_BEANS);
    }

    @Override
    public int getGrowthDuration(CropBed crop) {
        if (crop.getCurrentAge() == this.getMaxAge() - 1) {
            return 900;
        }
        return 400;
    }

    @Override
    public int getAgeAfterHarvest(CropBed crop) {
        return this.getMaxAge() - 1;
    }
}
