package gtibd.crops.crop.ic2;

import gtibd.crops.crop.CropBed;
import gtibd.crops.crop.CropSubstrate;
import gtibd.crops.crop.Ic2CropCard;
import gtibd.crops.crop.Ic2CropType;
import gtibd.crops.math.CropProperties;
import java.util.List;
import java.util.Optional;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Ported from IndustrialCraft 2 2.9.40. */
public class CropEating extends Ic2CropCard {
    private static final int ROOT_LENGTH = 5;
    public CropEating(Ic2CropType cropType) {
        super(cropType);
    }

    @Override
    public String getDiscoveredBy() {
        return "Hasudako";
    }

    @Override
    public CropProperties getProperties() {
        return new CropProperties(6, 1, 1, 3, 1, 4);
    }

    @Override
    public String[] getAttributes() {
        return new String[]{"Bad", "Food"};
    }

    @Override
    public boolean canGrow(CropBed crop) {
        if (crop.getCurrentAge() < 2) {
            return crop.getLightLevel() > 10;
        }
        return crop.isBlockBelow(Blocks.LAVA) && crop.getCurrentAge() < this.getMaxAge() && crop.getLightLevel() > 10;
    }

    @Override
    public int getOptimalHarvestAge(CropBed crop) {
        return this.getMaxAge() - 2;
    }

    @Override
    public boolean canBeHarvested(CropBed crop) {
        return crop.getCurrentAge() >= this.getOptimalHarvestAge(crop) && crop.getCurrentAge() < this.getMaxAge();
    }

    @Override
    protected ItemStack getTypicalGain() { return new ItemStack(Blocks.CACTUS); }

    @Override
    public ItemStack getGain(CropBed crop) {
        return this.canBeHarvested(crop) ? getTypicalGain() : ItemStack.EMPTY;
    }

    @Override
    public void tick(CropBed crop) {
        if (crop.getCurrentAge() == 0) {
            return;
        }
        BlockPos coords = crop.getPosition();
        double xcentered = (double)coords.getX() + 0.5;
        double ycentered = (double)coords.getY() + 0.5;
        double zcentered = (double)coords.getZ() + 0.5;
        if (crop.getCustomData().getBoolean("eaten")) {
            CropBed.drop(crop.getWorld(), coords, new ItemStack(Items.ROTTEN_FLESH));
            crop.getCustomData().putBoolean("eaten", false);
        }
        List<LivingEntity> nearby = crop.getWorld().getEntitiesOfClass(LivingEntity.class, new AABB(xcentered - 1.0, (double)coords.getY(), zcentered - 1.0, xcentered + 1.0, (double)coords.getY() + 1.0 + 1.0, zcentered + 1.0), EntitySelector.NO_CREATIVE_OR_SPECTATOR);
        if (nearby.isEmpty()) {
            return;
        }
        Collections.shuffle(nearby);
        for (LivingEntity entity : nearby) {
            if (entity instanceof Player && ((Player)entity).getAbilities().instabuild) continue;
            entity.setDeltaMovement((xcentered - entity.getX()) * 0.5, Math.min(entity.getDeltaMovement().y, -0.05), (zcentered - entity.getZ()) * 0.5);
            entity.hurt(CropBed.eatingDamage(crop.getWorld()), (float)(crop.getCurrentAge() + 1) * 2.0f);
            if (!CropEating.hasMetalArmor(entity)) {
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 64, 50));
                entity.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 64, 0));
                entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 64, 0));
            }
            if (this.canGrow(crop)) {
                crop.setGrowthPoints(crop.getGrowthPoints() + 100);
            }
            crop.getWorld().playSound(null, xcentered, ycentered, zcentered, SoundEvents.GENERIC_EAT, SoundSource.BLOCKS, 1.0f, crop.random().nextFloat() * 0.1f + 0.9f);
            crop.getCustomData().putBoolean("eaten", true);
            break;
        }
    }

    @Override
    public int getRootsLength(CropBed crop) {
        return ROOT_LENGTH;
    }

    @Override
    public Optional<CropSubstrate> growthSubstrate() {
        return Optional.of(new CropSubstrate(List.of(new ItemStack(Items.LAVA_BUCKET)), ROOT_LENGTH - 1, true));
    }

    @Override
    public int getGrowthDuration(CropBed crop) {
        float multiplier = 1.0f;
        var level = crop.getLevel();
        if (level != null) {
            var biome = level.getBiome(crop.getBlockPos());
            var swamp = TagKey.create(Registries.BIOME, new ResourceLocation("forge", "is_swamp"));
            if (biome.is(swamp) || biome.is(BiomeTags.IS_MOUNTAIN)) multiplier /= 1.5f;
        }
        return (int) (super.getGrowthDuration(crop) * multiplier / (1.0f + crop.getTerrainAirQuality() / 10.0f));
    }

    private static boolean hasMetalArmor(LivingEntity entity) {
        if (!(entity instanceof Player player)) {
            return false;
        }
        for (ItemStack stack : player.getArmorSlots()) {
            if (stack.getItem() instanceof ArmorItem armor && switch (armor.getMaterial().getName()) {
                case "chainmail", "iron", "gold", "netherite" -> true;
                default -> false;
            }) return true;
        }
        return false;
    }
}
