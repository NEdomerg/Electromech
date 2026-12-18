package dev.electromech;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTabs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.electromech.registry.ModBlockEntities;
import dev.electromech.registry.ModBlocks;

public class ElectroMech implements ModInitializer {
	public static final String MOD_ID = "electromech";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		// Порядок важен: блоки -> типы блок-сущностей.
		ModBlocks.initialize();
		ModBlockEntities.initialize();

		// ВНИМАНИЕ: если импорт CreativeModeTabEvents выше не найден, поищи класс в Fabric API
		// (IDE: Ctrl+N -> CreativeModeTabEvents). Пакет менялся между версиями.
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.REDSTONE_BLOCKS).register(tab -> {
			tab.accept(ModBlocks.WATER_WHEEL.asItem());
			tab.accept(ModBlocks.GENERATOR.asItem());
			tab.accept(ModBlocks.CREATIVE_GENERATOR.asItem());
			tab.accept(ModBlocks.SOLAR_PANEL.asItem());
			tab.accept(ModBlocks.CABLE.asItem());
			tab.accept(ModBlocks.ELECTRIC_MOTOR.asItem());
			tab.accept(ModBlocks.SHAFT.asItem());
			tab.accept(ModBlocks.CRUSHER.asItem());
		});

		LOGGER.info("ElectroMech загружен");
	}
}
