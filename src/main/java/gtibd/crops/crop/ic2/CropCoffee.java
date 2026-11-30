package gtibd.crops.crop.ic2;

import gtibd.crops.crop.CropBed;
import gtibd.crops.crop.CropContent;
import gtibd.crops.crop.Ic2CropCard;
import gtibd.crops.crop.Ic2CropType;
import gtibd.crops.math.CropProperties;
import net.minecraft.world.item.ItemStack;

/** Ported from IndustrialCraft 2 2.9.40. */
public class CropCoffee extends Ic2CropCard {
    public CropCoffee(Ic2CropType cropType) {
        super(cropType);
    }

    @Override
    public String getDiscoveredBy() {
        return "Snoochy";
    }

    @Override
    public CropProperties getProperties() {
        return new CropProperties(7, 1, 4, 1, 2, 0);
    }

    @Override
    public String[] getAttributes() {
        return new String[]{"Leaves", "Ingredient", "Beans"};
    }

    @Override
    public boolean canGrow(CropBed crop) {
        return crop.getCurrentAge() < this.getMaxAge() && crop.getLightLevel() >= 9;
    }

    @Override
    public int getWeightInfluences(CropBed crop, int humidity, int nutrients, int air) {
        return (int)(0.4 * (double)humidity + 1.4 * (double)nutrients + 1.2 * (double)air);
    }

    @Override
    public int getGrowthDuration(CropBed crop) {
        if (crop.getCurrentAge() == this.getMaxAge() - 2) {
            return (int)((double)super.getGrowthDuration(crop) * 0.5);
        }
        if (crop.getCurrentAge() == this.getMaxAge() - 1) {
            return (int)((double)super.getGrowthDuration(crop) * 1.5);
        }
        return super.getGrowthDuration(crop);
    }

    @Override
    public boolean canBeHarvested(CropBed crop) {
        return crop.getCurrentAge() >= this.getMaxAge() - 1;
    }

    @Override
    protected ItemStack getTypicalGain() { return new ItemStack(CropContent.COFFEE_BEANS.get()); }

    @Override
    public ItemStack getGain(CropBed crop) {
        if (crop.getCurrentAge() == this.getMaxAge() - 1) {
            return ItemStack.EMPTY;
        }
        return getTypicalGain();
    }

    @Override
    public int getAgeAfterHarvest(CropBed crop) {
        return this.getMaxAge() - 2;
    }
}
