package dev.electromech.blockentity;

import dev.electromech.kinetic.KineticBlockEntity;
import dev.electromech.kinetic.KineticNetwork;
import dev.electromech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/**
 * Водяное колесо. Мощность зависит от текущей воды рядом: каждый соседний блок
 * ТЕКУЩЕЙ воды даёт 96 SU, вода сверху (водопад) считается вдвое. Источники воды не крутят.
 */
public class WaterWheelBlockEntity extends KineticBlockEntity {
	public static final float SPEED = 32f;
	public static final int SU_PER_FLOW = 96;
	public static final int MAX_FLOW = 6;

	private int flow;

	public WaterWheelBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.WATER_WHEEL, pos, state);
	}

	@Override
	public boolean isSourceType() {
		return true;
	}

	@Override
	public int stressCapacity() {
		return flow * SU_PER_FLOW;
	}

	@Override
	public float sourceSpeed() {
		return SPEED;
	}

	@Override
	protected void work(Level level) {
		flow = countFlow(level);
		KineticNetwork.solve(level, this);
	}

	private int countFlow(Level level) {
		int total = 0;
		for (Direction dir : Direction.values()) {
			FluidState fluid = level.getFluidState(getBlockPos().relative(dir));
			if (!fluid.is(FluidTags.WATER) || fluid.isSource()) {
				continue;
			}
			total += dir == Direction.UP ? 2 : 1;
		}
		return Math.min(total, MAX_FLOW);
	}

	@Override
	public Component describe() {
		return Component.translatable("message.electromech.wheel", flow, stressCapacity(), Math.round(getSpeed()));
	}
}
