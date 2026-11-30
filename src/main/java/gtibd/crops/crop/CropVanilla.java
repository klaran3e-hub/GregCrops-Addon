package gtibd.crops.crop;

import net.minecraft.world.item.ItemStack;

/** Ported from IndustrialCraft 2 2.9.40. */
public abstract class CropVanilla extends Ic2CropCard {
    public CropVanilla(Ic2CropType cropType) {
        super(cropType);
    }

    @Override
    public String getDiscoveredBy() {
        return "Notch";
    }

    @Override
    public boolean canGrow(CropBed crop) {
        return crop.getCurrentAge() < this.getMaxAge() && crop.getLightLevel() >= 9;
    }

    protected abstract ItemStack getBaseSeeds(CropBed crop);

    protected ItemStack getProduct(CropBed crop) { return getTypicalGain(); }

    @Override
    public ItemStack getGain(CropBed crop) {
        return getProduct(crop);
    }

    @Override
    public ItemStack getSeeds(CropBed crop) {
        if (crop.getStatGain() <= 1 && crop.getStatGrowth() <= 1 && crop.getStatResistance() <= 1) {
            return getBaseSeeds(crop);
        }
        return super.getSeeds(crop);
    }
}
