package gtibd.crops.crop;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

/** IC2 ItemWeedingTrowel's interaction with the weed crop. */
final class WeedingTrowel extends Item {
    WeedingTrowel() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        if (!(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof CropBed bed)
                || bed.getCrop() != Ic2Crops.WEED) return InteractionResult.PASS;
        if (!context.getLevel().isClientSide) {
            CropBed.drop(context.getLevel(), context.getClickedPos(),
                    new ItemStack(CropContent.WEED.get(), bed.getCurrentAge()));
            bed.reset();
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }
}
