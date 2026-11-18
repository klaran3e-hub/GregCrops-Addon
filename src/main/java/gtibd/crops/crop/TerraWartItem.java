package gtibd.crops.crop;

import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

/** Status-effect handling from IC2 ItemTerraWart. */
final class TerraWartItem extends Item {
    private static final List<MobEffect> REMOVED = List.of(MobEffects.CONFUSION, MobEffects.DIG_SLOWDOWN,
            MobEffects.HUNGER, MobEffects.MOVEMENT_SLOWDOWN, MobEffects.WEAKNESS, MobEffects.BLINDNESS,
            MobEffects.POISON, MobEffects.WITHER);

    TerraWartItem() {
        super(new Properties().rarity(Rarity.RARE)
                .food(new FoodProperties.Builder().nutrition(0).saturationMod(1.0f).alwaysEat().build()));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity entity) {
        if (!world.isClientSide) {
            REMOVED.forEach(entity::removeEffect);
            MobEffect radiation = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("ic2", "radiation"));
            MobEffectInstance effect = radiation == null ? null : entity.getEffect(radiation);
            if (effect != null) {
                entity.removeEffect(radiation);
                if (effect.getDuration() > 600) {
                    entity.addEffect(new MobEffectInstance(radiation, effect.getDuration() - 600, effect.getAmplifier()));
                }
            }
        }
        return super.finishUsingItem(stack, world, entity);
    }
}
