package gtibd.crops.crop.ic2;

import gtibd.crops.crop.CropBed;
import gtibd.crops.crop.CropVanilla;
import gtibd.crops.crop.Ic2CropType;
import gtibd.crops.math.CropProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Ported from IndustrialCraft 2 2.9.40. */
public class CropBeetroots extends CropVanilla {
    public CropBeetroots(Ic2CropType cropType) {
        super(cropType);
    }

    @Override
    public CropProperties getProperties() {
        return new CropProperties(1, 0, 4, 0, 1, 2);
    }

    @Override
    public String[] getAttributes() {
        return new String[]{"Red", "Food", "Beetroot"};
    }

    @Override
    public ItemStack getProduct(CropBed crop) {
        return getTypicalGain();
    }

    @Override
    protected ItemStack getTypicalGain() {
        return new ItemStack(Items.BEETROOT, 1);
    }

    @Override
    public ItemStack getBaseSeeds(CropBed crop) {
        return new ItemStack(Items.BEETROOT_SEEDS);
    }
}
