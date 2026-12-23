package work.lqdfxnet.passiveanimalfarm.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import work.lqdfxnet.passiveanimalfarm.block.entity.PassiveFarmBlockEntity;
import work.lqdfxnet.passiveanimalfarm.menu.PassiveFarmMenu;

import static work.lqdfxnet.passiveanimalfarm.PassiveAnimalFarm.id;

public class PassiveFarmScreen extends AbstractContainerScreen<PassiveFarmMenu> {

    private static final Identifier TEXTURE = id("textures/gui/passivefarm/passivefarm_gui.png");

    private static final int TEXT_COLOR = 0xFF404040;
    private static final int TOO_FEW_COLOR = 0xFFAA0000;

    /** Center of the area below the input slots. */
    private static final int STATUS_CENTER_X = 43;
    private static final int STATUS_Y = 38;
    private static final int LINE_HEIGHT = 12;
    private static final int LEFT_MARGIN = 8;

    public PassiveFarmScreen(PassiveFarmMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, TEXTURE, leftPos, topPos, 0.0F, 0.0F, imageWidth, imageHeight, 256, 256);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics) {
        super.extractLabels(graphics);

        int count = menu.getEntityCount();
        int min = menu.getMinEntityCount();
        String animals = count + "/" + menu.getMaxEntityCount() + " (min " + min + ")";
        extractStatusLine(graphics, animals, STATUS_Y, count < min ? TOO_FEW_COLOR : TEXT_COLOR);

        int secondsLeft = (PassiveFarmBlockEntity.MAIN_CYCLE_TICKS - menu.getProgress()) / 20;
        String countdown = String.format("%02d:%02d", secondsLeft / 60, secondsLeft % 60);
        extractStatusLine(graphics, countdown, STATUS_Y + LINE_HEIGHT, TEXT_COLOR);
    }

    private void extractStatusLine(GuiGraphicsExtractor graphics, String text, int y, int color) {
        int x = Math.max(LEFT_MARGIN, STATUS_CENTER_X - font.width(text) / 2);
        graphics.text(font, text, x, y, color, false);
    }
}
