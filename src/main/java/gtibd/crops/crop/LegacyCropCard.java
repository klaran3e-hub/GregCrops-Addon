package gtibd.crops.crop;

import gtibd.crops.math.Ic2CropMath;

/** Stage numbering and shared defaults of IC2 2.2.828 crop cards. */
abstract class LegacyCropCard extends CropCard {
    protected LegacyCropCard(String owner, String id, int maxAge) {
        super(owner, id, maxAge);
    }

    @Override
    public final int initialAge() { return 1; }

    @Override
    public int getAgeAfterHarvest(CropBed crop) { return 1; }

    @Override
    public double dropGainChance() { return (float) super.dropGainChance(); }

    @Override
    public float dropSeedChance(CropBed crop) {
        return Ic2CropMath.seedChance(Math.max(0, crop.getCurrentAge() - 1), getProperties().tier());
    }

    @Override
    public boolean isWeed(CropBed crop) { return crop.getCurrentAge() >= 2 && crop.getStatGrowth() >= 24; }
}
