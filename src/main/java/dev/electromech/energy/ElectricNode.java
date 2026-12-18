package dev.electromech.energy;

import dev.electromech.blockentity.MachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Блок-сущность, участвующая в электросети. Модель «толкающая»:
 * источники и кабели сами проталкивают энергию соседям (раз в INTERVAL тиков).
 */
public interface ElectricNode {
	Direction[] DIRECTIONS = Direction.values(); // кэш: values() каждый раз копирует массив

	EnergyBuffer energy();

	/** Вызывать из work(). Лимит передачи масштабируется на INTERVAL. */
	static void push(Level level, BlockPos pos, ElectricNode self) {
		EnergyBuffer src = self.energy();
		if (src.mode == EnergyBuffer.Mode.SINK || src.getEnergy() <= 0) {
			return; // пустой кабель не делает ни одного поиска соседей
		}

		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (Direction dir : DIRECTIONS) {
			if (src.getEnergy() <= 0) {
				break;
			}
			cursor.setWithOffset(pos, dir);
			BlockEntity be = level.getBlockEntity(cursor); // не загружает чанки
			if (!(be instanceof ElectricNode other)) {
				continue;
			}
			EnergyBuffer dst = other.energy();
			if (dst.mode == EnergyBuffer.Mode.SOURCE) {
				continue;
			}

			int amount = Math.min(src.maxTransfer * MachineBlockEntity.INTERVAL, src.getEnergy());

			if (src.mode == EnergyBuffer.Mode.CONDUCTOR && dst.mode == EnergyBuffer.Mode.CONDUCTOR) {
				float diff = src.fill() - dst.fill();
				if (diff <= 0f) {
					continue;
				}
				amount = Math.min(amount, Math.max(1, (int) (diff * src.capacity / 2f)));
			}

			int moved = dst.insert(amount);
			if (moved > 0) {
				src.extract(moved);
				be.setChanged();
			}
		}
	}
}
