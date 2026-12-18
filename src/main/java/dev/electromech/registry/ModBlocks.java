package dev.electromech.registry;

import dev.electromech.ElectroMech;
import dev.electromech.block.CableBlock;
import dev.electromech.block.CrusherBlock;
import dev.electromech.block.CreativeGeneratorBlock;
import dev.electromech.block.ElectricMotorBlock;
import dev.electromech.block.GeneratorBlock;
import dev.electromech.block.WaterWheelBlock;
import dev.electromech.block.ShaftBlock;
import dev.electromech.block.SolarPanelBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

public final class ModBlocks {
	public static final CreativeGeneratorBlock CREATIVE_GENERATOR =
			register("creative_generator", CreativeGeneratorBlock::new, machine());
	public static final SolarPanelBlock SOLAR_PANEL =
			register("solar_panel", SolarPanelBlock::new, machine());
	public static final CableBlock CABLE =
			register("cable", CableBlock::new, partial().strength(1.0f));
	public static final ElectricMotorBlock ELECTRIC_MOTOR =
			register("electric_motor", ElectricMotorBlock::new, machine());
	public static final ShaftBlock SHAFT =
			register("shaft", ShaftBlock::new, partial().strength(1.5f));
	public static final CrusherBlock CRUSHER =
			register("crusher", CrusherBlock::new, machine());
	public static final WaterWheelBlock WATER_WHEEL =
			register("water_wheel", WaterWheelBlock::new, machine());
	public static final GeneratorBlock GENERATOR =
			register("generator", GeneratorBlock::new, machine());

	private ModBlocks() {
	}

	private static BlockBehaviour.Properties machine() {
		return BlockBehaviour.Properties.of()
				.strength(2.5f)
				.sound(SoundType.METAL)
				.requiresCorrectToolForDrops();
	}

	/** Для моделей, не занимающих весь блок (кабель, вал): соседние грани не скрываются. */
	private static BlockBehaviour.Properties partial() {
		return machine().noOcclusion();
	}

	private static <T extends Block> T register(String name, Function<BlockBehaviour.Properties, T> factory,
			BlockBehaviour.Properties properties) {
		Identifier id = ElectroMech.id(name);
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);

		T block = factory.apply(properties.setId(blockKey));
		Registry.register(BuiltInRegistries.BLOCK, blockKey, block);

		BlockItem item = new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(itemKey));
		Registry.register(BuiltInRegistries.ITEM, itemKey, item);
		return block;
	}

	/** Пустой метод: нужен, чтобы загрузить класс и инициализировать статические поля. */
	public static void initialize() {
	}
}
