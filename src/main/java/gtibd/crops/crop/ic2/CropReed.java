package gtibd.crops.crop.ic2;

import gtibd.crops.crop.CropBed;
import gtibd.crops.crop.Ic2CropCard;
import gtibd.crops.crop.Ic2CropType;
import gtibd.crops.math.CropProperties;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Ported from IndustrialCraft 2 2.9.40. */
public class CropReed extends Ic2CropCard {
    public CropReed(Ic2CropType cropType) {
        super(cropType);
    }

    @Override
    public String getDiscoveredBy() {
        return "Notch";
    }

    @Override
    public CropProperties getProperties() {
        return new CropProperties(2, 0, 0, 1, 0, 2);
    }

    @Override
    public String[] getAttributes() {
        return new String[]{"Reed"};
    }

    @Override
    public int getWeightInfluences(CropBed crop, int humidity, int nutrients, int air) {
        return (int)((double)humidity * 1.2 + (double)nutrients + (double)air * 0.8);
    }

    @Override
    public boolean canBeHarvested(CropBed crop) {
        return crop.getCurrentAge() > 0;
    }

    @Override
    public ItemStack getGain(CropBed crop) {
        return new ItemStack(Items.SUGAR_CANE, crop.getCurrentAge());
    }

    @Override
    public boolean onEntityCollision(CropBed crop, Entity entity) {
        return false;
    }

    @Override
    public int getGrowthDuration(CropBed crop) {
        return 200;
    }
}
