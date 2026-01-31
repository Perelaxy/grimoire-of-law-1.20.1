package net.pozzums.grimoire_of_law.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.pozzums.grimoire_of_law.client.screen.ContractScreen;
import net.pozzums.grimoire_of_law.screen.ModScreenHandlers;

public class GOLClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Register screen handlers
        HandledScreens.register(ModScreenHandlers.CONTRACT_SCREEN_HANDLER, ContractScreen::new);
    }
}
