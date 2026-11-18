package gtibd.crops.crop.ic2;

import gtibd.crops.crop.CropBed;
import gtibd.crops.crop.CropVanilla;
import gtibd.crops.crop.Ic2CropType;
import gtibd.crops.math.CropProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Ported from IndustrialCraft 2 2.9.40. */
public class CropWheat extends CropVanilla {
    public CropWheat(Ic2CropType cropType) {
        super(cropType);
    }

    @Override
    public CropProperties getProperties() {
        return new CropProperties(1, 0, 4, 0, 0, 2);
    }

    @Override
    public String[] getAttributes() {
        return new String[]{"Yellow", "Food", "Wheat"};
    }

    @Override
    public ItemStack getProduct(CropBed crop) {
        return new ItemStack(Items.WHEAT, 1);
    }

    @Override
    public ItemStack getBaseSeeds(CropBed crop) {
        return new ItemStack(Items.WHEAT_SEEDS);
    }

    @Override
    public int getAgeAfterHarvest(CropBed crop) {
        return 2;
    }
}
