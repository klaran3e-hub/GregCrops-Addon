package gtibd.crops.crop;

import gtibd.crops.math.CropProperties;
import net.minecraft.world.item.ItemStack;

/** Good Generator's GGCropsSaltyRoot. */
final class SaltyRootCrop extends LegacyCropCard {
    SaltyRootCrop() {
        super("goodgenerator", "saltroot", 3);
    }

    @Override
    public String getUnlocalizedName() { return "crops.saltroot"; }

    @Override
    public String getDiscoveredBy() { return "GlodBlock"; }

    @Override
    public String[] getAttributes() { return new String[]{"Salt", "Gray", "Root", "Hydrophobic"}; }

    @Override
    public CropProperties getProperties() { return new CropProperties(4, 0, 0, 0, 0, 0); }

    @Override
    public boolean canCross(CropBed crop) { return crop.getCurrentAge() > 1; }

    @Override
    public double dropGainChance() { return 4.0; }

    @Override
    public int getWeightInfluences(CropBed crop, int humidity, int nutrients, int air) {
        return -humidity + nutrients * 2 + air;
    }

    @Override
    public ItemStack getGain(CropBed crop) { return CropContent.SALTY_ROOT.get().getDefaultInstance(); }
}
