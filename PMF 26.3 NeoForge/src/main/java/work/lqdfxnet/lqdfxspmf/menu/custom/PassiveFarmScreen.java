package work.lqdfxnet.lqdfxspmf.menu.custom;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import work.lqdfxnet.lqdfxspmf.block.entity.custom.PassiveFarmBlockEntity;
import work.lqdfxnet.lqdfxspmf.lqdfxspmf;

public class PassiveFarmScreen extends AbstractContainerScreen<PassiveFarmMenu> {
    public static final Identifier GUI_TEXTURE =
            Identifier.fromNamespaceAndPath(lqdfxspmf.MODID, "textures/gui/passivefarm/passivefarm_gui.png");

    public PassiveFarmScreen(PassiveFarmMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        graphics.blit(RenderPipelines.GUI_TEXTURED, GUI_TEXTURE, x, y, 0, 0, imageWidth, imageHeight, 256, 256);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int xm, int ym) {
        super.extractLabels(graphics, xm, ym);

        // Entity Count Display
        int count = this.menu.getEntityCount();
        int min = this.menu.getMinEntityCount();
        int max = this.menu.getMaxEntityCount();

        Component entityDisp = Component.literal(count + "/" + max + " (min " + min + ")");
        int color = count < min ? 0xFFAA0000 : 0xFF404040; // red if under min, dark gray otherwise
        int tx = 43;    // center position of the area to display text
        int ty = 38;    // vertical position for first text line. +12 for next line of text

        // 8 is the edge of the GUI. Desired Center Position - half the width of the text to get start position of text
        int txCentered = Math.max(8, tx - (this.font.width(entityDisp) / 2));
        graphics.text(this.font, entityDisp, txCentered, ty, color, false);

        // Progress
        int progLeft = (PassiveFarmBlockEntity.MAIN_CYCLE_TICKS - this.menu.getProgress())/20;
        int progMin = progLeft / 60;
        int progSec = progLeft % 60;
        String progDisp = String.format("%02d:%02d", progMin, progSec);
        Component progBlock = Component.literal("Block:");
        int progCentered = Math.max(8, tx - (this.font.width(progDisp) / 2));
        graphics.text(this.font, progDisp, progCentered, ty + 12, 0xFF404040, false);

        // Egg Function Progress
        //Component progEggfunc = Component.literal("Egg Clean up:");

        //graphics.text(this.font, progEggfunc, 8, ty + 24, 0xFF404040, false);


        // Slot Item Empty Icons
        for (int i = 0; i < PassiveFarmBlockEntity.INPUT_SLOTS; i++) {
            Slot slot = this.menu.slots.get(i);
            if (slot.isActive()) {
                Identifier icon = slot.getNoItemIcon();
                if (icon != null) {
                    int slotX = 8 + 1;
                    int slotY = ((i + 1) * 16) + 1;
                    graphics.blitSprite(RenderPipelines.GUI_TEXTURED, icon, slotX, slotY, 16, 16);
                }
            }
        }

    }
}
