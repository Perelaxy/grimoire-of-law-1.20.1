package net.pozzums.grimoire_of_law.item;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import net.pozzums.grimoire_of_law.screen.ContractScreenHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ContractItem extends Item {
    public ContractItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        
        if (!world.isClient && user instanceof ServerPlayerEntity serverPlayer) {
            // Open the contract screen
            serverPlayer.openHandledScreen(new ContractScreenHandler.Factory(stack));
        }
        
        return TypedActionResult.success(stack, world.isClient());
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        String killer = getKiller(stack);
        String target = getTarget(stack);
        int heartLoss = getHeartLoss(stack);
        boolean killerSigned = isKillerSigned(stack);
        boolean targetSigned = isTargetSigned(stack);
        boolean fullySigned = isFullySigned(stack);

        if (killer.isEmpty() || target.isEmpty()) {
            tooltip.add(Text.literal("Incomplete Contract").formatted(Formatting.GRAY, Formatting.ITALIC));
            return;
        }

        tooltip.add(Text.literal("═══════════════════════").formatted(Formatting.GOLD));
        
        // Killer info
        tooltip.add(Text.literal("Killer: ").formatted(Formatting.YELLOW)
            .append(Text.literal(killer).formatted(Formatting.RED))
            .append(Text.literal(killerSigned ? " ✓" : " ✗").formatted(killerSigned ? Formatting.GREEN : Formatting.RED))
        );

        // Target info
        tooltip.add(Text.literal("Target: ").formatted(Formatting.YELLOW)
            .append(Text.literal(target).formatted(Formatting.GREEN))
            .append(Text.literal(targetSigned ? " ✓" : " ✗").formatted(targetSigned ? Formatting.GREEN : Formatting.RED))
        );

        // Penalty
        tooltip.add(Text.literal("Penalty: ").formatted(Formatting.YELLOW)
            .append(Text.literal(heartLoss + " hearts").formatted(Formatting.RED, Formatting.BOLD))
        );

        tooltip.add(Text.literal("═══════════════════════").formatted(Formatting.GOLD));

        // Status
        if (fullySigned) {
            tooltip.add(Text.literal("Status: ").formatted(Formatting.YELLOW)
                .append(Text.literal("ACTIVE").formatted(Formatting.GREEN, Formatting.BOLD))
            );
            tooltip.add(Text.literal("The contract is enforced!").formatted(Formatting.GRAY, Formatting.ITALIC));
        } else {
            tooltip.add(Text.literal("Status: ").formatted(Formatting.YELLOW)
                .append(Text.literal("PENDING").formatted(Formatting.RED, Formatting.BOLD))
            );
            if (!killerSigned) {
                tooltip.add(Text.literal("→ Waiting for killer to sign").formatted(Formatting.GRAY, Formatting.ITALIC));
            }
            if (!targetSigned) {
                tooltip.add(Text.literal("→ Waiting for target to sign").formatted(Formatting.GRAY, Formatting.ITALIC));
            }
        }

        tooltip.add(Text.literal(""));
        tooltip.add(Text.literal("Right-click to view").formatted(Formatting.DARK_GRAY, Formatting.ITALIC));
        tooltip.add(Text.literal("Use /contract sign to sign").formatted(Formatting.DARK_GRAY, Formatting.ITALIC));
    }

    public static void setKiller(ItemStack stack, String killerName) {
        NbtCompound nbt = stack.getOrCreateNbt();
        nbt.putString("Killer", killerName);
    }

    public static String getKiller(ItemStack stack) {
        NbtCompound nbt = stack.getNbt();
        return nbt != null && nbt.contains("Killer") ? nbt.getString("Killer") : "";
    }

    public static void setTarget(ItemStack stack, String targetName) {
        NbtCompound nbt = stack.getOrCreateNbt();
        nbt.putString("Target", targetName);
    }

    public static String getTarget(ItemStack stack) {
        NbtCompound nbt = stack.getNbt();
        return nbt != null && nbt.contains("Target") ? nbt.getString("Target") : "";
    }

    public static void setKillerSigned(ItemStack stack, boolean signed) {
        NbtCompound nbt = stack.getOrCreateNbt();
        nbt.putBoolean("KillerSigned", signed);
    }

    public static boolean isKillerSigned(ItemStack stack) {
        NbtCompound nbt = stack.getNbt();
        return nbt != null && nbt.getBoolean("KillerSigned");
    }

    public static void setTargetSigned(ItemStack stack, boolean signed) {
        NbtCompound nbt = stack.getOrCreateNbt();
        nbt.putBoolean("TargetSigned", signed);
    }

    public static boolean isTargetSigned(ItemStack stack) {
        NbtCompound nbt = stack.getNbt();
        return nbt != null && nbt.getBoolean("TargetSigned");
    }

    public static boolean isFullySigned(ItemStack stack) {
        return isKillerSigned(stack) && isTargetSigned(stack);
    }

    public static void setHeartLoss(ItemStack stack, int hearts) {
        NbtCompound nbt = stack.getOrCreateNbt();
        nbt.putInt("HeartLoss", hearts);
    }

    public static int getHeartLoss(ItemStack stack) {
        NbtCompound nbt = stack.getNbt();
        return nbt != null && nbt.contains("HeartLoss") ? nbt.getInt("HeartLoss") : 2;
    }

    @Override
    public Text getName(ItemStack stack) {
        String killer = getKiller(stack);
        String target = getTarget(stack);
        
        if (!killer.isEmpty() && !target.isEmpty()) {
            boolean fullySigned = isFullySigned(stack);
            String status = fullySigned ? "⚡ ACTIVE" : "⚠ PENDING";
            Formatting color = fullySigned ? Formatting.GREEN : Formatting.YELLOW;
            
            return Text.literal(status + " ").formatted(color, Formatting.BOLD)
                .append(Text.literal("Protection Contract").formatted(Formatting.GOLD));
        }
        return super.getName(stack);
    }

    @Override
    public boolean hasGlint(ItemStack stack) {
        // Fully signed contracts have an enchantment glint
        return isFullySigned(stack);
    }
}
