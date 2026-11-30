package gtibd.crops.crop.ic2;

import gtibd.crops.crop.CropBed;
import gtibd.crops.crop.CropContent;
import gtibd.crops.crop.Ic2CropCard;
import gtibd.crops.crop.Ic2CropType;
import gtibd.crops.math.CropProperties;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Ported from IndustrialCraft 2 2.9.40. */
public class CropStickyReed extends Ic2CropCard {
    public CropStickyReed(Ic2CropType cropType) {
        super(cropType);
    }

    @Override
    public String getDiscoveredBy() {
        return "raa1337";
    }

    @Override
    public CropProperties getProperties() {
        return new CropProperties(4, 2, 0, 1, 0, 1);
    }

    @Override
    public String[] getAttributes() {
        return new String[]{"Reed", "Resin"};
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
    public List<ItemStack> harvestExamples() {
        return List.of(CropContent.gtItem("sticky_resin"), new ItemStack(Items.SUGAR_CANE));
    }

    @Override
    public ItemStack getGain(CropBed crop) {
        if (crop.getCurrentAge() <= this.getMaxAge() - 1) {
            return new ItemStack(Items.SUGAR_CANE, crop.getCurrentAge());
        }
        return CropContent.gtItem("sticky_resin");
    }

    @Override
    public int getAgeAfterHarvest(CropBed crop) {
        if (crop.getCurrentAge() == this.getMaxAge()) {
            return 2 - crop.random().nextInt(2);
        }
        return 0;
    }

    @Override
    public boolean onEntityCollision(CropBed crop, Entity entity) {
        return false;
    }

    @Override
    public int getGrowthDuration(CropBed crop) {
        if (crop.getCurrentAge() == this.getMaxAge()) {
            return 400;
        }
        return 100;
    }
}
