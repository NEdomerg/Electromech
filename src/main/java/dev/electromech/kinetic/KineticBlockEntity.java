package dev.electromech.kinetic;

import dev.electromech.blockentity.MachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Узел кинетической сети (валы, моторы, колёса, генераторы, станки).
 * Скорость не хранится в мире: «главный» источник сети подтверждает вращение,
 * а узел считается вращающимся, пока подтверждение свежее.
 */
public abstract class KineticBlockEntity extends MachineBlockEntity {
	public static final int DRIVE_TIMEOUT = 12;

	private float speed;
	private long lastDriven = -1000L;
	private KineticNetwork network;

	protected KineticBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	public boolean connectsTo(Direction face) {
		return true;
	}

	/** Нагрузка на сеть (SU). */
	public int stressImpact() {
		return 0;
	}

	public boolean isSourceType() {
		return false;
	}

	/** Мощность источника сейчас (0, если не работает). */
	public int stressCapacity() {
		return 0;
	}

	public float sourceSpeed() {
		return 0f;
	}

	public void onSolved(int loadShare) {
	}

	public void drive(float newSpeed, long gameTime) {
		this.speed = newSpeed;
		this.lastDriven = gameTime;
	}

	public float getSpeed() {
		Level level = getLevel();
		if (level == null) {
			return 0f;
		}
		return level.getGameTime() - lastDriven <= DRIVE_TIMEOUT ? speed : 0f;
	}

	KineticNetwork network() {
		return network;
	}

	void setNetwork(KineticNetwork network) {
		this.network = network;
	}

	// Конструкция изменилась (блок поставлен, загружен или убран) -> кэш сетей устарел.
	@Override
	public void setLevel(Level level) {
		super.setLevel(level);
		if (!level.isClientSide()) {
			KineticNetwork.invalidate();
		}
	}

	@Override
	public void setRemoved() {
		super.setRemoved();
		network = null;
		Level level = getLevel();
		if (level != null && !level.isClientSide()) {
			KineticNetwork.invalidate();
		}
	}
}
