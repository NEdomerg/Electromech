package dev.electromech.block;

import com.mojang.serialization.MapCodec;
import dev.electromech.blockentity.ShaftBlockEntity;
import dev.electromech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** Вал: ставится вдоль грани, по которой кликнули. */
public class ShaftBlock extends MachineBlock<ShaftBlockEntity> {
	public static final MapCodec<ShaftBlock> CODEC = simpleCodec(ShaftBlock::new);
	public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;

	public ShaftBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(AXIS, Direction.Axis.Y));
	}

	@Override
	protected MapCodec<ShaftBlock> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AXIS);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(AXIS, context.getClickedFace().getAxis());
	}

	@Override
	protected boolean hasTicker() {
		return false;
	}

	@Override
	protected BlockEntityType<ShaftBlockEntity> blockEntityType() {
		return ModBlockEntities.SHAFT;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new ShaftBlockEntity(pos, state);
	}
}
