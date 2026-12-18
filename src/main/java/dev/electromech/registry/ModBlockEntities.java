package dev.electromech.registry;

import dev.electromech.ElectroMech;
import dev.electromech.blockentity.CableBlockEntity;
import dev.electromech.blockentity.CrusherBlockEntity;
import dev.electromech.blockentity.CreativeGeneratorBlockEntity;
import dev.electromech.blockentity.ElectricMotorBlockEntity;
import dev.electromech.blockentity.GeneratorBlockEntity;
import dev.electromech.blockentity.WaterWheelBlockEntity;
import dev.electromech.blockentity.ShaftBlockEntity;
import dev.electromech.blockentity.SolarPanelBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
	public static final BlockEntityType<CreativeGeneratorBlockEntity> CREATIVE_GENERATOR =
			register("creative_generator", CreativeGeneratorBlockEntity::new, ModBlocks.CREATIVE_GENERATOR);
	public static final BlockEntityType<SolarPanelBlockEntity> SOLAR_PANEL =
			register("solar_panel", SolarPanelBlockEntity::new, ModBlocks.SOLAR_PANEL);
	public static final BlockEntityType<CableBlockEntity> CABLE =
			register("cable", CableBlockEntity::new, ModBlocks.CABLE);
	public static final BlockEntityType<ElectricMotorBlockEntity> ELECTRIC_MOTOR =
			register("electric_motor", ElectricMotorBlockEntity::new, ModBlocks.ELECTRIC_MOTOR);
	public static final BlockEntityType<ShaftBlockEntity> SHAFT =
			register("shaft", ShaftBlockEntity::new, ModBlocks.SHAFT);
	public static final BlockEntityType<CrusherBlockEntity> CRUSHER =
			register("crusher", CrusherBlockEntity::new, ModBlocks.CRUSHER);
	public static final BlockEntityType<WaterWheelBlockEntity> WATER_WHEEL =
			register("water_wheel", WaterWheelBlockEntity::new, ModBlocks.WATER_WHEEL);
	public static final BlockEntityType<GeneratorBlockEntity> GENERATOR =
			register("generator", GeneratorBlockEntity::new, ModBlocks.GENERATOR);

	private ModBlockEntities() {
	}

	private static <T extends BlockEntity> BlockEntityType<T> register(String name,
			FabricBlockEntityTypeBuilder.Factory<? extends T> factory, Block... blocks) {
		return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, ElectroMech.id(name),
				FabricBlockEntityTypeBuilder.<T>create(factory, blocks).build());
	}

	public static void initialize() {
	}
}
