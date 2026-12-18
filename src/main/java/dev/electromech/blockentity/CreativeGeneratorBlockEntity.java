package dev.electromech.blockentity;

import dev.electromech.energy.ElectricNode;
import dev.electromech.energy.EnergyBuffer;
import dev.electromech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Бесконечный источник энергии — для тестов. */
public class CreativeGeneratorBlockEntity extends MachineBlockEntity implements ElectricNode {
	private final EnergyBuffer energy = new EnergyBuffer(EnergyBuffer.Mode.SOURCE, 1000, 200);

	public CreativeGeneratorBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.CREATIVE_GENERATOR, pos, state);
	}

	@Override
	public EnergyBuffer energy() {
		return energy;
	}

	@Override
	protected void work(Level level) {
		energy.insert(energy.maxTransfer * INTERVAL);
		ElectricNode.push(level, getBlockPos(), this);
	}

	@Override
	public Component describe() {
		return Component.translatable("message.electromech.creative_generator");
	}
}
