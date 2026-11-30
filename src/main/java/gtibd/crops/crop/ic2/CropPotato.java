package gtibd.crops.crop.ic2;

import gtibd.crops.crop.CropBed;
import gtibd.crops.crop.Ic2CropCard;
import gtibd.crops.crop.Ic2CropType;
import gtibd.crops.math.CropProperties;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Ported from IndustrialCraft 2 2.9.40. */
public class CropPotato extends Ic2CropCard {
    public CropPotato(Ic2CropType cropType) {
        super(cropType);
    }

    @Override
    public CropProperties getProperties() {
        return new CropProperties(2, 0, 4, 0, 0, 2);
    }

    @Override
    public String[] getAttributes() {
        return new String[]{"Yellow", "Food", "Potato"};
    }

    @Override
    public boolean canGrow(CropBed crop) {
        return crop.getCurrentAge() < 4 && crop.getLightLevel() >= 9;
    }

    @Override
    public int getOptimalHarvestAge(CropBed crop) {
        return this.getMaxAge() - 1;
    }

    @Override
    public boolean canBeHarvested(CropBed crop) {
        return crop.getCurrentAge() >= this.getMaxAge() - 1;
    }

    @Override
    public List<ItemStack> harvestExamples() {
        return List.of(new ItemStack(Items.POTATO), new ItemStack(Items.POISONOUS_POTATO));
    }

    @Override
    public ItemStack getGain(CropBed crop) {
        if (crop.getCurrentAge() >= this.getMaxAge() && crop.random().nextInt(20) <= 0) {
            return new ItemStack(Items.POISONOUS_POTATO);
        }
        if (crop.getCurrentAge() >= this.getMaxAge() - 1) {
            return new ItemStack(Items.POTATO);
        }
        return ItemStack.EMPTY;
    }
}
