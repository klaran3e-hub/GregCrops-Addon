package gtibd.crops.crop;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

public record CropSubstrate(List<ItemStack> examples, int maxDepth, boolean solidColumn) {
    public static CropSubstrate fromTags(Collection<TagKey<Block>> tags, List<Block> preferredBlocks,
                                         int maxDepth, boolean solidColumn) {
        Stream<Block> taggedBlocks = tags.stream().filter(Objects::nonNull)
                .map(BuiltInRegistries.BLOCK::getTag).flatMap(Optional::stream)
                .flatMap(HolderSet.Named::stream).map(Holder::value);
        List<ItemStack> examples = Stream.concat(preferredBlocks.stream().filter(Objects::nonNull), taggedBlocks)
                .map(Block::asItem).filter(item -> item != Items.AIR).distinct().map(ItemStack::new).toList();
        return new CropSubstrate(examples, maxDepth, solidColumn);
    }
}
