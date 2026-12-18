package dev.electromech.block;

import dev.electromech.blockentity.MachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Общая база блоков-машин: серверный тикер и вывод информации по ПКМ. */
public abstract class MachineBlock<E extends MachineBlockEntity> extends BaseEntityBlock {
	protected MachineBlock(Properties properties) {
		super(properties);
	}

	protected abstract BlockEntityType<E> blockEntityType();

	/** Пассивным блокам (валы) тикер не нужен вовсе — нулевая стоимость. */
	protected boolean hasTicker() {
		return true;
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide() || !hasTicker()) {
			return null;
		}
		return createTickerHelper(type, blockEntityType(), (lvl, pos, st, be) -> be.tickServer());
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		if (level.getBlockEntity(pos) instanceof MachineBlockEntity be) {
			player.sendSystemMessage(be.describe());
		}
		return InteractionResult.SUCCESS;
	}
}
