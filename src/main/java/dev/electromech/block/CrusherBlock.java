package dev.electromech.block;

import com.mojang.serialization.MapCodec;
import dev.electromech.blockentity.CrusherBlockEntity;
import dev.electromech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class CrusherBlock extends MachineBlock<CrusherBlockEntity> {
	public static final MapCodec<CrusherBlock> CODEC = simpleCodec(CrusherBlock::new);

	public CrusherBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<CrusherBlock> codec() {
		return CODEC;
	}

	@Override
	protected BlockEntityType<CrusherBlockEntity> blockEntityType() {
		return ModBlockEntities.CRUSHER;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new CrusherBlockEntity(pos, state);
	}
}
