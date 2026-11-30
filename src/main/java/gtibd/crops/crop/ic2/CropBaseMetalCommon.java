package gtibd.crops.crop.ic2;

import gtibd.crops.crop.CropBase;
import gtibd.crops.crop.CropBed;
import gtibd.crops.crop.CropSubstrate;
import gtibd.crops.crop.Ic2CropType;
import gtibd.crops.math.CropProperties;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/** Ported from IndustrialCraft 2 2.9.40. */
public class CropBaseMetalCommon extends CropBase {
    private static final int ROOT_LENGTH = 5;
    protected final String[] cropAttributes;
    protected final Collection<TagKey<Block>> cropRootsRequirement;

    public CropBaseMetalCommon(Ic2CropType cropType, String[] cropAttributes, Collection<TagKey<Block>> cropRootsRequirement, ItemStack cropDrop) {
        super(cropType, cropDrop);
        this.cropAttributes = cropAttributes;
        this.cropRootsRequirement = cropRootsRequirement;
    }

    @Override
    public CropProperties getProperties() {
        return new CropProperties(6, 2, 0, 0, 1, 0);
    }

    @Override
    public String[] getAttributes() {
        return this.cropAttributes;
    }

    @Override
    public boolean canGrow(CropBed crop) {
        int sizeReq = this.getMaxAge() - 1;
        if (crop.getCurrentAge() < sizeReq) {
            return true;
        }
        if (crop.getCurrentAge() == sizeReq) {
            if (this.cropRootsRequirement == null || this.cropRootsRequirement.isEmpty()) {
                return true;
            }
            for (TagKey<Block> tag : this.cropRootsRequirement) {
                if (!crop.isBlockBelow(tag)) continue;
                return true;
            }
        }
        return false;
    }

    @Override
    public int getRootsLength(CropBed crop) {
        return ROOT_LENGTH;
    }

    @Override
    public Optional<CropSubstrate> growthSubstrate() {
        if (cropRootsRequirement == null || cropRootsRequirement.isEmpty()) return Optional.empty();
        return Optional.of(CropSubstrate.fromTags(cropRootsRequirement, List.of(), ROOT_LENGTH - 1, true));
    }

    @Override
    protected ItemStack getTypicalGain() {
        return this.cropDrop.copy();
    }

    @Override
    public double dropGainChance() {
        return super.dropGainChance() / 2.0;
    }

    @Override
    public int getGrowthDuration(CropBed crop) {
        if (crop.getCurrentAge() == this.getMaxAge() - 1) {
            return 2000;
        }
        return 800;
    }

    @Override
    public int getAgeAfterHarvest(CropBed crop) {
        return 1;
    }
}
