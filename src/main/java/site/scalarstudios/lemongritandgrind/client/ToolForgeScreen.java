package site.scalarstudios.lemongritandgrind.client;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import site.scalarstudios.lemongritandgrind.LemonGritAndGrind;
import site.scalarstudios.lemongritandgrind.item.HeadedToolItem;
import site.scalarstudios.lemongritandgrind.menu.ToolForgeMenu;
import site.scalarstudios.lemongritandgrind.modifier.Modifiers;

import java.util.ArrayList;
import java.util.List;

/**
 * The Tool Forge's screen, drawn from textures/gui/tool_forge.png, with a panel to its right listing the modifiers of
 * the tool in the forge. Clicking a modifier switches it on or off.
 */
public class ToolForgeScreen extends AbstractContainerScreen<ToolForgeMenu> {
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(LemonGritAndGrind.MODID, "textures/gui/tool_forge.png");
    private static final Identifier BUTTON = Identifier.withDefaultNamespace("widget/button");
    private static final Identifier BUTTON_HIGHLIGHTED = Identifier.withDefaultNamespace("widget/button_highlighted");
    private static final Identifier BUTTON_DISABLED = Identifier.withDefaultNamespace("widget/button_disabled");

    // The modifier panel, drawn in the vanilla panel style beside the forge
    private static final int FORGE_WIDTH = 176;
    private static final int FORGE_HEIGHT = 166;
    private static final int PANEL_GAP = 2;
    private static final int PANEL_WIDTH = 124;
    private static final int ROWS_TOP = 18;
    private static final int ROW_HEIGHT = 14;
    private static final int ROW_INSET = 5;
    private static final int VISIBLE_ROWS = 10;

    // Panel colours, matching vanilla's container backgrounds
    private static final int PANEL_FILL = 0xFFC6C6C6;
    private static final int PANEL_LIGHT = 0xFFFFFFFF;
    private static final int PANEL_SHADOW = 0xFF555555;
    private static final int PANEL_OUTLINE = 0xFF000000;
    private static final int LABEL = 0xFF404040;
    private static final int ON_TEXT = 0xFFFFFFFF;
    private static final int OFF_TEXT = 0xFFA0A0A0;
    private static final int ON_LIGHT = 0xFF55FF55;
    private static final int OFF_LIGHT = 0xFF3F3F3F;

    private int firstRow;

    public ToolForgeScreen(ToolForgeMenu menu, Inventory inventory, Component title) {
        // The panel counts as part of the screen, so the forge and panel are centred together and mods that place
        // things around the screen, such as JEI's item list, keep clear of the panel too
        super(menu, inventory, title, FORGE_WIDTH + PANEL_GAP + PANEL_WIDTH, FORGE_HEIGHT);
    }

    private int panelX() {
        return this.leftPos + FORGE_WIDTH + PANEL_GAP;
    }

    private ItemStack tool() {
        return this.menu.getSlot(ToolForgeMenu.TOOL_SLOT).getItem();
    }

    private List<Modifiers.Entry> entries() {
        ItemStack tool = tool();
        return tool.getItem() instanceof HeadedToolItem ? Modifiers.entries(tool) : List.of();
    }

