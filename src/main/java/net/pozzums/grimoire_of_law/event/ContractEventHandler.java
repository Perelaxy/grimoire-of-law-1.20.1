package net.pozzums.grimoire_of_law.event;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.pozzums.grimoire_of_law.GrimoireOfLaw;
import net.pozzums.grimoire_of_law.item.ContractItem;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ContractEventHandler {
    private static final UUID HEART_LOSS_UUID = UUID.fromString("a7d2c5e8-9b4f-4a1c-8f3d-1e6b7c9d0a2e");

    public static void register() {
        ServerLivingEntityEvents.AFTER_DEATH.register(ContractEventHandler::onEntityDeath);
    }

    private static void onEntityDeath(LivingEntity entity, DamageSource damageSource) {
        // Check if the victim is a player
        if (!(entity instanceof ServerPlayerEntity victim)) {
            return;
        }

        // Check if the attacker is a player
        if (!(damageSource.getAttacker() instanceof ServerPlayerEntity attacker)) {
            return;
        }

        // Don't process if it's suicide
        if (attacker.equals(victim)) {
            return;
        }

        // Get the server world
        ServerWorld world = (ServerWorld) entity.getWorld();

        GrimoireOfLaw.LOGGER.info("Player {} killed player {}, checking for contracts...", 
            attacker.getName().getString(), victim.getName().getString());

        // Search all players' inventories for active contracts
        List<ItemStack> violatedContracts = new ArrayList<>();
        for (ServerPlayerEntity player : world.getServer().getPlayerManager().getPlayerList()) {
            List<ItemStack> contracts = checkPlayerInventoryForContracts(player, attacker, victim);
            violatedContracts.addAll(contracts);
        }

        // Process all violated contracts
        if (!violatedContracts.isEmpty()) {
            GrimoireOfLaw.LOGGER.info("Found {} violated contracts!", violatedContracts.size());
            int totalHeartLoss = 0;
            
            for (ItemStack contract : violatedContracts) {
                totalHeartLoss += ContractItem.getHeartLoss(contract);
            }

            // Apply the penalty
            reduceMaxHealth(attacker, totalHeartLoss);

            // Notify the attacker
            attacker.sendMessage(
                Text.literal("═══════════════════════════════════").formatted(Formatting.DARK_RED, Formatting.BOLD),
                false
            );
            attacker.sendMessage(
                Text.literal("⚠ CONTRACT VIOLATION! ⚠").formatted(Formatting.RED, Formatting.BOLD),
                false
            );
            attacker.sendMessage(
                Text.literal("You killed ").formatted(Formatting.RED)
                    .append(Text.literal(victim.getName().getString()).formatted(Formatting.YELLOW))
                    .append(Text.literal(" in violation of " + violatedContracts.size() + " contract(s)!")),
                false
            );
            attacker.sendMessage(
                Text.literal("PERMANENT PENALTY: -" + totalHeartLoss + " hearts")
                    .formatted(Formatting.DARK_RED, Formatting.BOLD),
                false
            );
            attacker.sendMessage(
                Text.literal("═══════════════════════════════════").formatted(Formatting.DARK_RED, Formatting.BOLD),
                false
            );

            // Notify all online players
            for (ServerPlayerEntity player : world.getServer().getPlayerManager().getPlayerList()) {
                if (!player.equals(attacker)) {
                    player.sendMessage(
                        Text.literal(attacker.getName().getString()).formatted(Formatting.RED)
                            .append(Text.literal(" violated a protection contract by killing "))
                            .append(Text.literal(victim.getName().getString()).formatted(Formatting.YELLOW))
                            .append(Text.literal(" and lost " + totalHeartLoss + " hearts permanently!"))
                            .formatted(Formatting.GOLD),
                        false
                    );
                }
            }
        }
    }

    private static List<ItemStack> checkPlayerInventoryForContracts(PlayerEntity player, ServerPlayerEntity attacker, ServerPlayerEntity victim) {
        List<ItemStack> violatedContracts = new ArrayList<>();
        
        // Check main inventory
        for (ItemStack stack : player.getInventory().main) {
            if (stack.getItem() instanceof ContractItem && isContractViolated(stack, attacker, victim)) {
                violatedContracts.add(stack);
            }
        }
        
        // Check offhand
        ItemStack offhand = player.getInventory().offHand.get(0);
        if (offhand.getItem() instanceof ContractItem && isContractViolated(offhand, attacker, victim)) {
            violatedContracts.add(offhand);
        }

        return violatedContracts;
    }

    private static boolean isContractViolated(ItemStack contractStack, ServerPlayerEntity attacker, ServerPlayerEntity victim) {
        // Only process fully signed contracts
        if (!ContractItem.isFullySigned(contractStack)) {
            return false;
        }

        String killerName = ContractItem.getKiller(contractStack);
        String targetName = ContractItem.getTarget(contractStack);
        String attackerName = attacker.getName().getString();
        String victimName = victim.getName().getString();

        // Check if this contract matches the kill
        boolean violated = attackerName.equals(killerName) && victimName.equals(targetName);
        
        if (violated) {
            GrimoireOfLaw.LOGGER.info("Contract violation detected! Killer: {}, Target: {}", killerName, targetName);
        }

        return violated;
    }

    private static void reduceMaxHealth(ServerPlayerEntity player, int hearts) {
        EntityAttributeInstance maxHealthAttribute = player.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
        
        if (maxHealthAttribute == null) {
            GrimoireOfLaw.LOGGER.error("Could not get max health attribute for player {}", player.getName().getString());
            return;
        }

        // Remove existing modifier if present
        EntityAttributeModifier existingModifier = maxHealthAttribute.getModifier(HEART_LOSS_UUID);
        if (existingModifier != null) {
            maxHealthAttribute.removeModifier(HEART_LOSS_UUID);
        }

        // Calculate new modifier value (accumulate losses)
        double currentReduction = existingModifier != null ? existingModifier.getValue() : 0.0;
        double newReduction = currentReduction - (hearts * 2.0); // Each heart is 2 health points

        GrimoireOfLaw.LOGGER.info("Applying heart loss to {}: current reduction = {}, new reduction = {}", 
            player.getName().getString(), currentReduction, newReduction);

        // Add new modifier
        EntityAttributeModifier modifier = new EntityAttributeModifier(
            HEART_LOSS_UUID,
            "contract_heart_loss",
            newReduction,
            EntityAttributeModifier.Operation.ADDITION
        );
        maxHealthAttribute.addPersistentModifier(modifier);

        // Ensure player doesn't have more health than max
        if (player.getHealth() > maxHealthAttribute.getValue()) {
            player.setHealth((float) maxHealthAttribute.getValue());
        }

        GrimoireOfLaw.LOGGER.info("New max health for {}: {}", player.getName().getString(), maxHealthAttribute.getValue());
    }
}
