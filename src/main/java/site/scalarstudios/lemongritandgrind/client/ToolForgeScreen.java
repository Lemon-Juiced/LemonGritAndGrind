package site.scalarstudios.lemongritandgrind.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import site.scalarstudios.lemongritandgrind.LemonGritAndGrind;
import site.scalarstudios.lemongritandgrind.menu.ToolForgeMenu;

/**
 * The Tool Forge's screen, drawn from textures/gui/tool_forge.png
 */
public class ToolForgeScreen extends AbstractContainerScreen<ToolForgeMenu> {
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(LemonGritAndGrind.MODID, "textures/gui/tool_forge.png");

    public ToolForgeScreen(ToolForgeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
    }
}
