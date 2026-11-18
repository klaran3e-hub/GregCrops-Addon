package gtibd.crops.crop;

import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.capability.forge.GTCapability;
import com.gregtechceu.gtceu.api.item.capability.ElectricItem;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.network.NetworkHooks;

/** IC2's handheld Cropnalyzer, with the GTCEu electric item capability. */
final class CropAnalyzerItem extends Item {
    static final int MAX_CHARGE = 100000;
    static final int TIER = 2;

    CropAnalyzerItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, CompoundTag tag) {
        return new ICapabilityProvider() {
            private final LazyOptional<ElectricItem> electric = LazyOptional.of(() -> new ElectricItem(stack, MAX_CHARGE, TIER, true, false));

            @Override
            public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side) {
                return capability == GTCapability.CAPABILITY_ELECTRIC_ITEM ? electric.cast() : LazyOptional.empty();
            }
        };
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack analyzer = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer) {
            NetworkHooks.openScreen(serverPlayer, new SimpleMenuProvider(
                    (id, inventory, user) -> new CropAnalyzerMenu(id, inventory, hand),
                    analyzer.getHoverName()), data -> data.writeEnum(hand));
        }
        return InteractionResultHolder.sidedSuccess(analyzer, level.isClientSide);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || player.isShiftKeyDown() ||
                !(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof CropBed bed)) return InteractionResult.PASS;
        CropCard card = bed.getCrop();
        if (card == null) return InteractionResult.PASS;
        if (context.getLevel().isClientSide) return InteractionResult.SUCCESS;
        var power = GTCapabilityHelper.getElectricItem(stack);
        if (power == null || power.getCharge() < 900) return InteractionResult.PASS;
        power.discharge(900, TIER, true, false, false);
        player.sendSystemMessage(Component.translatable("gtibdcrops.analyzer.crop", Component.translatable(card.getUnlocalizedName()), card.getDiscoveredBy()));
        player.sendSystemMessage(Component.translatable("gtibdcrops.analyzer.age", bed.getCurrentAge(), card.getMaxAge()));
        player.sendSystemMessage(Component.translatable("gtibdcrops.analyzer.terrain", bed.getStorageNutrients(), bed.getStorageWater(), bed.getStorageWeedEX()));
        player.sendSystemMessage(Component.translatable("gtibdcrops.analyzer.points", bed.getGrowthPoints(), card.getGrowthDuration(bed)));
        return InteractionResult.CONSUME;
    }
}
