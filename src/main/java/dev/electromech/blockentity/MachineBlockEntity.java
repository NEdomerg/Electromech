package dev.electromech.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * База для всех машин мода. Работа выполняется раз в INTERVAL тиков, причём фаза
 * зависит от позиции блока: тысячи машин не просыпаются в один и тот же тик.
 * Все величины в work() масштабируются на INTERVAL, так что баланс «в тик» не меняется.
 */
public abstract class MachineBlockEntity extends BlockEntity {
	public static final int INTERVAL = 4;

	private int phase = -1;

	protected MachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	/** Вызывается блоком каждый тик на сервере; сама работа — раз в INTERVAL тиков. */
	public final void tickServer() {
		Level level = getLevel();
		if (level == null) {
			return;
		}
		if (phase < 0) {
			phase = Math.floorMod(getBlockPos().asLong(), INTERVAL);
		}
		if ((level.getGameTime() + phase) % INTERVAL != 0) {
			return;
		}
		work(level);
	}

	/** Полезная работа за INTERVAL тиков. */
	protected abstract void work(Level level);

	/** Текст, который игрок видит при ПКМ по блоку. */
	public Component describe() {
		return Component.empty();
	}
}
