package gtibd.crops.crop.ic2;

import gtibd.crops.crop.CropBed;
import gtibd.crops.crop.Ic2CropCard;
import gtibd.crops.crop.Ic2CropType;
import gtibd.crops.math.CropProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Ported from IndustrialCraft 2 2.9.40. */
public class CropFlax extends Ic2CropCard {
    public CropFlax(Ic2CropType cropType) {
        super(cropType);
    }

    @Override
    public String getDiscoveredBy() {
        return "Eloraam";
    }

    @Override
    public CropProperties getProperties() {
        return new CropProperties(2, 1, 1, 2, 0, 1);
    }

    @Override
    public String[] getAttributes() {
        return new String[]{"Silk", "Vine", "Addictive"};
    }

    @Override
    public boolean canGrow(CropBed crop) {
        return crop.getCurrentAge() < this.getMaxAge() && crop.getLightLevel() >= 9;
    }

    @Override
    public ItemStack getGain(CropBed crop) {
        return new ItemStack(Items.STRING);
    }

    @Override
    public int getAgeAfterHarvest(CropBed crop) {
        return 0;
    }
}
