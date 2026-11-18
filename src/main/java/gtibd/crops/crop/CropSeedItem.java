package gtibd.crops.crop;

import gtibd.crops.math.CropGenetics;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public final class CropSeedItem extends Item {
    static final String UNKNOWN_PLANT = "gtibdcrops.seed.unknown_plant";

    public CropSeedItem() {
        super(new Item.Properties().stacksTo(1));
    }

    public static ItemStack create(CropCard crop, CropGenetics genetics, int scanLevel) {
        ItemStack stack = new ItemStack(CropContent.SEED_BAG.get());
        CompoundTag data = stack.getOrCreateTag();
        data.putString("owner", crop.getOwner());
        data.putString("id", crop.getId());
        data.putByte("growth", (byte) genetics.growth());
        data.putByte("gain", (byte) genetics.gain());
        data.putByte("resistance", (byte) genetics.resistance());
        data.putByte("scan", (byte) scanLevel);
        return stack;
    }

    public static CropCard card(ItemStack stack) {
        CompoundTag data = stack.getTag();
        return data == null ? null : CropCards.get(data.getString("owner"), data.getString("id"));
    }

    public static CropGenetics genetics(ItemStack stack) {
        CompoundTag data = stack.getTag();
        return data == null ? CropGenetics.BASE : new CropGenetics(data.getByte("growth"), data.getByte("gain"), data.getByte("resistance"));
    }

    public static int scanLevel(ItemStack stack) {
        return stack.getTag() == null ? -1 : stack.getTag().getByte("scan");
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof CropBed bed)) return InteractionResult.PASS;
        ItemStack stack = context.getItemInHand();
        CropCard crop = card(stack);
        if (crop == null || crop == Ic2Crops.WEED || bed.isCrossingBase() || !crop.canGrow(bed)) return InteractionResult.PASS;
        if (context.getLevel().isClientSide) return InteractionResult.SUCCESS;
        if (!bed.tryPlant(crop, genetics(stack), scanLevel(stack))) return InteractionResult.PASS;
        if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) stack.shrink(1);
        return InteractionResult.CONSUME;
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        CropCard crop = card(stack);
        return crop == null || scanLevel(stack) <= 0 ? UNKNOWN_PLANT : crop.getUnlocalizedName();
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> output, TooltipFlag flags) {
        if (scanLevel(stack) < 4 || card(stack) == null) return;
        CropGenetics stats = genetics(stack);
        output.add(Component.translatable("gtibdcrops.analyzer.growth", stats.growth()).withStyle(ChatFormatting.GREEN));
        output.add(Component.translatable("gtibdcrops.analyzer.gain", stats.gain()).withStyle(ChatFormatting.GOLD));
        output.add(Component.translatable("gtibdcrops.analyzer.resistance", stats.resistance()).withStyle(ChatFormatting.AQUA));
    }
}
