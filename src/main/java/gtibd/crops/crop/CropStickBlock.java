package gtibd.crops.crop;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public final class CropStickBlock extends CropBedBlock {
    static final BooleanProperty CROSSING_BASE = BooleanProperty.create("crossing_base");

    public CropStickBlock() {
        super(Properties.of());
        registerDefaultState(stateDefinition.any().setValue(CROSSING_BASE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CROSSING_BASE);
    }
}
