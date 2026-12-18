package dev.electromech.block;

import com.mojang.serialization.MapCodec;
import dev.electromech.blockentity.WaterWheelBlockEntity;
import dev.electromech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class WaterWheelBlock extends MachineBlock<WaterWheelBlockEntity> {
	public static final MapCodec<WaterWheelBlock> CODEC = simpleCodec(WaterWheelBlock::new);

	public WaterWheelBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<WaterWheelBlock> codec() {
		return CODEC;
	}

	@Override
	protected BlockEntityType<WaterWheelBlockEntity> blockEntityType() {
		return ModBlockEntities.WATER_WHEEL;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new WaterWheelBlockEntity(pos, state);
	}
}
