package dev.electromech.block;

import com.mojang.serialization.MapCodec;
import dev.electromech.blockentity.CableBlockEntity;
import dev.electromech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class CableBlock extends MachineBlock<CableBlockEntity> {
	public static final MapCodec<CableBlock> CODEC = simpleCodec(CableBlock::new);

	public CableBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<CableBlock> codec() {
		return CODEC;
	}

	@Override
	protected BlockEntityType<CableBlockEntity> blockEntityType() {
		return ModBlockEntities.CABLE;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new CableBlockEntity(pos, state);
	}
}
