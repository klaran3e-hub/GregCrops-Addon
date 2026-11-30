package gtibd.crops.machine;

import com.gregtechceu.gtceu.api.capability.IEnergyContainer;
import com.gregtechceu.gtceu.api.capability.IWorkable;
import com.gregtechceu.gtceu.api.capability.forge.GTCapability;
import gtibd.crops.crop.CropBed;
import gtibd.crops.crop.CropContent;
import gtibd.crops.crop.Ic2Crops;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

import static gtibd.crops.machine.CropMachineKind.FIRST_FERTILIZER;
import static gtibd.crops.machine.CropMachineKind.FIRST_OUTPUT;
import static gtibd.crops.machine.CropMachineKind.FIRST_WEED_EX;
import static gtibd.crops.machine.CropMachineKind.INVENTORY_SIZE;

/** GT5 MTECropHarvestor with GregTech EU, tiered coverage and configurable work modes. */
public final class CropMachine extends BlockEntity implements MenuProvider, IWorkable {
    /** What the last work cycle did, shown in the GUI and in Jade. */
    enum Status {
        WORKING(ChatFormatting.GREEN), IDLE(ChatFormatting.GOLD), NO_POWER(ChatFormatting.RED),
        OUTPUT_FULL(ChatFormatting.RED), PAUSED(ChatFormatting.GRAY);

        final ChatFormatting color;

        Status(ChatFormatting color) { this.color = color; }

        static Status of(int ordinal) { return values()[Math.floorMod(ordinal, values().length)]; }

        Component text() {
            return Component.translatable("gtibdcrops.crop_manager.status." + name().toLowerCase(Locale.ROOT)).withStyle(color);
        }
    }

    private final CropMachineKind kind;
    private final FluidTank water;
    private final ItemStackHandler items;
    private final ManagerEnergy energy = new ManagerEnergy();
    private final List<BlockPos> crops = new ArrayList<>();
    private final List<ItemStack> pendingHarvest = new ArrayList<>();
    private LazyOptional<IItemHandler> outputCapability;
    private LazyOptional<IFluidHandler> waterCapability;
    private LazyOptional<IEnergyContainer> euCapability;
    private LazyOptional<IWorkable> controlCapability;
    private Status status = Status.IDLE;
    private boolean maintenance;
    private boolean harvesting = true;
    private boolean fullGrowth = true;
    private boolean workingEnabled = true;
    private long nextCropScan;