    /**
     * @return the index of the modifier row under the mouse, or -1 if there isn't one
     */
    private int rowAt(double mouseX, double mouseY, int count) {
        int x = panelX() + ROW_INSET;
        int y = this.topPos + ROWS_TOP;
        if (mouseX < x || mouseX >= x + PANEL_WIDTH - 2 * ROW_INSET || mouseY < y) {
            return -1;
        }
        int row = (int) ((mouseY - y) / ROW_HEIGHT);
        int index = this.firstRow + row;
        return row < VISIBLE_ROWS && index < count ? index : -1;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, FORGE_WIDTH, FORGE_HEIGHT, 256, 256);
        extractPanel(graphics, graphics.mouseX(), graphics.mouseY());
    }

    private void extractPanel(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int x = panelX();
        int y = this.topPos;
        int w = PANEL_WIDTH;
        int h = this.imageHeight;

        // A vanilla style panel: black outline with cut corners, white top-left bevel, grey bottom-right shadow
        graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, PANEL_FILL);
        graphics.horizontalLine(x + 2, x + w - 3, y, PANEL_OUTLINE);
        graphics.horizontalLine(x + 2, x + w - 3, y + h - 1, PANEL_OUTLINE);
        graphics.verticalLine(x, y + 2, y + h - 3, PANEL_OUTLINE);
        graphics.verticalLine(x + w - 1, y + 2, y + h - 3, PANEL_OUTLINE);
        graphics.fill(x + 1, y + 1, x + 2, y + 2, PANEL_OUTLINE);
        graphics.fill(x + w - 2, y + 1, x + w - 1, y + 2, PANEL_OUTLINE);
        graphics.fill(x + 1, y + h - 2, x + 2, y + h - 1, PANEL_OUTLINE);
        graphics.fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, PANEL_OUTLINE);
        graphics.fill(x + 2, y + 1, x + w - 3, y + 3, PANEL_LIGHT);
        graphics.fill(x + 1, y + 2, x + 3, y + h - 3, PANEL_LIGHT);
        graphics.fill(x + 3, y + h - 3, x + w - 2, y + h - 1, PANEL_SHADOW);
        graphics.fill(x + w - 3, y + 3, x + w - 1, y + h - 2, PANEL_SHADOW);

        graphics.text(this.font, Component.translatable("container.lemongritandgrind.tool_forge.modifiers"), x + 8, y + 6, LABEL, false);

        List<Modifiers.Entry> entries = entries();
        this.firstRow = Math.clamp(this.firstRow, 0, Math.max(0, entries.size() - VISIBLE_ROWS));
        if (entries.isEmpty()) {
            Component hint = Component.translatable(tool().isEmpty() ? "container.lemongritandgrind.tool_forge.no_tool" : "container.lemongritandgrind.tool_forge.no_modifiers");
            graphics.textWithWordWrap(this.font, hint, x + 8, y + ROWS_TOP + 2, w - 16, LABEL, false);
            return;
        }

        int hovered = rowAt(mouseX, mouseY, entries.size());
        int rowWidth = w - 2 * ROW_INSET;
        for (int row = 0; row < VISIBLE_ROWS && this.firstRow + row < entries.size(); row++) {
            int index = this.firstRow + row;
            Modifiers.Entry entry = entries.get(index);
            int rowX = x + ROW_INSET;
            int rowY = y + ROWS_TOP + row * ROW_HEIGHT;
            boolean blocked = !entry.on() && Modifiers.clash(tool(), entry.modifier()) != null;

            Identifier sprite = blocked ? BUTTON_DISABLED : index == hovered ? BUTTON_HIGHLIGHTED : BUTTON;
            graphics.blitSprite(GuiPipeline.TEXTURED, sprite, rowX, rowY, rowWidth, ROW_HEIGHT);

            // A light on the left shows whether the modifier is on
            graphics.fill(rowX + 4, rowY + 5, rowX + 8, rowY + 9, entry.on() ? ON_LIGHT : OFF_LIGHT);

            Component name = Enchantment.getFullname(entry.modifier(), entry.level());
            FormattedCharSequence text = this.font.split(name, rowWidth - 16).stream().findFirst().orElse(FormattedCharSequence.EMPTY);
            graphics.text(this.font, text, rowX + 11, rowY + 3, entry.on() ? ON_TEXT : OFF_TEXT, true);

            if (index == hovered) {
                graphics.requestCursor(blocked ? CursorTypes.NOT_ALLOWED : CursorTypes.POINTING_HAND);
            }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        extractModifierTooltip(graphics, graphics.mouseX(), graphics.mouseY());
    }

    private void extractModifierTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        List<Modifiers.Entry> entries = entries();
        int index = rowAt(mouseX, mouseY, entries.size());
        if (index < 0) {
            return;
        }
        Modifiers.Entry entry = entries.get(index);
        Component hint;
        if (entry.on()) {
            hint = Component.translatable("container.lemongritandgrind.tool_forge.switch_off");
        } else {
            Holder<Enchantment> clash = Modifiers.clash(tool(), entry.modifier());
            hint = clash == null
                    ? Component.translatable("container.lemongritandgrind.tool_forge.switch_on")
                    : Component.translatable("container.lemongritandgrind.tool_forge.clashes", clash.value().description());
        }
        List<FormattedCharSequence> lines = new ArrayList<>();
        lines.add(Enchantment.getFullname(entry.modifier(), entry.level()).getVisualOrderText());
        lines.addAll(this.font.split(hint.copy().withStyle(ChatFormatting.GRAY), 180));

        // What this modifier keeps the tool from rolling, or from switching back on
        if (entry.on() && this.minecraft.level != null) {
            List<Holder<Enchantment>> blocked = Modifiers.blocks(tool(), entry.modifier(), this.minecraft.level.registryAccess());
            if (!blocked.isEmpty()) {
                Component names = ComponentUtils.formatList(blocked, modifier -> modifier.value().description());
                lines.addAll(this.font.split(Component.translatable("container.lemongritandgrind.tool_forge.blocks", names).withStyle(ChatFormatting.RED), 180));
            }
        }
        graphics.setTooltipForNextFrame(lines, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        List<Modifiers.Entry> entries = entries();
        int index = rowAt(event.x(), event.y(), entries.size());
        if (index >= 0) {
            Modifiers.Entry entry = entries.get(index);
            if (entry.on() || Modifiers.clash(tool(), entry.modifier()) == null) {
                this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, index);
            }
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (x >= panelX() && x < panelX() + PANEL_WIDTH && y >= this.topPos && y < this.topPos + this.imageHeight) {
            this.firstRow -= (int) Math.signum(scrollY);
            return true;
        }
        return super.mouseScrolled(x, y, scrollX, scrollY);
    }
}
