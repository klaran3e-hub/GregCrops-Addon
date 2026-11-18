package gtibd.crops.crop;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public final class CropPlantBlock extends CropBedBlock {
    static final IntegerProperty AGE = BlockStateProperties.AGE_7;
    private final String cropKey;
    private final boolean redWheat;

    CropPlantBlock(String cropKey, int lightAge) {
        super(Properties.of().lightLevel(state -> state.getValue(AGE) == lightAge ? 7 : 0));
        this.cropKey = cropKey;
        this.redWheat = lightAge >= 0;
        registerDefaultState(stateDefinition.any().setValue(AGE, 0));
    }

    CropCard card() {
        return CropCards.get(cropKey);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return redWheat;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return level.getBlockEntity(pos) instanceof CropBed bed && bed.getCrop() != null
                ? bed.getCrop().getEmittedRedstoneSignal(bed) : 0;
    }
}
