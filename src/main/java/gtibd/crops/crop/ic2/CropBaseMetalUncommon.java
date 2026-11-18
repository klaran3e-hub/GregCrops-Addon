package gtibd.crops.crop.ic2;

import gtibd.crops.crop.CropBed;
import gtibd.crops.crop.Ic2CropType;
import gtibd.crops.math.CropProperties;
import java.util.Collection;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/** Ported from IndustrialCraft 2 2.9.40. */
public class CropBaseMetalUncommon extends CropBaseMetalCommon {
    public CropBaseMetalUncommon(Ic2CropType cropType, String[] cropAttributes, Collection<TagKey<Block>> cropRootsRequirement, ItemStack cropDrop) {
        super(cropType, cropAttributes, cropRootsRequirement, cropDrop);
    }

    @Override
    public CropProperties getProperties() {
        return new CropProperties(6, 2, 0, 0, 2, 0);
    }

    @Override
    public double dropGainChance() {
        return Math.pow(0.95, this.getProperties().tier());
    }

    @Override
    public int getGrowthDuration(CropBed crop) {
        if (crop.getCurrentAge() == this.getMaxAge() - 1) {
            return 2200;
        }
        return 750;
    }
}
