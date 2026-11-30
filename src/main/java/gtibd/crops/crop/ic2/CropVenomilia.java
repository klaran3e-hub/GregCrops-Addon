package gtibd.crops.crop.ic2;

import gtibd.crops.crop.CropBed;
import gtibd.crops.crop.CropContent;
import gtibd.crops.crop.Ic2CropCard;
import gtibd.crops.crop.Ic2CropType;
import gtibd.crops.math.CropProperties;
import java.util.List;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Ported from IndustrialCraft 2 2.9.40. */
public class CropVenomilia extends Ic2CropCard {
    public CropVenomilia(Ic2CropType cropType) {
        super(cropType);
    }

    @Override
    public String getDiscoveredBy() {
        return "raGan";
    }

    @Override
    public CropProperties getProperties() {
        return new CropProperties(3, 3, 1, 3, 3, 3);
    }

    @Override
    public String[] getAttributes() {
        return new String[]{"Purple", "Flower", "Tulip", "Poison"};
    }

    @Override
    public boolean canGrow(CropBed crop) {
        return crop.getCurrentAge() <= 3 && crop.getLightLevel() >= 12 || crop.getCurrentAge() == 4;
    }

    @Override
    public boolean canBeHarvested(CropBed crop) {
        return crop.getCurrentAge() >= 3;
    }

    @Override
    public int getOptimalHarvestAge(CropBed crop) {
        return 3;
    }

    @Override
    public List<ItemStack> harvestExamples() {
        return List.of(new ItemStack(CropContent.GRIN_POWDER.get()), new ItemStack(Items.PURPLE_DYE));
    }

    @Override
    public ItemStack getGain(CropBed crop) {
        if (crop.getCurrentAge() == 4) {
            return new ItemStack(CropContent.GRIN_POWDER.get());
        }
        if (crop.getCurrentAge() >= 3) {
            return new ItemStack(Items.PURPLE_DYE);
        }
        return ItemStack.EMPTY;
    }

    @Override
    public int getAgeAfterHarvest(CropBed crop) {
        return 2;
    }

    @Override
    public int getGrowthDuration(CropBed crop) {
        if (crop.getCurrentAge() >= 2) {
            return 600;
        }
        return 400;
    }

    @Override
    public boolean onRightClick(CropBed crop, Player player) {
        if (!player.isShiftKeyDown()) {
            this.onEntityCollision(crop, player);
        }
        return crop.performManualHarvest();
    }

    @Override
    public boolean onLeftClick(CropBed crop, Player player) {
        if (!player.isShiftKeyDown()) {
            this.onEntityCollision(crop, player);
        }
        return crop.pick();
    }

    @Override
    public boolean onEntityCollision(CropBed crop, Entity entity) {
        if (crop.getCurrentAge() == 4 && entity instanceof LivingEntity) {
            if (entity instanceof Player && entity.isShiftKeyDown() && crop.random().nextInt(50) != 0) {
                return super.onEntityCollision(crop, entity);
            }
            ((LivingEntity)entity).addEffect(new MobEffectInstance(MobEffects.POISON, (crop.random().nextInt(10) + 5) * 20, 0));
            crop.setCurrentAge(3);
            crop.updateState();
        }
        return super.onEntityCollision(crop, entity);
    }

    @Override
    public boolean isWeed(CropBed crop) {
        return crop.getCurrentAge() == 4 && crop.getStatGrowth() >= 8;
    }
}
