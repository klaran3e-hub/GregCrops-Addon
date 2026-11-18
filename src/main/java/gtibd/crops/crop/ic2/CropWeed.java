package gtibd.crops.crop.ic2;

import gtibd.crops.crop.CropBed;
import gtibd.crops.crop.Ic2CropCard;
import gtibd.crops.crop.Ic2CropType;
import gtibd.crops.math.CropProperties;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Ported from IndustrialCraft 2 2.9.40. */
public class CropWeed extends Ic2CropCard {
    public CropWeed(Ic2CropType cropType) {
        super(cropType);
    }

    @Override
    public CropProperties getProperties() {
        return new CropProperties(0, 0, 0, 1, 0, 5);
    }

    @Override
    public String[] getAttributes() {
        return new String[]{"Weed", "Bad"};
    }

    @Override
    public int getOptimalHarvestAge(CropBed crop) {
        return 1;
    }

    @Override
    public boolean onLeftClick(CropBed crop, Player player) {
        return false;
    }

    @Override
    public boolean canBeHarvested(CropBed crop) {
        return false;
    }

    @Override
    public ItemStack getGain(CropBed crop) {
        return ItemStack.EMPTY;
    }

    @Override
    public int getGrowthDuration(CropBed crop) {
        return 300;
    }

    @Override
    public boolean onEntityCollision(CropBed crop, Entity entity) {
        return false;
    }
}
