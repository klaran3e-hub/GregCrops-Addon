package gtibd.crops.crop;

import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Charge handling from IC2 ItemClassicCell. */
public final class CropTreatmentItem extends Item {
    private final boolean weedEx;
    private final int charges;

    CropTreatmentItem(boolean weedEx) {
        super(new Properties().stacksTo(1));
        this.weedEx = weedEx;
        this.charges = weedEx ? 64 : 10000;
    }

    public boolean apply(ItemStack stack, CropBed crop, boolean manual) {
        int consumed = usage(stack) + 1;
        if (weedEx) {
            if (crop.applyWeedEx(50, true, manual, false) == 0) return false;
        } else {
            int available = Math.max(0, charges - consumed);
            int amount = crop.applyHydration(manual ? available : Math.min(180, available), false);
            if (amount == 0) return false;
            consumed += amount;
        }
        if (consumed >= charges) stack.shrink(1);
        else stack.getOrCreateTag().putInt("uses", consumed);
        return true;
    }

    void useCharge(ItemStack stack) {
        int used = usage(stack) + 1;
        if (used >= charges) stack.shrink(1);
        else stack.getOrCreateTag().putInt("uses", used);
    }

    private int usage(ItemStack stack) {
        return stack.getTag() == null ? 0 : stack.getTag().getInt("uses");
    }

    private double chargeLevel(ItemStack stack) {
        return (charges - usage(stack)) / (double) charges;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return usage(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return (int) Math.round(chargeLevel(stack) * 13.0);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return Mth.hsvToRgb((float) (chargeLevel(stack) / 3.0), 1.0f, 1.0f);
    }
}
