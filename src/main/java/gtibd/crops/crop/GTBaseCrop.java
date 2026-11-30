package gtibd.crops.crop;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import gtibd.crops.math.CropProperties;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Stream;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Ported from GT5-Unofficial GTBaseCrop. */
final class GTBaseCrop extends LegacyCropCard {
    private static final int ROOT_LENGTH = 5;
    private final GtCropCatalog.Entry entry;
    private final int harvestAge;
    private final int afterHarvest;

    GTBaseCrop(GtCropCatalog.Entry entry) {
        super("gregtech", entry.id(), Math.max(3, entry.maxAge()));
        this.entry = entry;
        harvestAge = Math.min(Math.max(entry.harvestAge(), 2), getMaxAge());
        afterHarvest = Math.min(Math.max(entry.afterHarvest(), 1), getMaxAge() - 1);
    }

    @Override
    public String getUnlocalizedName() { return entry.lang(); }

    @Override
    public String getDiscoveredBy() { return entry.author(); }

    @Override
    public String[] getAttributes() { return entry.attributes(); }

    @Override
    public CropProperties getProperties() { return entry.properties(); }

    @Override
    public int getRootsLength(CropBed crop) { return ROOT_LENGTH; }

    @Override
    public Optional<CropSubstrate> growthSubstrate() {
        var material = entry.substrate();
        if (material == null) return Optional.empty();
        var tags = Arrays.asList(ChemicalHelper.getBlockTag(TagPrefix.block, material),
                ChemicalHelper.getBlockTag(TagPrefix.ore, material));
        var blocks = Arrays.asList(ChemicalHelper.getBlock(TagPrefix.block, material),
                ChemicalHelper.getBlock(TagPrefix.ore, material));
        return Optional.of(CropSubstrate.fromTags(tags, blocks, ROOT_LENGTH - 1, false));
    }

    @Override
    public int getAgeAfterHarvest(CropBed crop) { return afterHarvest; }

    @Override
    public boolean canGrow(CropBed crop) {
        int age = crop.getCurrentAge();
        // GT5 checks the substrate only for the final growth step.
        if (entry.substrate() != null && age == getMaxAge() - 1) {
            return crop.hasGtSubstrate(entry.substrate(), getRootsLength(crop));
        }
        return age < getMaxAge();
    }

    @Override
    public boolean canBeHarvested(CropBed crop) { return crop.getCurrentAge() >= harvestAge; }

    @Override
    public boolean canCross(CropBed crop) { return crop.getCurrentAge() + 2 > getMaxAge(); }

    @Override
    public ItemStack getGain(CropBed crop) {
        // The original special-drop array may contain the same stack multiple times.
        // A roll outside that array yields the main drop.
        var extras = entry.extraDrops();
        if (!extras.isEmpty()) {
            int index = ThreadLocalRandom.current().nextInt(extras.size() * 2 + 2);
            if (index < extras.size()) {
                ItemStack extra = extras.get(index).get();
                if (!extra.isEmpty()) return extra;
            }
        }
        return getTypicalGain();
    }

    @Override
    protected ItemStack getTypicalGain() { return entry.drop().get(); }

    @Override
    public List<ItemStack> harvestExamples() {
        return Stream.concat(Stream.of(entry.drop()), entry.extraDrops().stream()).map(drop -> drop.get()).toList();
    }

    @Override
    public boolean onRightClick(CropBed crop, Player player) {
        return canBeHarvested(crop) && crop.performManualHarvest();
    }
}
