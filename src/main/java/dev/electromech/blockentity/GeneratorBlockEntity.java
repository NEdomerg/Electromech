package dev.electromech.blockentity;

import dev.electromech.block.GeneratorBlock;
import dev.electromech.energy.ElectricNode;
import dev.electromech.energy.EnergyBuffer;
import dev.electromech.kinetic.KineticBlockEntity;
import dev.electromech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Генератор: вращение -> электричество. Уровень (1..3) хранится в состоянии блока.
 * Если буфер полон (провода не забирают энергию), нагрузка на вал снимается.
 */
public class GeneratorBlockEntity extends KineticBlockEntity implements ElectricNode {
	/** Индексы 1..3. */
	public static final int[] STRESS = {0, 64, 128, 256};
	public static final int[] OUTPUT = {0, 6, 18, 46};

	private final EnergyBuffer energy = new EnergyBuffer(EnergyBuffer.Mode.SOURCE, 2000, 400);

	public GeneratorBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.GENERATOR, pos, state);
	}

	private int tier() {
		return getBlockState().getValue(GeneratorBlock.TIER);
	}

	@Override
	public EnergyBuffer energy() {
		return energy;
	}

	@Override
	public int stressImpact() {
		int tier = tier();
		return energy.space() >= OUTPUT[tier] * INTERVAL ? STRESS[tier] : 0;
	}

	@Override
	protected void work(Level level) {
		int out = OUTPUT[tier()] * INTERVAL;
		if (getSpeed() > 0f && energy.space() >= out) {
			energy.insert(out);
			setChanged();
		}
		ElectricNode.push(level, getBlockPos(), this);
	}

	@Override
	public Component describe() {
		int tier = tier();
		return Component.translatable("message.electromech.generator",
				tier, energy.getEnergy(), energy.capacity, OUTPUT[tier], STRESS[tier], Math.round(getSpeed()));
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
