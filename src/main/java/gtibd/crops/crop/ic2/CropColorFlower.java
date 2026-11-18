package gtibd.crops.crop.ic2;

import gtibd.crops.crop.CropBed;
import gtibd.crops.crop.Ic2CropCard;
import gtibd.crops.crop.Ic2CropType;
import gtibd.crops.math.CropProperties;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;

/** Ported from IndustrialCraft 2 2.9.40. */
public class CropColorFlower extends Ic2CropCard {
    public String name;
    public String[] attributes;
    public DyeColor color;

    public CropColorFlower(Ic2CropType cropType, String[] attributes, DyeColor color) {
        super(cropType);
        this.name = cropType.id();
        this.attributes = attributes;
        this.color = color;
    }

    @Override
    public String getDiscoveredBy() {
        if (this.name.equals("dandelion") || this.name.equals("rose")) {
            return "Notch";
        }
        return "Alblaka";
    }

    @Override
    public CropProperties getProperties() {
        return new CropProperties(2, 1, 1, 0, 5, 1);
    }

    @Override
    public String[] getAttributes() {
        return this.attributes;
    }

    @Override
    public boolean canGrow(CropBed crop) {
        return crop.getCurrentAge() <= this.getMaxAge() - 1 && crop.getLightLevel() >= 12;
    }

    @Override
    public ItemStack getGain(CropBed crop) {
        return new ItemStack(DyeItem.byColor(this.color));
    }

    @Override
    public int getAgeAfterHarvest(CropBed crop) {
        return this.getMaxAge() - 1;
    }

    @Override
    public int getGrowthDuration(CropBed crop) {
        if (crop.getCurrentAge() == this.getMaxAge() - 1) {
            return 600;
        }
        return 400;
    }
}
