package gtibd.crops.crop.ic2;

import gtibd.crops.crop.CropBed;
import gtibd.crops.crop.CropCards;
import gtibd.crops.crop.CropContent;
import gtibd.crops.crop.Ic2CropCard;
import gtibd.crops.crop.Ic2CropType;
import gtibd.crops.math.CropProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

/** Ported from IndustrialCraft 2 2.9.40. */
public class CropTerraWart extends Ic2CropCard {
    public CropTerraWart(Ic2CropType cropType) {
        super(cropType);
    }

    @Override
    public CropProperties getProperties() {
        return new CropProperties(5, 2, 4, 0, 3, 0);
    }

    @Override
    public String[] getAttributes() {
        return new String[]{"Blue", "Aether", "Consumable", "Snow"};
    }

    @Override
    public double dropGainChance() {
        return 0.8;
    }

    @Override
    public ItemStack getGain(CropBed crop) {
        return new ItemStack(CropContent.TERRA_WART.get());
    }

    @Override
    public void tick(CropBed crop) {
        if (crop.isBlockBelow(Blocks.SNOW)) {
            if (this.canGrow(crop)) {
                crop.setGrowthPoints(crop.getGrowthPoints() + 100);
            }
        } else if (crop.isBlockBelow(Blocks.SOUL_SAND) && crop.getWorld().random.nextInt(300) == 0) {
            crop.setCrop(CropCards.get("ic2", "nether_wart"));
        }
    }

    @Override
    public int getRootsLength(CropBed crop) {
        return 5;
    }
}