    CropMachine(BlockPos pos, BlockState state) {
        super(CropMachines.TILE.get(), pos, state);
        kind = ((CropMachineBlock) state.getBlock()).kind;
        water = new FluidTank(kind.waterCapacity, stack -> stack.getFluid() == Fluids.WATER) {
            @Override
            protected void onContentsChanged() { setChanged(); }
        };
        items = new ItemStackHandler(INVENTORY_SIZE) {
            @Override
            protected void onContentsChanged(int slot) { setChanged(); }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                if (slot >= FIRST_WEED_EX && slot < FIRST_FERTILIZER) return stack.is(CropContent.WEED_EX_CELL.get());
                return slot >= FIRST_FERTILIZER && slot < FIRST_OUTPUT && CropContent.isFertilizer(stack);
            }
        };
        initCapabilities();
    }

    ItemStackHandler inventory() { return items; }
    CropMachineKind kind() { return kind; }
    int waterAmount() { return water.getFluidAmount(); }
    long energyStored() { return energy.stored; }
    Status status() { return workingEnabled ? status : Status.PAUSED; }

    int flags() {
        return (maintenance ? 1 : 0) | (harvesting ? 2 : 0) | (fullGrowth ? 4 : 0);
    }

    void cycleOption(int button) {
        switch (button) {
            case 0 -> maintenance = !maintenance;
            case 1 -> harvesting = !harvesting;
            case 2 -> fullGrowth = !fullGrowth;
            default -> { return; }
        }
        setChanged();
    }

    private void initCapabilities() {
        outputCapability = LazyOptional.of(HarvestOutput::new);
        waterCapability = LazyOptional.of(WaterInput::new);
        euCapability = LazyOptional.of(() -> energy);
        controlCapability = LazyOptional.of(() -> this);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        outputCapability.invalidate();
        waterCapability.invalidate();
        euCapability.invalidate();
        controlCapability.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        initCapabilities();
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side) {
        if (!isRemoved()) {
            if (capability == ForgeCapabilities.ITEM_HANDLER) return outputCapability.cast();
            if (capability == ForgeCapabilities.FLUID_HANDLER) return waterCapability.cast();
            if (capability == GTCapability.CAPABILITY_ENERGY_CONTAINER || capability == GTCapability.CAPABILITY_ENERGY_INFO_PROVIDER) return euCapability.cast();
            if (capability == GTCapability.CAPABILITY_CONTROLLABLE || capability == GTCapability.CAPABILITY_WORKABLE) return controlCapability.cast();
        }
        return super.getCapability(capability, side);
    }

    static void tick(Level level, BlockPos pos, BlockState state, CropMachine machine) {
        long time = level.getGameTime();
        int interval = CropMachineKind.WORK_INTERVAL;
        if (Math.floorMod(time - pos.hashCode(), interval) == 0) machine.work(time);
    }

    void work(long time) {
        Status previous = status;
        status = runCycle(time);
        if (status != previous) setChanged();
    }

    private Status runCycle(long time) {
        if (!pendingHarvest.isEmpty()) {
            pendingHarvest.replaceAll(this::storeHarvest);
            pendingHarvest.removeIf(ItemStack::isEmpty);
            if (!pendingHarvest.isEmpty()) return Status.OUTPUT_FULL;
        }
        if (!workingEnabled) return Status.PAUSED;
        if (energy.stored < CropMachineKind.CYCLE_COST) return Status.NO_POWER;
        if (!hasHarvestSpace()) return Status.OUTPUT_FULL;
        if (crops.isEmpty() || time >= nextCropScan) {
            findCrops();
            nextCropScan = time + 1200;
        }
        boolean refresh = false;
        boolean worked = false;
        for (BlockPos pos : crops) {
            if (!level.hasChunkAt(pos) || !(level.getBlockEntity(pos) instanceof CropBed crop)) {
                refresh = true;
                continue;
            }
            if (maintenance) worked |= tend(crop);
            var card = crop.getCrop();
            if (card == null || !harvesting || !card.canBeHarvested(crop)) continue;
            if (fullGrowth && crop.getCurrentAge() != card.getOptimalHarvestAge(crop)) continue;
            List<ItemStack> result = crop.performHarvest();
            if (result == null) continue;
            worked = true;
            for (ItemStack drop : result) {
                if (drop.isEmpty()) continue;
                if (kind.tier * 5 > level.random.nextInt(100) + 1) drop.grow(crop.getStatGain() / 10);
                ItemStack remainder = storeHarvest(drop);
                if (!remainder.isEmpty()) pendingHarvest.add(remainder);
            }
            if (!pendingHarvest.isEmpty()) {
                setChanged();
                break;
            }
            if (!hasHarvestSpace()) break;
        }
        if (worked) energy.changeEnergy(-CropMachineKind.CYCLE_COST);
        if (refresh) crops.clear();
        return worked ? Status.WORKING : Status.IDLE;
    }

    private void findCrops() {
        crops.clear();
        int radius = kind.radius;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = -2; y <= 2; y++) {
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    cursor.set(worldPosition.getX() + x, worldPosition.getY() + y, worldPosition.getZ() + z);
                    if (level.hasChunkAt(cursor) && level.getBlockEntity(cursor) instanceof CropBed) crops.add(cursor.immutable());
                }
            }
        }
    }

    private boolean hasHarvestSpace() {
        for (int slot = FIRST_OUTPUT; slot < INVENTORY_SIZE; slot++) {
            ItemStack stack = items.getStackInSlot(slot);
            if (stack.isEmpty() || stack.getCount() < Math.min(stack.getMaxStackSize(), items.getSlotLimit(slot))) return true;
        }
        return false;
    }

    private boolean tend(CropBed crop) {
        boolean tended = false;
        int sprayer = firstFilled(FIRST_WEED_EX, FIRST_FERTILIZER);
        if (sprayer >= 0 && crop.applyCropManagerWeedEx()) {
            CropContent.useWeedExCharge(items.getStackInSlot(sprayer));
            if (items.getStackInSlot(sprayer).isEmpty()) items.setStackInSlot(sprayer, ItemStack.EMPTY);
            setChanged();
            tended = true;
        }
        if (crop.getCrop() == null || crop.getCrop() == Ic2Crops.WEED) return tended;
        int fertilizer = firstFilled(FIRST_FERTILIZER, FIRST_OUTPUT);
        if (fertilizer >= 0 && crop.applyFertilizer(true)) {
            items.extractItem(fertilizer, 1, false);
            tended = true;
        }
        if (!water.isEmpty()) {
            int amount = crop.applyHydration(water.getFluidAmount(), false);
            if (amount > 0) {
                water.drain(amount, IFluidHandler.FluidAction.EXECUTE);
                tended = true;
            }
        }
        return tended;
    }

    private int firstFilled(int start, int end) {
        for (int i = start; i < end; i++) if (!items.getStackInSlot(i).isEmpty()) return i;
        return -1;
    }

    private ItemStack storeHarvest(ItemStack drop) {
        int amount = drop.getCount();
        for (int slot = FIRST_OUTPUT; slot < INVENTORY_SIZE && amount > 0; slot++) {
            ItemStack existing = items.getStackInSlot(slot);
            if (!existing.isEmpty() && !ItemStack.isSameItemSameTags(existing, drop)) continue;
            int limit = Math.min(drop.getMaxStackSize(), items.getSlotLimit(slot));
            int inserted = Math.min(amount, limit - existing.getCount());
            if (inserted <= 0) continue;
            items.setStackInSlot(slot, drop.copyWithCount(existing.getCount() + inserted));
            amount -= inserted;
        }
        return amount == 0 ? ItemStack.EMPTY : drop.copyWithCount(amount);
    }

    void dropContents(Level level) {
        for (int slot = 0; slot < items.getSlots(); slot++) {
            Block.popResource(level, worldPosition, items.getStackInSlot(slot));
        }
        for (ItemStack drop : pendingHarvest) Block.popResource(level, worldPosition, drop);
    }

    @Override
    public Component getDisplayName() { return getBlockState().getBlock().getName(); }

    /** Ticks into the current work cycle; GregTech's Jade provider shows it as a progress bar. */
    @Override
    public int getProgress() {
        return level == null ? 0 : (int) Math.floorMod(level.getGameTime() - worldPosition.hashCode(), (long) getMaxProgress());
    }

    @Override
    public int getMaxProgress() { return CropMachineKind.WORK_INTERVAL; }

    @Override
    public boolean isActive() { return status() == Status.WORKING; }

    @Override
    public boolean isWorkingEnabled() { return workingEnabled; }

    @Override
    public void setWorkingEnabled(boolean enabled) {
        if (workingEnabled == enabled) return;
        workingEnabled = enabled;
        setChanged();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new CropMachineMenu(id, inventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", items.serializeNBT());
        if (!pendingHarvest.isEmpty()) {
            ListTag pending = new ListTag();
            for (ItemStack drop : pendingHarvest) pending.add(drop.save(new CompoundTag()));
            tag.put("pendingHarvest", pending);
        }
        tag.put("waterTank", water.writeToNBT(new CompoundTag()));
        tag.putLong("energy", energy.stored);
        tag.putBoolean("mModeAlternative", maintenance);
        tag.putBoolean("mHarvestEnabled", harvesting);
        tag.putBoolean("harvestFullGrowth", fullGrowth);
        tag.putBoolean("workingEnabled", workingEnabled);
        tag.putByte("status", (byte) status.ordinal());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("inventory")) items.deserializeNBT(tag.getCompound("inventory"));
        pendingHarvest.clear();
        ListTag pending = tag.getList("pendingHarvest", Tag.TAG_COMPOUND);
        for (int index = 0; index < pending.size(); index++) {
            ItemStack drop = ItemStack.of(pending.getCompound(index));
            if (!drop.isEmpty()) pendingHarvest.add(drop);
        }
        water.readFromNBT(tag.getCompound("waterTank"));
        energy.stored = Math.max(0, Math.min(kind.energyCapacity, tag.getLong("energy")));
        maintenance = tag.getBoolean("mModeAlternative");
        harvesting = !tag.contains("mHarvestEnabled") || tag.getBoolean("mHarvestEnabled");
        fullGrowth = !tag.contains("harvestFullGrowth") || tag.getBoolean("harvestFullGrowth");
        workingEnabled = !tag.contains("workingEnabled") || tag.getBoolean("workingEnabled");
        status = Status.of(tag.getByte("status"));
    }

    private final class ManagerEnergy implements IEnergyContainer {
        private long stored;
        private long inputTick = Long.MIN_VALUE;

        /** Takes at most one amp per tick, like a single-amp GregTech machine. */
        @Override
        public long acceptEnergyFromNetwork(Direction side, long voltage, long amperage) {
            if (level == null || level.isClientSide || voltage < 1 || voltage > kind.voltage || amperage < 1) return 0;
            long tick = level.getGameTime();
            if (tick == inputTick || kind.energyCapacity - stored < voltage) return 0;
            changeEnergy(voltage);
            inputTick = tick;
            return 1;
        }

        @Override
        public boolean inputsEnergy(Direction side) { return true; }

        @Override
        public long changeEnergy(long difference) {
            long previous = stored;
            stored += Math.max(-stored, Math.min(difference, kind.energyCapacity - stored));
            if (stored != previous) setChanged();
            return stored - previous;
        }

        @Override
        public long getEnergyStored() { return stored; }
        @Override
        public long getEnergyCapacity() { return kind.energyCapacity; }
        @Override
        public long getInputAmperage() { return 1; }
        @Override
        public long getInputVoltage() { return kind.voltage; }
    }

    private final class WaterInput implements IFluidHandler {
        @Override
        public int getTanks() { return 1; }
        @Override
        public FluidStack getFluidInTank(int tank) { return water.getFluid(); }
        @Override
        public int getTankCapacity(int tank) { return water.getCapacity(); }
        @Override
        public boolean isFluidValid(int tank, FluidStack stack) { return water.isFluidValid(stack); }
        @Override
        public int fill(FluidStack stack, FluidAction action) { return water.fill(stack, action); }
        @Override
        public FluidStack drain(FluidStack stack, FluidAction action) { return FluidStack.EMPTY; }
        @Override
        public FluidStack drain(int amount, FluidAction action) { return FluidStack.EMPTY; }
    }

    private final class HarvestOutput implements IItemHandler {
        @Override
        public int getSlots() { return INVENTORY_SIZE - FIRST_OUTPUT; }
        @Override
        public ItemStack getStackInSlot(int slot) { return items.getStackInSlot(FIRST_OUTPUT + slot); }
        @Override
        public int getSlotLimit(int slot) { return items.getSlotLimit(FIRST_OUTPUT + slot); }
        @Override
        public boolean isItemValid(int slot, ItemStack stack) { return false; }
        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return stack; }
        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return items.extractItem(FIRST_OUTPUT + slot, amount, simulate);
        }
    }
}
