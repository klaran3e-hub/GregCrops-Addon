package gtibd.crops.crop;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** IC2 ItemMug's use time, effects, amplifier limits, and empty return container. */
final class CoffeeMug extends Item {
    enum Type {
        COLD(1, 600), DARK(5, 1200), COFFEE(6, 1200);

        final int maxAmplifier;
        final int extraDuration;

        Type(int maxAmplifier, int extraDuration) {
            this.maxAmplifier = maxAmplifier;
            this.extraDuration = extraDuration;
        }
    }

    private final Type type;

    CoffeeMug(Type type) {
        super(new Properties().stacksTo(1));
        this.type = type;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!(entity instanceof Player player)) return stack;
        if (!level.isClientSide) {
            int highest = Math.max(amplify(player, MobEffects.MOVEMENT_SPEED), amplify(player, MobEffects.DIG_SPEED));
            if (type == Type.COFFEE) highest -= 2;
            if (highest >= 3) player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, (highest - 2) * 200, 0));
            if (highest >= 4) player.addEffect(new MobEffectInstance(MobEffects.HARM, 1, highest - 3));
        }
        return CropContent.EMPTY_MUG.get().getDefaultInstance();
    }

    private int amplify(Player player, MobEffect effect) {
        MobEffectInstance previous = player.getEffect(effect);
        if (previous == null) {
            player.addEffect(new MobEffectInstance(effect, 300, 0));
            return 1;
        }
        int amplifier = previous.getAmplifier();
        if (amplifier < type.maxAmplifier) amplifier++;
        player.addEffect(new MobEffectInstance(effect, previous.getDuration() + type.extraDuration, amplifier));
        return amplifier;
    }

    @Override
    public int getUseDuration(ItemStack stack) { return 32; }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.DRINK; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }
}
