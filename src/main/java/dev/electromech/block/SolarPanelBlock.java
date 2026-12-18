package dev.electromech.block;

import com.mojang.serialization.MapCodec;
import dev.electromech.blockentity.SolarPanelBlockEntity;
import dev.electromech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class SolarPanelBlock extends MachineBlock<SolarPanelBlockEntity> {
	public static final MapCodec<SolarPanelBlock> CODEC = simpleCodec(SolarPanelBlock::new);

	public SolarPanelBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<SolarPanelBlock> codec() {
		return CODEC;
	}

	@Override
	protected BlockEntityType<SolarPanelBlockEntity> blockEntityType() {
		return ModBlockEntities.SOLAR_PANEL;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new SolarPanelBlockEntity(pos, state);
	}
}
