package gtibd.crops.machine;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public final class CropMachineMenu extends AbstractContainerMenu {
    private final CropMachine machine;
    private final DataSlot flags;
    private final DataSlot waterLow;
    private final DataSlot waterHigh;
    private final DataSlot status;
    private final DataSlot[] energy = new DataSlot[4];

    static CropMachineMenu read(int id, Inventory inventory, FriendlyByteBuf data) {
        if (!(inventory.player.level().getBlockEntity(data.readBlockPos()) instanceof CropMachine tile)) {
            throw new IllegalStateException("Crop Manager menu has no machine at the open position");
        }
        return new CropMachineMenu(id, inventory, tile);
    }

    CropMachineMenu(int id, Inventory inventory, CropMachine machine) {
        super(CropMachines.MENU.get(), id);
        this.machine = machine;
        for (int i = 0; i < CropMachineKind.SLOTS.size(); i++) {
            var position = CropMachineKind.SLOTS.get(i);
            addSlot(new SlotItemHandler(machine.inventory(), i + 1, position.x(), position.y()));
        }
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 8 + 18 * column, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) addSlot(new Slot(inventory, column, 8 + 18 * column, 142));
        flags = addDataSlot(DataSlot.standalone());
        waterLow = addDataSlot(DataSlot.standalone());
        waterHigh = addDataSlot(DataSlot.standalone());
        status = addDataSlot(DataSlot.standalone());
        for (int i = 0; i < energy.length; i++) energy[i] = addDataSlot(DataSlot.standalone());
        if (!inventory.player.level().isClientSide) updateCounters();
    }

    @Override
    public void broadcastChanges() {
        if (!machine.getLevel().isClientSide) updateCounters();
        super.broadcastChanges();
    }

    private void updateCounters() {
        flags.set(machine.flags());
        waterLow.set(machine.waterAmount() & 0xffff);
        waterHigh.set(machine.waterAmount() >>> 16);
        status.set(machine.status().ordinal());
        long stored = machine.energyStored();
        for (int i = 0; i < energy.length; i++) energy[i].set((int) (stored >>> 16 * i) & 0xffff);
    }

    boolean enabled(int button) { return (flags.get() & (1 << button)) != 0; }
    int water() { return (waterLow.get() & 0xffff) | waterHigh.get() << 16; }
    int waterCapacity() { return machine.kind().waterCapacity; }
    CropMachineKind kind() { return machine.kind(); }
    CropMachine.Status status() { return CropMachine.Status.of(status.get()); }

    /** Stored EU, synced as four 16-bit parts because data slots carry shorts. */
    long energyStored() {
        long stored = 0;
        for (int i = 0; i < energy.length; i++) stored |= (long) (energy[i].get() & 0xffff) << 16 * i;
        return stored;
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button < 0 || button >= 3 || !stillValid(player)) return false;
        machine.cycleOption(button);
        broadcastChanges();
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(machine.getLevel(), machine.getBlockPos()),
                player, machine.getBlockState().getBlock());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack remaining = slot.getItem();
        ItemStack original = remaining.copy();
        int machineSlots = CropMachineKind.SLOTS.size();
        if (index < machineSlots) {
            if (!moveItemStackTo(remaining, machineSlots, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(remaining, 0, CropMachineKind.FIRST_OUTPUT - 1, false)) {
            return ItemStack.EMPTY;
        }
        if (remaining.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (remaining.getCount() == original.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, remaining);
        return original;
    }
}
