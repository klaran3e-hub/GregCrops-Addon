package gtibd.crops.crop.ic2;

import gtibd.crops.crop.CropBase;
import gtibd.crops.crop.CropBed;
import gtibd.crops.crop.Ic2CropType;
import gtibd.crops.math.CropProperties;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Ported from IndustrialCraft 2 2.9.40. */
public class CropBaseSapling extends CropBase {
    protected final String saplingName;
    protected final ItemStack cropSapling;

    public CropBaseSapling(Ic2CropType cropType, String saplingName, ItemStack cropDrop, ItemStack cropSapling) {
        super(cropType, cropDrop);
        this.saplingName = "ic2.crop." + saplingName;
        this.cropSapling = cropSapling;
    }

    @Override
    public String getSeedType() {
        return this.saplingName;
    }

    @Override
    public String getDiscoveredBy() {
        return "Speiger";
    }

    @Override
    public CropProperties getProperties() {
        return new CropProperties(3, 1, 0, 4, 4, 0);
    }

    @Override
    public String[] getAttributes() {
        return new String[]{"Leaves", "Sapling", "Green"};
    }

    @Override
    public boolean canGrow(CropBed crop) {
        return crop.getCurrentAge() < this.getMaxAge() && crop.getLightLevel() >= 9;
    }

    @Override
    public List<ItemStack> harvestExamples() {
        if (getId().equalsIgnoreCase("oak_sapling")) {
            return List.of(cropDrop.copy(), cropSapling.copy(), new ItemStack(Items.APPLE));
        }
        return List.of(cropDrop.copy(), cropSapling.copy());
    }

    @Override
    public ItemStack[] getGains(CropBed crop) {
        ArrayList<ItemStack> drops = new ArrayList<ItemStack>();
        drops.add(this.cropDrop.copy());
        if (crop.random().nextInt(100) >= 75) {
            drops.add(this.cropSapling.copy());
        }
        if (this.getId().equalsIgnoreCase("oak_sapling") && crop.random().nextInt(100) >= 75) {
            drops.add(new ItemStack(Items.APPLE));
        }
        return drops.toArray(new ItemStack[drops.size()]);
    }

    @Override
    public int getGrowthDuration(CropBed crop) {
        return crop.getCurrentAge() >= this.getMaxAge() - 1 ? 150 : 600;
    }

    @Override
    public int getAgeAfterHarvest(CropBed crop) {
        return this.getMaxAge() - 1;
    }
}
