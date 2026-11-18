package gtibd.crops.crop.ic2;

import gtibd.crops.crop.CropBed;
import gtibd.crops.crop.CropVanillaStem;
import gtibd.crops.crop.Ic2CropType;
import gtibd.crops.math.CropProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** Ported from IndustrialCraft 2 2.9.40. */
public class CropPumpkin extends CropVanillaStem {
    public CropPumpkin(Ic2CropType cropType) {
        super(cropType);
    }

    @Override
    public CropProperties getProperties() {
        return new CropProperties(1, 0, 1, 0, 3, 1);
    }

    @Override
    public String[] getAttributes() {
        return new String[]{"Orange", "Decoration", "Stem"};
    }

    @Override
    protected ItemStack getProduct(CropBed crop) {
        return new ItemStack(Blocks.PUMPKIN);
    }

    @Override
    protected ItemStack getBaseSeeds(CropBed crop) {
        return new ItemStack(Items.PUMPKIN_SEEDS, crop.random().nextInt(3) + 1);
    }

    @Override
    public int getGrowthDuration(CropBed crop) {
        if (crop.getCurrentAge() == this.getMaxAge() - 1) {
            return 600;
        }
        return 200;
    }
}
