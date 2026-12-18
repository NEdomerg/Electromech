package dev.electromech.block;

import com.mojang.serialization.MapCodec;
import dev.electromech.blockentity.ElectricMotorBlockEntity;
import dev.electromech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class ElectricMotorBlock extends MachineBlock<ElectricMotorBlockEntity> {
	public static final MapCodec<ElectricMotorBlock> CODEC = simpleCodec(ElectricMotorBlock::new);

	public ElectricMotorBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<ElectricMotorBlock> codec() {
		return CODEC;
	}

	@Override
	protected BlockEntityType<ElectricMotorBlockEntity> blockEntityType() {
		return ModBlockEntities.ELECTRIC_MOTOR;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new ElectricMotorBlockEntity(pos, state);
	}
}
