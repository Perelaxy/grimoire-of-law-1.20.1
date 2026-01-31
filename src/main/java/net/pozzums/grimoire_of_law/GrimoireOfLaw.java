package net.pozzums.grimoire_of_law;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.pozzums.grimoire_of_law.command.ContractCommand;
import net.pozzums.grimoire_of_law.event.ContractEventHandler;
import net.pozzums.grimoire_of_law.item.ModItems;
import net.pozzums.grimoire_of_law.screen.ModScreenHandlers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GrimoireOfLaw implements ModInitializer {
	public static final String MOD_ID = "grimoire_of_law";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Initializing Grimoire of Law");

		// Register items
		ModItems.registerModItems();

		// Register screen handlers
		ModScreenHandlers.registerScreenHandlers();

		// Register events
		ContractEventHandler.register();

		// Register commands
		CommandRegistrationCallback.EVENT.register(ContractCommand::register);

		LOGGER.info("Grimoire of Law initialized successfully!");
	}
}
