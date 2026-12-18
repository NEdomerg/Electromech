package dev.electromech.blockentity;

import dev.electromech.kinetic.KineticBlockEntity;
import dev.electromech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Дробилка: пока вращается, раз в ~40 тиков перерабатывает по одному предмету,
 * лежащему сверху. Рецепты пока зашиты в коде (см. recipe()).
 */
public class CrusherBlockEntity extends KineticBlockEntity {
	public static final int STRESS = 64;
	private static final int WORK_TICKS = 80;

	private int progress;

	public CrusherBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.CRUSHER, pos, state);
	}

	@Override
	public int stressImpact() {
		return STRESS;
	}

	@Override
	protected void work(Level level) {
		float speed = getSpeed();
		if (speed <= 0f) {
			return;
		}

		progress += Math.max(1, (int) (speed / 32f)) * INTERVAL;
		if (progress < WORK_TICKS) {
			return;
		}
		progress = 0;

		BlockPos pos = getBlockPos();
		for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, new AABB(pos.above()))) {
			ItemStack result = recipe(entity.getItem());
			if (result.isEmpty()) {
				continue;
			}

			ItemStack rest = entity.getItem().copy();
			rest.shrink(1);
			if (rest.isEmpty()) {
				entity.discard();
			} else {
				entity.setItem(rest);
			}

			level.addFreshEntity(new ItemEntity(level,
					pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, result));
			break;
		}
	}

	private static ItemStack recipe(ItemStack in) {
		if (in.is(Items.COBBLESTONE)) {
			return new ItemStack(Items.GRAVEL);
		}
		if (in.is(Items.GRAVEL)) {
			return new ItemStack(Items.SAND);
		}
		if (in.is(Items.IRON_ORE)) {
			return new ItemStack(Items.RAW_IRON, 2);
		}
		if (in.is(Items.GOLD_ORE)) {
			return new ItemStack(Items.RAW_GOLD, 2);
		}
		return ItemStack.EMPTY;
	}

	@Override
	public Component describe() {
		return Component.translatable("message.electromech.kinetic", Math.round(getSpeed()));
	}
}
