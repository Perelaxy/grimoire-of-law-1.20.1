package net.pozzums.grimoire_of_law.screen;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.pozzums.grimoire_of_law.item.ContractItem;
import org.jetbrains.annotations.Nullable;

public class ContractScreenHandler extends ScreenHandler {
    private final Inventory inventory;
    private final ItemStack contractStack;

    public ContractScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId, playerInventory, new SimpleInventory(1), ItemStack.EMPTY);
    }

    public ContractScreenHandler(int syncId, PlayerInventory playerInventory, Inventory inventory, ItemStack contractStack) {
        super(ModScreenHandlers.CONTRACT_SCREEN_HANDLER, syncId);
        this.inventory = inventory;
        this.contractStack = contractStack;
        checkSize(inventory, 1);
        inventory.onOpen(playerInventory.player);

        // Add a single slot for the contract item
        this.addSlot(new Slot(inventory, 0, 0, 0) {
            @Override
            public boolean canInsert(ItemStack stack) {
                return false;
            }
        });
    }

    public ItemStack getContractStack() {
        return contractStack;
    }

    public String getKiller() {
        return ContractItem.getKiller(contractStack);
    }

    public String getTarget() {
        return ContractItem.getTarget(contractStack);
    }

    public boolean isKillerSigned() {
        return ContractItem.isKillerSigned(contractStack);
    }

    public boolean isTargetSigned() {
        return ContractItem.isTargetSigned(contractStack);
    }

    public int getHeartLoss() {
        return ContractItem.getHeartLoss(contractStack);
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return true;
    }

    @Override
    public void onClosed(PlayerEntity player) {
        super.onClosed(player);
        this.inventory.onClose(player);
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slot) {
        return ItemStack.EMPTY;
    }

    public static class Factory implements NamedScreenHandlerFactory {
        private final ItemStack contractStack;

        public Factory(ItemStack contractStack) {
            this.contractStack = contractStack;
        }

        @Override
        public Text getDisplayName() {
            return Text.literal("Protection Contract");
        }

        @Nullable
        @Override
        public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
            SimpleInventory inventory = new SimpleInventory(1);
            inventory.setStack(0, contractStack);
            return new ContractScreenHandler(syncId, playerInventory, inventory, contractStack);
        }
    }
}
