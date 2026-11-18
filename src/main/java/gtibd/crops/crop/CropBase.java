package gtibd.crops.crop;

import net.minecraft.world.item.ItemStack;

/** Ported from IndustrialCraft 2 2.9.40. */
public abstract class CropBase extends Ic2CropCard {
    protected final ItemStack cropDrop;

    public CropBase(Ic2CropType cropType, ItemStack cropDrop) {
        super(cropType);
        this.cropDrop = cropDrop;
    }
}
