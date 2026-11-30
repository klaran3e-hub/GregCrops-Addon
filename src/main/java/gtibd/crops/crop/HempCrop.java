package gtibd.crops.crop;

import gtibd.crops.math.CropProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** GT++ Crop_Hemp and its inherited BaseAestheticCrop rules. */
final class HempCrop extends LegacyCropCard {
    HempCrop() {
        super("miscutils", "hemp", 3);
    }

    @Override
    public String getDiscoveredBy() { return "Alkalus"; }

    @Override
    public String[] getAttributes() { return new String[]{"Green", "Soil", "Orange"}; }

    @Override
    public CropProperties getProperties() { return new CropProperties(2, 0, 0, 0, 4, 0); }

    @Override
    public int getRootsLength(CropBed crop) { return 3; }

    @Override
    public boolean canCross(CropBed crop) { return crop.getCurrentAge() == getMaxAge(); }

    @Override
    public int getGrowthDuration(CropBed crop) { return 550; }

    @Override
    public int getWeightInfluences(CropBed crop, int humidity, int nutrients, int air) {
        return (int) (humidity * 1.2 + nutrients * 0.9 + air * 0.9);
    }

    @Override
    protected ItemStack getTypicalGain() { return new ItemStack(Items.STRING); }

    @Override
    public ItemStack getGain(CropBed crop) { return getTypicalGain().copyWithCount(1 + crop.random().nextInt(3)); }
}
