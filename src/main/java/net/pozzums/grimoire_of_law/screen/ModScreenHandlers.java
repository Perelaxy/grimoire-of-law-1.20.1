package net.pozzums.grimoire_of_law.screen;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;
import net.pozzums.grimoire_of_law.GrimoireOfLaw;

public class ModScreenHandlers {
    public static final ScreenHandlerType<ContractScreenHandler> CONTRACT_SCREEN_HANDLER =
            Registry.register(Registries.SCREEN_HANDLER, new Identifier(GrimoireOfLaw.MOD_ID, "contract"),
                    new ScreenHandlerType<>(ContractScreenHandler::new, null));

    public static void registerScreenHandlers() {
        GrimoireOfLaw.LOGGER.info("Registering Screen Handlers for " + GrimoireOfLaw.MOD_ID);
    }
}
