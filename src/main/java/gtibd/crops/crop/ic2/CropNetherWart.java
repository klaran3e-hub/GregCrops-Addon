package gtibd.crops.crop.ic2;

import gtibd.crops.crop.CropBed;
import gtibd.crops.crop.CropCards;
import gtibd.crops.crop.Ic2CropCard;
import gtibd.crops.crop.Ic2CropType;
import gtibd.crops.math.CropProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** Ported from IndustrialCraft 2 2.9.40. */
public class CropNetherWart extends Ic2CropCard {
    public CropNetherWart(Ic2CropType cropType) {
        super(cropType);
    }

    @Override
    public String getDiscoveredBy() {
        return "Notch";
    }

    @Override
    public CropProperties getProperties() {
        return new CropProperties(5, 4, 2, 0, 2, 1);
    }

    @Override
    public String[] getAttributes() {
        return new String[]{"Red", "Nether", "Ingredient", "Soulsand"};
    }

    @Override
    public double dropGainChance() {
        return 2.0;
    }

    @Override
    public ItemStack getGain(CropBed crop) {
        return new ItemStack(Items.NETHER_WART, 1);
    }

    @Override
    public void tick(CropBed crop) {
        if (crop.isBlockBelow(Blocks.SOUL_SAND)) {
            if (this.canGrow(crop)) {
                crop.setGrowthPoints(crop.getGrowthPoints() + 100);
            }
        } else if (crop.isBlockBelow(Blocks.SNOW) && crop.getWorld().random.nextInt(300) == 0) {
            crop.setCrop(CropCards.get("ic2", "terra_wart"));
        }
    }

    @Override
    public int getRootsLength(CropBed crop) {
        return 5;
    }
}
