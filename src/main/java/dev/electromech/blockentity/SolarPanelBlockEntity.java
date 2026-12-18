package dev.electromech.blockentity;

import dev.electromech.energy.ElectricNode;
import dev.electromech.energy.EnergyBuffer;
import dev.electromech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class SolarPanelBlockEntity extends MachineBlockEntity implements ElectricNode {
	public static final int GENERATION_PER_TICK = 6;

	private final EnergyBuffer energy = new EnergyBuffer(EnergyBuffer.Mode.SOURCE, 200, 100);

	public SolarPanelBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.SOLAR_PANEL, pos, state);
	}

	@Override
	public EnergyBuffer energy() {
		return energy;
	}

	@Override
	protected void work(Level level) {
		BlockPos above = getBlockPos().above();
		// Небо видно и достаточно светло (ночью небесный свет падает).
		if (level.canSeeSky(above) && level.getMaxLocalRawBrightness(above) >= 12) {
			if (energy.insert(GENERATION_PER_TICK * INTERVAL) > 0) {
				setChanged();
			}
		}
		ElectricNode.push(level, getBlockPos(), this);
	}

	@Override
	public Component describe() {
		return Component.translatable("message.electromech.energy", energy.getEnergy(), energy.capacity);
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
