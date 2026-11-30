package gtibd.crops.crop.ic2;

import gtibd.crops.crop.CropBed;
import gtibd.crops.crop.CropVanillaStem;
import gtibd.crops.crop.Ic2CropType;
import gtibd.crops.math.CropProperties;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** Ported from IndustrialCraft 2 2.9.40. */
public class CropMelon extends CropVanillaStem {
    public CropMelon(Ic2CropType cropType) {
        super(cropType);
    }

    @Override
    public String getDiscoveredBy() {
        return "Chao";
    }

    @Override
    public CropProperties getProperties() {
        return new CropProperties(2, 0, 4, 0, 2, 0);
    }

    @Override
    public String[] getAttributes() {
        return new String[]{"Green", "Food", "Stem"};
    }

    @Override
    public List<ItemStack> harvestExamples() {
        return List.of(new ItemStack(Blocks.MELON), new ItemStack(Items.MELON_SLICE));
    }

    @Override
    protected ItemStack getProduct(CropBed crop) {
        if (crop.random().nextInt(3) == 0) {
            return new ItemStack(Blocks.MELON);
        }
        return new ItemStack(Items.MELON_SLICE, crop.random().nextInt(4) + 2);
    }

    @Override
    protected ItemStack getBaseSeeds(CropBed crop) {
        return new ItemStack(Items.MELON_SEEDS, crop.random().nextInt(2) + 1);
    }

    @Override
    public int getGrowthDuration(CropBed crop) {
        if (crop.getCurrentAge() == this.getMaxAge() - 1) {
            return 700;
        }
        return 250;
    }
}
