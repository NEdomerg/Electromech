package dev.electromech.blockentity;

import dev.electromech.energy.ElectricNode;
import dev.electromech.energy.EnergyBuffer;
import dev.electromech.kinetic.KineticBlockEntity;
import dev.electromech.kinetic.KineticNetwork;
import dev.electromech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Мост «электричество -> вращение». Тратит 0.25 Э на каждую SU нагрузки,
 * что дороже, чем генераторы вырабатывают с SU: вечный двигатель невозможен.
 */
public class ElectricMotorBlockEntity extends KineticBlockEntity implements ElectricNode {
	public static final float SPEED = 64f;
	public static final int CAPACITY_SU = 256;
	public static final int BASE_COST = 2;

	private final EnergyBuffer energy = new EnergyBuffer(EnergyBuffer.Mode.SINK, 1000, 200);
	private boolean active;
	private int loadShare;

	public ElectricMotorBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.ELECTRIC_MOTOR, pos, state);
	}

	@Override
	public EnergyBuffer energy() {
		return energy;
	}

	@Override
	public boolean isSourceType() {
		return true;
	}

	@Override
	public int stressCapacity() {
		return active ? CAPACITY_SU : 0;
	}

	@Override
	public float sourceSpeed() {
		return SPEED;
	}

	@Override
	public void onSolved(int loadShare) {
		this.loadShare = loadShare;
	}

	@Override
	protected void work(Level level) {
		int cost = (loadShare > 0 ? BASE_COST + loadShare / 4 : 0) * INTERVAL;
		active = energy.getEnergy() >= Math.max(cost, 1);
		if (active && cost > 0) {
			energy.extract(cost);
			setChanged();
		}
		KineticNetwork.solve(level, this);
	}

	@Override
	public Component describe() {
		return Component.translatable("message.electromech.motor",
				energy.getEnergy(), energy.capacity, Math.round(getSpeed()));
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		energy.save(output);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		energy.load(input);
	}
}
