package gtibd.crops.crop;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import gtibd.crops.GregCrops;
import gtibd.crops.machine.CropFluids;
import gtibd.crops.math.CropGenetics;
import gtibd.crops.math.Ic2CropMath;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;

/** Forge port of IC2 2.9.40 TileEntityCrop. */
public final class CropBed extends BlockEntity {
    private static final Direction[] HORIZONTAL = {Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};
    private static final Direction[] CROSS_ORDER = {Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH};
    private static final ResourceKey<DamageType> EATING_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, GregCrops.id("crop_eating"));

    private CropGenetics genetics = CropGenetics.BASE;
    private int scanLevel;
    private int growthPoints;
    private int storageWater;
    private int storageNutrients;
    private int storageWeedEx;
    private int terrainHumidity;
    private int terrainNutrients;
    private int terrainAir;
    private CompoundTag customData = new CompoundTag();

    public CropBed(BlockPos pos, BlockState state) {
        super(CropContent.CROP_BED.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CropBed crop) {
        long time = level.getGameTime();
        if (time % Ic2CropMath.TICK_RATE == 0) crop.performTick(time);
    }

    void performTick(long time) {
        int interval = Ic2CropMath.TICK_RATE;
        if (time % (interval * 4) == 0) updateTerrainHumidity();
        if ((time + interval) % (interval * 4) == 0) updateTerrainNutrients();
        if ((time + interval * 2) % (interval * 4) == 0) updateTerrainAir();

        CropCard crop = getCrop();
        if (crop == null) {
            if (isCrossingBase() && (attemptCrossing() || attemptSpreading())) return;
            if (random().nextInt(100) == 0 && storageWeedEx <= 0) {
                plant(Ic2Crops.WEED, 0, CropGenetics.BASE, 0);
            } else if (storageWeedEx > 0 && random().nextInt(10) == 0) {
                storageWeedEx--;
                setChanged();
            }
            return;
        }

        crop.tick(this);
        if (isRemoved()) return;
        if (crop.canGrow(this)) {
            int terrainWeight = crop.getWeightInfluences(this, terrainHumidity, terrainNutrients, terrainAir);
            var growth = Ic2CropMath.growthTick(crop.getProperties().tier(), genetics, terrainWeight, random()::nextInt);
            if (growth.dies()) {
                reset();
                return;
            }
            growthPoints += growth.points();
            if (growthPoints >= crop.getGrowthDuration(this)) {
                growthPoints = 0;
                setCurrentAge(getCurrentAge() + 1);
            }
        }
        if (storageNutrients > 0) storageNutrients--;
        if (storageWater > 0) storageWater--;
        if (crop.isWeed(this) && random().nextInt(50) - getStatGrowth() <= 2) performWeedWork();
        setChanged();
    }

    private boolean attemptCrossing() {
        if (!Ic2CropMath.attemptsCross(random()::nextInt)) return false;
        List<CropBed> parents = new ArrayList<>(4);
        for (Direction direction : CROSS_ORDER) {
            if (getWorld().getBlockEntity(worldPosition.relative(direction)) instanceof CropBed neighbor && acceptsParent(neighbor)) {
                parents.add(neighbor);
            }
        }
        var candidate = Ic2CropMath.selectCross(CropCards.crossCandidates(),
                parents.stream().map(bed -> bed.getCrop().geneticsCard()).toList(),
                card -> CropCards.get(card.id()).canGrow(this), random()::nextInt);
        if (candidate == null) return false;
        CropGenetics inherited = Ic2CropMath.inherit(parents.stream().map(CropBed::genetics).toList(), random()::nextInt);
        CropCard card = CropCards.get(candidate.id());
        return plant(card, card.initialAge(), inherited, 0) != null;
    }

    private boolean attemptSpreading() {
        CropBed parent = null;
        for (Direction direction : HORIZONTAL) {
            if (getWorld().getBlockEntity(worldPosition.relative(direction)) instanceof CropBed neighbor) {
                if (parent != null) return false;
                parent = neighbor;
            }
        }
        if (parent == null || !acceptsParent(parent)) return false;
        CropCard card = parent.getCrop();
        return plant(card, card.initialAge(), parent.genetics, 0) != null;
    }

    private boolean acceptsParent(CropBed parent) {
        CropCard card = parent.getCrop();
        return card != null && card.canGrow(this) && card.canCross(parent) && Ic2CropMath.acceptsParent(parent.genetics, random()::nextInt);
    }

    private void performWeedWork() {
        BlockPos destination = worldPosition.relative(HORIZONTAL[random().nextInt(HORIZONTAL.length)]);
        if (getWorld().getBlockEntity(destination) instanceof CropBed neighbor) {
            CropCard neighborCrop = neighbor.getCrop();
            if (neighborCrop == null || (!neighborCrop.isWeed(neighbor) &&
                    random().nextInt(32) >= neighbor.getStatResistance() && !neighbor.absorbWeedAttack())) {
                int newGrowth = Math.max(getStatGrowth(), neighbor.getStatGrowth());
                if (newGrowth < 31 && random().nextBoolean()) newGrowth++;
                neighbor.plant(Ic2Crops.WEED, 0, new CropGenetics(newGrowth, 0, 0), 0);
            }
        } else if (getWorld().isEmptyBlock(destination)) {
            BlockPos soil = destination.below();
            BlockState state = getWorld().getBlockState(soil);
            if (state.is(Blocks.DIRT) || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.FARMLAND)) {
                getWorld().setBlock(soil, Blocks.GRASS_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
                getWorld().setBlock(destination, Blocks.GRASS.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
    }

    private boolean absorbWeedAttack() {
        if (storageWeedEx <= 0) return false;
        storageWeedEx -= 5;
        setChanged();
        return true;
    }

    private void updateTerrainAir() {
        int height = Mth.clamp(Math.floorDiv(worldPosition.getY() - 40, 15), 0, 2);
        int fresh = 9;
        for (int x = -1; x < 1; x++) {
            for (int z = -1; z < 1; z++) {
                BlockPos position = worldPosition.offset(x, 0, z);
                if (getWorld().getBlockState(position).isSolidRender(getWorld(), position) ||
                        getWorld().getBlockEntity(position) instanceof CropBed) {
                    fresh--;
                }
            }
        }
        terrainAir = height + fresh / 2 + (getWorld().canSeeSky(worldPosition.above()) ? 4 : 0);
    }

    private void updateTerrainHumidity() {
        BlockState soil = getWorld().getBlockState(worldPosition.below());
        // The reference Fabric EnvProxy returns no biome bonuses.
        terrainHumidity = soil.hasProperty(FarmBlock.MOISTURE) && soil.getValue(FarmBlock.MOISTURE) >= 7 ? 2 : 0;
        if (storageWater >= 5) terrainHumidity += 2;
        terrainHumidity += (storageWater + 24) / 25;
    }

    private void updateTerrainNutrients() {
        terrainNutrients = (storageNutrients + 19) / 20;
        for (int depth = 1; depth < 5 && getWorld().getBlockState(worldPosition.below(depth)).is(Blocks.DIRT); depth++) {
            terrainNutrients++;
        }
    }

    boolean handlesRightClick(ItemStack stack) {
        if (stack.is(CropContent.STICK_ITEM.get())) return getCrop() == null && !isCrossingBase();
        if (CropContent.isFertilizer(stack)) return true;
        if (stack.getItem() instanceof CropTreatmentItem || stack.is(CropContent.WATER_CELL.get())) return true;
        if (getCrop() == null && !isCrossingBase() && CropCards.getBaseSeed(stack) != null) return true;
        return getCrop() != null && getCrop().canBeHarvested(this);
    }

    boolean rightClick(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        CropCard crop = getCrop();
        if (crop == null && !isCrossingBase() && stack.is(CropContent.STICK_ITEM.get())) {
            setCrossingBase(true);
            if (!player.getAbilities().instabuild) stack.shrink(1);
            return true;
        }
        if (CropContent.isFertilizer(stack)) {
            applyFertilizer(true);
            if (!player.getAbilities().instabuild) stack.shrink(1);
            return true;
        }
        if (stack.getItem() instanceof CropTreatmentItem cell && cell.apply(stack, this, true)) return true;
        if (stack.is(CropContent.WATER_CELL.get()) && storageWater < 10) {
            storageWater = 10;
            setChanged();
            return true;
        }
        if (applyFluid(player, hand, stack, Fluids.WATER) ||
                applyFluid(player, hand, stack, CropFluids.WEED_EX.get())) return true;
        CropCards.BaseSeed seed = CropCards.getBaseSeed(stack);
        if (crop == null && !isCrossingBase() && seed != null && plant(seed.card(), seed.age(), seed.genetics(), 0) != null) {
            if (!player.getAbilities().instabuild) stack.shrink(seed.count());
            return true;
        }
        return crop != null && crop.onRightClick(this, player);
    }

    private boolean applyFluid(Player player, InteractionHand hand, ItemStack stack, Fluid fluid) {
        ItemStack container = stack.copyWithCount(1);
        IFluidHandlerItem handler = FluidUtil.getFluidHandler(container).orElse(null);
        if (handler == null) return false;
        FluidStack query = new FluidStack(fluid, Integer.MAX_VALUE);
        int available = handler.drain(query, FluidAction.SIMULATE).getAmount();
        if (available <= 0) return false;
        int accepted = fluid == Fluids.WATER ? applyHydration(available, true)
                : applyWeedEx(available, false, true, true);
        if (accepted <= 0) return true;
        query.setAmount(accepted);
        int drained = handler.drain(query, FluidAction.EXECUTE).getAmount();
        if (drained > 0) {
            if (fluid == Fluids.WATER) applyHydration(drained, false);
            else applyWeedEx(drained, false, true, false);
            if (stack.getCount() == 1) player.setItemInHand(hand, handler.getContainer());
            else {
                stack.shrink(1);
                if (!player.addItem(handler.getContainer())) player.drop(handler.getContainer(), false);
            }
        }
        return true;
    }

    public boolean handlesLeftClick() {
        return isCrossingBase() || (getCrop() != null && getCrop() != Ic2Crops.WEED);
    }

    public void leftClick(Player player) {
        CropCard crop = getCrop();
        if (crop != null) crop.onLeftClick(this, player);
        else if (isCrossingBase()) {
            setCrossingBase(false);
            drop(getWorld(), worldPosition, new ItemStack(CropContent.STICK_ITEM.get()));
        }
    }

    public boolean pick() {
        if (getCrop() == null) return false;
        List<ItemStack> seeds = pickSeeds();
        reset();
        seeds.forEach(stack -> drop(getWorld(), worldPosition, stack));
        return true;
    }

    private List<ItemStack> pickSeeds() {
        CropCard crop = getCrop();
        if (crop == null) return List.of();
        int count = Ic2CropMath.seedCount(crop.dropSeedChance(this), crop.canBeHarvested(this), genetics, random()::nextFloat);
        List<ItemStack> seeds = new ArrayList<>(count);
        for (int i = 0; i < count; i++) seeds.add(crop.getSeeds(this));
        return seeds;
    }

    public boolean performManualHarvest() {
        List<ItemStack> drops = performHarvest();
        if (drops == null || drops.isEmpty()) return false;
        drops.forEach(stack -> drop(getWorld(), worldPosition, stack));
        return true;
    }

    public List<ItemStack> performHarvest() {
        CropCard crop = getCrop();
        if (crop == null || !crop.canBeHarvested(this)) return null;
        int rolls = Ic2CropMath.harvestRolls(crop.dropGainChance(), getStatGain(), random().nextGaussian());
        List<ItemStack> output = new ArrayList<>();
        for (int i = 0; i < rolls; i++) {
            for (ItemStack drop : crop.getGains(this)) {
                if (!drop.isEmpty() && random().nextInt(100) <= getStatGain()) drop.grow(1);
                output.add(drop);
            }
        }
        setCurrentAge(crop.getAgeAfterHarvest(this));
        return output;
    }

    void dropOnBreak() {
        for (ItemStack seed : pickSeeds()) drop(getWorld(), worldPosition, seed);
        drop(getWorld(), worldPosition, new ItemStack(CropContent.STICK_ITEM.get(), isCrossingBase() ? 2 : 1));
    }

    public void onEntityCollision(Entity entity) {
        CropCard crop = getCrop();
        if (crop != null && crop.onEntityCollision(this, entity) &&
                random().nextInt(100) == 0 && random().nextInt(40) > getStatResistance()) {
            reset();
        }
    }

    public boolean tryPlant(CropCard crop, CropGenetics genetics, int scan) {
        return crop != null && crop != Ic2Crops.WEED && !isCrossingBase() && crop.canGrow(this)
                && plant(crop, crop.initialAge(), genetics, scan) != null;
    }

    private CropBed plant(CropCard crop, int age, CropGenetics stats, int scan) {
        boolean empty = getCrop() == null;
        int water = storageWater;
        int fertilizer = storageNutrients;
        int weedEx = storageWeedEx;
        BlockState state = CropContent.plant(crop).defaultBlockState().setValue(CropPlantBlock.AGE, age);
        if (!getWorld().setBlock(worldPosition, state, Block.UPDATE_ALL) && !getWorld().getBlockState(worldPosition).equals(state)) {
            return null;
        }
        if (!(getWorld().getBlockEntity(worldPosition) instanceof CropBed planted)) return null;
        planted.genetics = stats;
        planted.scanLevel = scan;
        if (empty) {
            planted.storageWater = water;
            planted.storageNutrients = fertilizer;
            planted.storageWeedEx = weedEx;
        }
        planted.sync();
        return planted;
    }

    public void setCrop(CropCard crop) {
        CropBed replacement = plant(crop, getCurrentAge(), CropGenetics.BASE, 0);
        if (replacement != null) {
            replacement.updateTerrainHumidity();
            replacement.updateTerrainNutrients();
            replacement.setChanged();
        }
    }

    void reset() {
        getWorld().setBlock(worldPosition, CropContent.CROP_STICK.get().defaultBlockState(), Block.UPDATE_ALL);
    }

    public int applyHydration(int amount, boolean simulate) {
        int accepted = Math.max(0, Math.min(amount, 200 - storageWater));
        if (accepted > 0 && !simulate) {
            storageWater += accepted;
            setChanged();
        }
        return accepted;
    }

    public int applyWeedEx(int amount, boolean fixedAmount, boolean manual, boolean simulate) {
        int space = (manual ? 100 : 150) - storageWeedEx;
        if (fixedAmount && space <= amount) return 0;
        int accepted = Math.max(0, Math.min(amount, space));
        if (accepted > 0 && !simulate) {
            storageWeedEx += accepted;
            setChanged();
        }
        return accepted;
    }

    public boolean applyFertilizer(boolean manual) {
        if (storageNutrients >= 100) return false;
        storageNutrients += manual ? 100 : 90;
        setChanged();
        return true;
    }

    /** The Crop Manager's pesticide pass from GT5 MTECropHarvestor. */
    public boolean applyCropManagerWeedEx() {
        boolean applied = storageWeedEx < 150;
        if (applied) {
            storageWeedEx += 50;
            setChanged();
        }
        CropCard crop = getCrop();
        if (random().nextInt(3) != 0 || crop == null) return applied;
        if (crop == Ic2Crops.WEED) {
            if (getCurrentAge() == 0) reset();
            else setCurrentAge(getCurrentAge() - 1);
            return true;
        }
        if (applied && crop.isWeed(this) && storageWeedEx >= 75) {
            int roll = random().nextInt(5);
            // The original switch falls through, so 0 reduces all three stats.
            genetics = new CropGenetics(genetics.growth() - (roll == 0 ? 1 : 0),
                    genetics.gain() - (roll <= 1 ? 1 : 0), genetics.resistance() - 1);
            sync();
        }
        return applied;
    }

    public CropGenetics genetics() { return genetics; }
    public int getStatGrowth() { return genetics.growth(); }
    public int getStatGain() { return genetics.gain(); }
    public int getStatResistance() { return genetics.resistance(); }
    public int getScanLevel() { return scanLevel; }
    public int getStorageWater() { return storageWater; }
    public int getStorageNutrients() { return storageNutrients; }
    public int getStorageWeedEX() { return storageWeedEx; }
    public int getTerrainAirQuality() { return terrainAir; }
    public int getGrowthPoints() { return growthPoints; }
    public void setGrowthPoints(int points) { growthPoints = points; }
    public CompoundTag getCustomData() { return customData; }
    public BlockPos getPosition() { return worldPosition; }
    public Level getWorld() { return level; }
    public RandomSource random() { return getWorld().getRandom(); }
    public int getLightLevel() { return getWorld().getMaxLocalRawBrightness(worldPosition); }
    public CropCard getCrop() { return getBlockState().getBlock() instanceof CropPlantBlock plant ? plant.card() : null; }
    public int getCurrentAge() { return getBlockState().getOptionalValue(CropPlantBlock.AGE).orElse(0); }
    public boolean isCrossingBase() { return getBlockState().getOptionalValue(CropStickBlock.CROSSING_BASE).orElse(false); }

    private void setCrossingBase(boolean crossing) {
        getWorld().setBlock(worldPosition, getBlockState().setValue(CropStickBlock.CROSSING_BASE, crossing), Block.UPDATE_ALL);
        setChanged();
    }

    public void setCurrentAge(int age) {
        getWorld().setBlock(worldPosition, getBlockState().setValue(CropPlantBlock.AGE, Mth.clamp(age, 0, 7)), Block.UPDATE_ALL);
        setChanged();
    }

    public void updateState() {
        sync();
    }

    public boolean isBlockBelow(Block block) {
        return isBlockBelow(state -> state.is(block));
    }

    public boolean isBlockBelow(TagKey<Block> tag) {
        return isBlockBelow(state -> state.is(tag));
    }

    boolean hasGtSubstrate(Material material, int rootLength) {
        TagKey<Block> ore = ChemicalHelper.getBlockTag(TagPrefix.ore, material);
        TagKey<Block> storage = ChemicalHelper.getBlockTag(TagPrefix.block, material);
        for (int depth = 1; depth < rootLength; depth++) {
            BlockState state = getWorld().getBlockState(worldPosition.below(depth));
            if ((ore != null && state.is(ore)) || (storage != null && state.is(storage))) return true;
            var entry = ChemicalHelper.getMaterialEntry(state.getBlock());
            if (entry != null && entry.material() == material
                    && (entry.tagPrefix() == TagPrefix.block || ChemicalHelper.getOrePrefix(state).isPresent())) return true;
        }
        return false;
    }

    private boolean isBlockBelow(Predicate<BlockState> match) {
        CropCard crop = getCrop();
        if (crop == null) return false;
        for (int depth = 1; depth < crop.getRootsLength(this); depth++) {
            BlockState state = getWorld().getBlockState(worldPosition.below(depth));
            if (state.isAir()) return false;
            if (match.test(state)) return true;
        }
        return false;
    }

    public static void drop(Level world, BlockPos pos, ItemStack drop) {
        if (!drop.isEmpty()) Block.popResource(world, pos, drop);
    }

    public static DamageSource eatingDamage(Level level) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(EATING_DAMAGE));
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putByte("statGrowth", (byte) genetics.growth());
        tag.putByte("statGain", (byte) genetics.gain());
        tag.putByte("statResistance", (byte) genetics.resistance());
        tag.putShort("storageNutrients", (short) storageNutrients);
        tag.putShort("storageWater", (short) storageWater);
        tag.putShort("storageWeedEX", (short) storageWeedEx);
        tag.putByte("terrainHumidity", (byte) terrainHumidity);
        tag.putByte("terrainNutrients", (byte) terrainNutrients);
        tag.putByte("terrainAirQuality", (byte) terrainAir);
        tag.putShort("growthPoints", (short) growthPoints);
        tag.putByte("scanLevel", (byte) scanLevel);
        tag.put("customData", customData.copy());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        genetics = new CropGenetics(tag.getByte("statGrowth"), tag.getByte("statGain"), tag.getByte("statResistance"));
        storageNutrients = tag.getShort("storageNutrients");
        storageWater = tag.getShort("storageWater");
        storageWeedEx = tag.getShort("storageWeedEX");
        terrainHumidity = tag.getByte("terrainHumidity");
        terrainNutrients = tag.getByte("terrainNutrients");
        terrainAir = tag.getByte("terrainAirQuality");
        growthPoints = tag.getShort("growthPoints");
        scanLevel = tag.getByte("scanLevel");
        customData = tag.getCompound("customData");
    }

    private void sync() {
        setChanged();
        getWorld().sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet) {
        if (packet.getTag() != null) load(packet.getTag());
    }
}
