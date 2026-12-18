package dev.electromech.blockentity;

import dev.electromech.block.ShaftBlock;
import dev.electromech.kinetic.KineticBlockEntity;
import dev.electromech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class ShaftBlockEntity extends KineticBlockEntity {
	public ShaftBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.SHAFT, pos, state);
	}

	/** Вал соединяется только по своей оси. */
	@Override
	public boolean connectsTo(Direction face) {
		return face.getAxis() == getBlockState().getValue(ShaftBlock.AXIS);
	}

	@Override
	protected void work(Level level) {
		// Пассивный узел. Блок вала вообще не регистрирует тикер (см. ShaftBlock).
	}

	@Override
	public Component describe() {
		return Component.translatable("message.electromech.kinetic", Math.round(getSpeed()));
	}
}
