package net.pozzums.grimoire_of_law.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.pozzums.grimoire_of_law.item.ContractItem;
import net.pozzums.grimoire_of_law.item.ModItems;

public class ContractCommand {
    
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher, CommandRegistryAccess registryAccess, CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(CommandManager.literal("contract")
            .requires(source -> source.hasPermissionLevel(2))
            .then(CommandManager.literal("create")
                .then(CommandManager.argument("killer", EntityArgumentType.player())
                    .then(CommandManager.argument("target", EntityArgumentType.player())
                        .then(CommandManager.argument("heartLoss", IntegerArgumentType.integer(1, 10))
                            .executes(ContractCommand::createContract)
                        )
                        .executes(ctx -> createContractWithDefault(ctx, 2))
                    )
                )
            )
            .then(CommandManager.literal("sign")
                .executes(ContractCommand::signContract)
            )
            .then(CommandManager.literal("forcesign")
                .requires(source -> source.hasPermissionLevel(2))
                .executes(ContractCommand::forceSignContract)
            )
        );
    }

    private static int createContractWithDefault(CommandContext<ServerCommandSource> context, int defaultHeartLoss) {
        try {
            ServerPlayerEntity executor = context.getSource().getPlayerOrThrow();
            ServerPlayerEntity killer = EntityArgumentType.getPlayer(context, "killer");
            ServerPlayerEntity target = EntityArgumentType.getPlayer(context, "target");

            ItemStack contract = new ItemStack(ModItems.CONTRACT_ITEM);
            ContractItem.setKiller(contract, killer.getName().getString());
            ContractItem.setTarget(contract, target.getName().getString());
            ContractItem.setHeartLoss(contract, defaultHeartLoss);

            if (!executor.giveItemStack(contract)) {
                executor.dropStack(contract);
            }

            executor.sendMessage(
                Text.literal("Created protection contract: ")
                    .append(Text.literal(target.getName().getString()).formatted(Formatting.GREEN))
                    .append(Text.literal(" is protected from "))
                    .append(Text.literal(killer.getName().getString()).formatted(Formatting.RED))
                    .append(Text.literal(". Penalty: " + defaultHeartLoss + " hearts")),
                false
            );

            // Also notify the killer and target
            killer.sendMessage(
                Text.literal("A protection contract has been created! You must not kill ")
                    .append(Text.literal(target.getName().getString()).formatted(Formatting.GREEN))
                    .append(Text.literal(" or you will lose " + defaultHeartLoss + " hearts!"))
                    .formatted(Formatting.YELLOW),
                false
            );

            target.sendMessage(
                Text.literal("A protection contract has been created to protect you from ")
                    .append(Text.literal(killer.getName().getString()).formatted(Formatting.RED))
                    .formatted(Formatting.GREEN),
                false
            );

            return 1;
        } catch (Exception e) {
            context.getSource().sendError(Text.literal("Failed to create contract: " + e.getMessage()));
            return 0;
        }
    }

    private static int createContract(CommandContext<ServerCommandSource> context) {
        int heartLoss = IntegerArgumentType.getInteger(context, "heartLoss");
        return createContractWithDefault(context, heartLoss);
    }

    private static int signContract(CommandContext<ServerCommandSource> context) {
        try {
            ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
            ItemStack heldItem = player.getMainHandStack();

            if (!(heldItem.getItem() instanceof ContractItem)) {
                player.sendMessage(Text.literal("You must be holding a contract to sign it!").formatted(Formatting.RED), false);
                return 0;
            }

            String killer = ContractItem.getKiller(heldItem);
            String target = ContractItem.getTarget(heldItem);
            String playerName = player.getName().getString();

            if (killer.isEmpty() || target.isEmpty()) {
                player.sendMessage(Text.literal("This contract is incomplete!").formatted(Formatting.RED), false);
                return 0;
            }

            if (playerName.equals(killer)) {
                if (ContractItem.isKillerSigned(heldItem)) {
                    player.sendMessage(Text.literal("You have already signed this contract!").formatted(Formatting.YELLOW), false);
                    return 0;
                }
                ContractItem.setKillerSigned(heldItem, true);
                player.sendMessage(
                    Text.literal("You signed the contract as the KILLER! ")
                        .append(Text.literal("You agree not to kill " + target + " or lose hearts."))
                        .formatted(Formatting.GOLD), 
                    false
                );
            } else if (playerName.equals(target)) {
                if (ContractItem.isTargetSigned(heldItem)) {
                    player.sendMessage(Text.literal("You have already signed this contract!").formatted(Formatting.YELLOW), false);
                    return 0;
                }
                ContractItem.setTargetSigned(heldItem, true);
                player.sendMessage(
                    Text.literal("You signed the contract as the TARGET! ")
                        .append(Text.literal("You are now protected from " + killer + "."))
                        .formatted(Formatting.GREEN), 
                    false
                );
            } else {
                player.sendMessage(Text.literal("You are not part of this contract!").formatted(Formatting.RED), false);
                return 0;
            }

            // Check if fully signed
            if (ContractItem.isFullySigned(heldItem)) {
                player.sendMessage(
                    Text.literal("═══════════════════════════════════").formatted(Formatting.GOLD, Formatting.BOLD),
                    false
                );
                player.sendMessage(
                    Text.literal("THE CONTRACT IS NOW ACTIVE!").formatted(Formatting.GOLD, Formatting.BOLD),
                    false
                );
                player.sendMessage(
                    Text.literal("Protection: ").formatted(Formatting.GREEN)
                        .append(Text.literal(target).formatted(Formatting.GREEN, Formatting.BOLD)),
                    false
                );
                player.sendMessage(
                    Text.literal("From: ").formatted(Formatting.RED)
                        .append(Text.literal(killer).formatted(Formatting.RED, Formatting.BOLD)),
                    false
                );
                player.sendMessage(
                    Text.literal("Penalty: ").formatted(Formatting.YELLOW)
                        .append(Text.literal(ContractItem.getHeartLoss(heldItem) + " hearts").formatted(Formatting.YELLOW, Formatting.BOLD)),
                    false
                );
                player.sendMessage(
                    Text.literal("═══════════════════════════════════").formatted(Formatting.GOLD, Formatting.BOLD),
                    false
                );

                // Notify other party
                ServerPlayerEntity otherParty = null;
                if (playerName.equals(killer)) {
                    otherParty = player.getServer().getPlayerManager().getPlayer(target);
                } else {
                    otherParty = player.getServer().getPlayerManager().getPlayer(killer);
                }

                if (otherParty != null) {
                    otherParty.sendMessage(
                        Text.literal("The protection contract is now FULLY SIGNED and ACTIVE!")
                            .formatted(Formatting.GOLD, Formatting.BOLD),
                        false
                    );
                }
            } else {
                player.sendMessage(
                    Text.literal("Waiting for the other party to sign...").formatted(Formatting.YELLOW),
                    false
                );
            }

            return 1;
        } catch (Exception e) {
            context.getSource().sendError(Text.literal("Failed to sign contract: " + e.getMessage()));
            return 0;
        }
    }

    private static int forceSignContract(CommandContext<ServerCommandSource> context) {
        try {
            ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
            ItemStack heldItem = player.getMainHandStack();

            if (!(heldItem.getItem() instanceof ContractItem)) {
                player.sendMessage(Text.literal("You must be holding a contract!").formatted(Formatting.RED), false);
                return 0;
            }

            ContractItem.setKillerSigned(heldItem, true);
            ContractItem.setTargetSigned(heldItem, true);

            player.sendMessage(
                Text.literal("Contract forcefully signed! The contract is now ACTIVE!")
                    .formatted(Formatting.GOLD, Formatting.BOLD),
                false
            );

            return 1;
        } catch (Exception e) {
            context.getSource().sendError(Text.literal("Failed to force sign contract: " + e.getMessage()));
            return 0;
        }
    }
}
