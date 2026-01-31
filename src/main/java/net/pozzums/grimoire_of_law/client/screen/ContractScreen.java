package net.pozzums.grimoire_of_law.client.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.pozzums.grimoire_of_law.GrimoireOfLaw;
import net.pozzums.grimoire_of_law.screen.ContractScreenHandler;

public class ContractScreen extends HandledScreen<ContractScreenHandler> {
    private static final Identifier TEXTURE = new Identifier(GrimoireOfLaw.MOD_ID, "textures/gui/contract.png");

    public ContractScreen(ContractScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundHeight = 222;
        this.playerInventoryTitleY = this.backgroundHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        titleX = (backgroundWidth - textRenderer.getWidth(title)) / 2;
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        // Draw simple background
        int x = (width - backgroundWidth) / 2;
        int y = (height - backgroundHeight) / 2;
        
        // Draw background rectangle
        context.fill(x, y, x + backgroundWidth, y + backgroundHeight, 0xFF2D2D2D);
        context.fill(x + 2, y + 2, x + backgroundWidth - 2, y + backgroundHeight - 2, 0xFF1A1A1A);
        
        // Draw title background
        context.fill(x + 5, y + 5, x + backgroundWidth - 5, y + 25, 0xFF3D3D3D);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        
        int x = (width - backgroundWidth) / 2;
        int y = (height - backgroundHeight) / 2;
        
        String killer = handler.getKiller();
        String target = handler.getTarget();
        int heartLoss = handler.getHeartLoss();
        boolean killerSigned = handler.isKillerSigned();
        boolean targetSigned = handler.isTargetSigned();
        boolean fullySigned = killerSigned && targetSigned;
        
        // Draw contract details
        int lineY = y + 35;
        int lineHeight = 12;
        
        // Draw decorative line
        drawCenteredText(context, "═══════════════════════════════", x + backgroundWidth / 2, lineY, 0xFFAA00);
        lineY += lineHeight + 5;
        
        // Contract type
        drawCenteredText(context, "PROTECTION CONTRACT", x + backgroundWidth / 2, lineY, 0xFFD700);
        lineY += lineHeight + 5;
        
        drawCenteredText(context, "═══════════════════════════════", x + backgroundWidth / 2, lineY, 0xFFAA00);
        lineY += lineHeight + 8;
        
        // Killer information
        drawLeftText(context, "Killer:", x + 15, lineY, 0xFFAA00);
        String killerStatus = killerSigned ? " ✓" : " ✗";
        int killerColor = killerSigned ? 0x00FF00 : 0xFF0000;
        drawLeftText(context, killer, x + 70, lineY, 0xFF5555);
        drawLeftText(context, killerStatus, x + 70 + textRenderer.getWidth(killer) + 5, lineY, killerColor);
        lineY += lineHeight + 3;
        
        // Target information
        drawLeftText(context, "Target:", x + 15, lineY, 0xFFAA00);
        String targetStatus = targetSigned ? " ✓" : " ✗";
        int targetColor = targetSigned ? 0x00FF00 : 0xFF0000;
        drawLeftText(context, target, x + 70, lineY, 0x55FF55);
        drawLeftText(context, targetStatus, x + 70 + textRenderer.getWidth(target) + 5, lineY, targetColor);
        lineY += lineHeight + 8;
        
        // Penalty
        drawCenteredText(context, "═══════════════════════════════", x + backgroundWidth / 2, lineY, 0xFFAA00);
        lineY += lineHeight + 5;
        
        drawLeftText(context, "Penalty for violation:", x + 15, lineY, 0xFFAA00);
        lineY += lineHeight + 3;
        drawCenteredText(context, "-" + heartLoss + " HEARTS (PERMANENT)", x + backgroundWidth / 2, lineY, 0xFF0000);
        lineY += lineHeight + 5;
        
        drawCenteredText(context, "═══════════════════════════════", x + backgroundWidth / 2, lineY, 0xFFAA00);
        lineY += lineHeight + 8;
        
        // Status
        drawLeftText(context, "Status:", x + 15, lineY, 0xFFAA00);
        if (fullySigned) {
            drawLeftText(context, "ACTIVE", x + 70, lineY, 0x00FF00);
            lineY += lineHeight + 3;
            drawCenteredText(context, "This contract is fully signed and enforced!", x + backgroundWidth / 2, lineY, 0x55FF55);
        } else {
            drawLeftText(context, "PENDING", x + 70, lineY, 0xFFAA00);
            lineY += lineHeight + 3;
            if (!killerSigned) {
                drawCenteredText(context, "Waiting for killer to sign...", x + backgroundWidth / 2, lineY, 0xAAAAAA);
                lineY += lineHeight;
            }
            if (!targetSigned) {
                drawCenteredText(context, "Waiting for target to sign...", x + backgroundWidth / 2, lineY, 0xAAAAAA);
                lineY += lineHeight;
            }
        }
        
        lineY += 8;
        drawCenteredText(context, "═══════════════════════════════", x + backgroundWidth / 2, lineY, 0xFFAA00);
        lineY += lineHeight + 5;
        
        // Instructions
        drawCenteredText(context, "Use /contract sign to sign this contract", x + backgroundWidth / 2, lineY, 0x888888);
        
        drawMouseoverTooltip(context, mouseX, mouseY);
    }

    private void drawCenteredText(DrawContext context, String text, int centerX, int y, int color) {
        int textWidth = textRenderer.getWidth(text);
        context.drawText(textRenderer, text, centerX - textWidth / 2, y, color, false);
    }

    private void drawLeftText(DrawContext context, String text, int x, int y, int color) {
        context.drawText(textRenderer, text, x, y, color, false);
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
        // Don't draw the default title - we draw it in render()
    }
}
