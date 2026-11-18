package gtibd.crops.crop;

import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;

public final class CropAnalyzerMenu extends AbstractContainerMenu {
    private final SimpleContainer inputs = new SimpleContainer(3);
    private final ItemStack analyzer;
    private final Player player;
    private final InteractionHand hand;

    static CropAnalyzerMenu read(int id, Inventory inventory, FriendlyByteBuf data) {
        return new CropAnalyzerMenu(id, inventory, data.readEnum(InteractionHand.class));
    }

    CropAnalyzerMenu(int id, Inventory inventory, InteractionHand hand) {
        super(CropContent.ANALYZER_MENU.get(), id);
        player = inventory.player;
        this.hand = hand;
        analyzer = player.getItemInHand(hand);
        if (!player.level().isClientSide && analyzer.getTag() != null) {
            NonNullList<ItemStack> saved = NonNullList.withSize(3, ItemStack.EMPTY);
            ContainerHelper.loadAllItems(analyzer.getTag().getCompound("cropnalyzerInventory"), saved);
            for (int i = 0; i < saved.size(); i++) inputs.setItem(i, saved.get(i));
        }
        if (!player.level().isClientSide) inputs.addListener(container -> save());

        addSlot(new Slot(inputs, 0, 8, 7) {
            @Override
            public boolean mayPlace(ItemStack stack) { return stack.is(CropContent.SEED_BAG.get()); }
        });
        addSlot(new Slot(inputs, 1, 41, 7) {
            @Override
            public boolean mayPlace(ItemStack stack) { return false; }
        });
        addSlot(new Slot(inputs, 2, 152, 7) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                var battery = GTCapabilityHelper.getElectricItem(stack);
                return battery != null && battery.canProvideChargeExternally();
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) addSlot(invSlot(inventory, 9 + column + row * 9, 8 + column * 18, 141 + row * 18));
        }
        for (int column = 0; column < 9; column++) addSlot(invSlot(inventory, column, 8 + column * 18, 199));
    }

    private Slot invSlot(Inventory inventory, int index, int x, int y) {
        return new Slot(inventory, index, x, y) {
            @Override
            public boolean mayPickup(Player player) { return getItem() != analyzer; }
        };
    }

    @Override
    public boolean stillValid(Player player) { return player.getItemInHand(hand) == analyzer; }

    @Override
    public void broadcastChanges() {
        if (!player.level().isClientSide && stillValid(player)) scan();
        super.broadcastChanges();
    }

    private void scan() {
        var power = GTCapabilityHelper.getElectricItem(analyzer);
        if (power == null) return;
        var battery = GTCapabilityHelper.getElectricItem(inputs.getItem(2));
        if (battery != null && power.getCharge() < CropAnalyzerItem.MAX_CHARGE) {
            long amount = battery.discharge(CropAnalyzerItem.MAX_CHARGE - power.getCharge(), Integer.MAX_VALUE, false, true, false);
            power.charge(amount, CropAnalyzerItem.TIER, true, false);
        }
        ItemStack seed = inputs.getItem(0);
        if (seed.isEmpty() || !inputs.getItem(1).isEmpty() || CropSeedItem.card(seed) == null) return;
        int level = CropSeedItem.scanLevel(seed);
        int required = switch (level) {
            case 1 -> 90;
            case 2 -> 900;
            case 3 -> 9000;
            case 4 -> 0;
            default -> 10;
        };
        if (power.getCharge() < required) return;
        if (required > 0) {
            power.discharge(required, CropAnalyzerItem.TIER, true, false, false);
            seed.getOrCreateTag().putByte("scan", (byte) (level + 1));
        }
        inputs.removeItemNoUpdate(0);
        inputs.setItem(1, seed);
    }

    private void save() {
        NonNullList<ItemStack> saved = NonNullList.withSize(3, ItemStack.EMPTY);
        for (int i = 0; i < saved.size(); i++) saved.set(i, inputs.getItem(i));
        analyzer.getOrCreateTag().put("cropnalyzerInventory", ContainerHelper.saveAllItems(new net.minecraft.nbt.CompoundTag(), saved));
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide) save();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot source = slots.get(index);
        if (!source.hasItem() || !source.mayPickup(player)) return ItemStack.EMPTY;
        ItemStack moving = source.getItem();
        ItemStack original = moving.copy();
        if (!(index < 3 ? moveItemStackTo(moving, 3, slots.size(), true)
                : moveItemStackTo(moving, 0, 3, false))) return ItemStack.EMPTY;
        if (moving.isEmpty()) source.setByPlayer(ItemStack.EMPTY);
        else source.setChanged();
        if (moving.getCount() == original.getCount()) return ItemStack.EMPTY;
        source.onTake(player, moving);
        return original;
    }
}
