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

public class CableBlockEntity extends MachineBlockEntity implements ElectricNode {
	private final EnergyBuffer energy = new EnergyBuffer(EnergyBuffer.Mode.CONDUCTOR, 400, 100);

	public CableBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.CABLE, pos, state);
	}

	@Override
	public EnergyBuffer energy() {
		return energy;
	}

	@Override
	protected void work(Level level) {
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
