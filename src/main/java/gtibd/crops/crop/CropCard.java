package gtibd.crops.crop;

import gtibd.crops.math.CropProperties;
import gtibd.crops.math.Ic2CropMath;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Crop card defaults from IC2 2.9.40. */
public abstract class CropCard {
    private final String owner;
    private final String id;
    private final int maxAge;

    protected CropCard(String owner, String id, int maxAge) {
        this.owner = owner;
        this.id = id;
        this.maxAge = maxAge;
    }

    public final String getId() { return id; }
    public final String getOwner() { return owner; }
    public final String key() { return owner + ":" + id; }
    public final int getMaxAge() { return maxAge; }
    public int initialAge() { return 0; }
    public String getUnlocalizedName() { return owner + ".crop." + id; }
    public String getDiscoveredBy() { return "unknown"; }
    public String getSeedType() { return "ic2.crop.seeds"; }
    public int getRootsLength(CropBed crop) { return 1; }
    public abstract CropProperties getProperties();
    public String[] getAttributes() { return new String[0]; }
    public int getGrowthDuration(CropBed crop) { return getProperties().tier() * 200; }
    public boolean canGrow(CropBed crop) { return crop.getCurrentAge() < maxAge; }
    public int getWeightInfluences(CropBed crop, int humidity, int nutrients, int air) {
        return humidity + nutrients + air;
    }
    public boolean canCross(CropBed crop) { return crop.getCurrentAge() >= 2; }
    public boolean onRightClick(CropBed crop, Player player) { return crop.performManualHarvest(); }
    public int getOptimalHarvestAge(CropBed crop) { return maxAge; }
    public boolean canBeHarvested(CropBed crop) { return crop.getCurrentAge() == maxAge; }
    public double dropGainChance() { return Math.pow(0.95, getProperties().tier()); }
    protected ItemStack getTypicalGain() { return ItemStack.EMPTY; }
    public ItemStack getGain(CropBed crop) { return getTypicalGain(); }
    public ItemStack[] getGains(CropBed crop) { return new ItemStack[]{getGain(crop)}; }
    public List<ItemStack> harvestDrops(CropBed crop) {
        int gain = crop.getStatGain();
        int rolls = Ic2CropMath.harvestRolls(dropGainChance(), gain, crop.random().nextGaussian());
        List<ItemStack> drops = new ArrayList<>();
        for (int i = 0; i < rolls; i++) {
            for (ItemStack drop : getGains(crop)) {
                if (!drop.isEmpty() && crop.random().nextInt(100) <= gain) drop.grow(1);
                drops.add(drop);
            }
        }
        return drops;
    }
    public List<ItemStack> harvestExamples() { return List.of(getTypicalGain()); }
    public Optional<CropSubstrate> growthSubstrate() { return Optional.empty(); }
    public int getAgeAfterHarvest(CropBed crop) { return 0; }
    public boolean onLeftClick(CropBed crop, Player player) { return crop.pick(); }
    public float dropSeedChance(CropBed crop) { return Ic2CropMath.seedChance(crop.getCurrentAge(), getProperties().tier()); }
    public ItemStack getSeeds(CropBed crop) { return CropSeedItem.create(crop.getCrop(), crop.genetics(), crop.getScanLevel()); }
    public boolean isRedstoneSignalEmitter(CropBed crop) { return false; }
    public int getEmittedRedstoneSignal(CropBed crop) { return 0; }
    public int getEmittedLight(CropBed crop) { return 0; }
    public boolean onEntityCollision(CropBed crop, Entity entity) {
        return entity instanceof LivingEntity && entity.isSprinting();
    }
    public void tick(CropBed crop) {}
    public boolean isWeed(CropBed crop) {
        return crop.getCurrentAge() >= 1 && (this == Ic2Crops.WEED || crop.getStatGrowth() >= 24);
    }

    final Ic2CropMath.Card geneticsCard() {
        return new Ic2CropMath.Card(key(), getProperties(), Arrays.asList(getAttributes()));
    }
}
