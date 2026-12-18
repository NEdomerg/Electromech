package dev.electromech.block;

import com.mojang.serialization.MapCodec;
import dev.electromech.blockentity.CreativeGeneratorBlockEntity;
import dev.electromech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class CreativeGeneratorBlock extends MachineBlock<CreativeGeneratorBlockEntity> {
	public static final MapCodec<CreativeGeneratorBlock> CODEC = simpleCodec(CreativeGeneratorBlock::new);

	public CreativeGeneratorBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<CreativeGeneratorBlock> codec() {
		return CODEC;
	}

	@Override
	protected BlockEntityType<CreativeGeneratorBlockEntity> blockEntityType() {
		return ModBlockEntities.CREATIVE_GENERATOR;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new CreativeGeneratorBlockEntity(pos, state);
	}
}
