package gtibd.crops.crop.ic2;

import gtibd.crops.crop.CropBase;
import gtibd.crops.crop.CropBed;
import gtibd.crops.crop.Ic2CropType;
import gtibd.crops.math.CropProperties;
import net.minecraft.world.item.ItemStack;

/** Ported from IndustrialCraft 2 2.9.40. */
public class CropBaseMushroom extends CropBase {
    protected final String[] cropAttributes;

    public CropBaseMushroom(Ic2CropType cropType, String[] cropAttributes, ItemStack cropDrop) {
        super(cropType, cropDrop);
        this.cropAttributes = cropAttributes;
    }

    @Override
    public CropProperties getProperties() {
        return new CropProperties(2, 0, 4, 0, 0, 4);
    }

    @Override
    public String[] getAttributes() {
        return this.cropAttributes;
    }

    @Override
    public ItemStack getGain(CropBed crop) {
        return this.cropDrop.copy();
    }

    @Override
    public int getGrowthDuration(CropBed crop) {
        return 200;
    }
}
