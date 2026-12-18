package dev.electromech.block;

import com.mojang.serialization.MapCodec;
import dev.electromech.blockentity.GeneratorBlockEntity;
import dev.electromech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Генератор с тремя уровнями. Прокачка: ПКМ железом (1->2) или алмазами (2->3). */
public class GeneratorBlock extends MachineBlock<GeneratorBlockEntity> {
	public static final MapCodec<GeneratorBlock> CODEC = simpleCodec(GeneratorBlock::new);
	public static final IntegerProperty TIER = IntegerProperty.create("tier", 1, 3);

	public static final int IRON_COST = 4;
	public static final int DIAMOND_COST = 2;

	public GeneratorBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(TIER, 1));
	}

	@Override
	protected MapCodec<GeneratorBlock> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(TIER);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}

		int tier = state.getValue(TIER);
		ItemStack held = player.getMainHandItem();
		if (tier == 1 && held.is(Items.IRON_INGOT) && held.getCount() >= IRON_COST) {
			held.consume(IRON_COST, player);
			upgrade(level, pos, state, player, 2);
			return InteractionResult.SUCCESS;
		}
		if (tier == 2 && held.is(Items.DIAMOND) && held.getCount() >= DIAMOND_COST) {
			held.consume(DIAMOND_COST, player);
			upgrade(level, pos, state, player, 3);
			return InteractionResult.SUCCESS;
		}
		return super.useWithoutItem(state, level, pos, player, hit);
	}

	private static void upgrade(Level level, BlockPos pos, BlockState state, Player player, int newTier) {
		level.setBlock(pos, state.setValue(TIER, newTier), Block.UPDATE_ALL);
		player.sendSystemMessage(Component.translatable("message.electromech.upgraded", newTier));
	}

	@Override
	protected BlockEntityType<GeneratorBlockEntity> blockEntityType() {
		return ModBlockEntities.GENERATOR;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new GeneratorBlockEntity(pos, state);
	}
}
