package gtibd.crops.crop;



/** Ported from IndustrialCraft 2 2.9.40. */
public abstract class CropVanillaStem extends CropVanilla {
    public CropVanillaStem(Ic2CropType cropType) {
        super(cropType);
    }

    @Override
    public int getWeightInfluences(CropBed crop, int humidity, int nutrients, int air) {
        return (int)((double)humidity * 1.1 + (double)nutrients * 0.9 + (double)air);
    }

    @Override
    public int getAgeAfterHarvest(CropBed crop) {
        return this.getMaxAge() - 1;
    }
}
