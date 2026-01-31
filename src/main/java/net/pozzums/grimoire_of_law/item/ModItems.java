package net.pozzums.grimoire_of_law.item;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.pozzums.grimoire_of_law.GrimoireOfLaw;

public class ModItems {
    public static final Item CONTRACT_ITEM = registerItem("contract", 
        new ContractItem(new FabricItemSettings().maxCount(1)));

    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, new Identifier(GrimoireOfLaw.MOD_ID, name), item);
    }

    public static void registerModItems() {
        GrimoireOfLaw.LOGGER.info("Registering Mod Items for " + GrimoireOfLaw.MOD_ID);

        // Add to creative inventory
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(content -> {
            content.add(CONTRACT_ITEM);
        });
    }
}
