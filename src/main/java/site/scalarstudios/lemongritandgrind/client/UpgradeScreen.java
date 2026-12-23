package site.scalarstudios.lemongritandgrind.client;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;
import site.scalarstudios.lemongritandgrind.item.HeadedToolItem;
import site.scalarstudios.lemongritandgrind.modifier.Modifiers;
import site.scalarstudios.lemongritandgrind.network.UpgradePayload;

import java.util.ArrayList;
import java.util.List;

/**
 * A tool's upgrade tree, opened with Shift + Right Click. Each modifier the tool can have is a row, bought one level at a
 * time; rows that clash share a bracket on the left, and only one of them can be bought into at once. Click to buy a
 * level, Right Click to refund one, Shift + Right Click to refund the whole branch. Every refund is in full.
 *
 * The screen reads the tool straight from the player's hand every frame, so it always shows what the server last sent.
 */
public class UpgradeScreen extends Screen {
    private static final Identifier BUTTON = Identifier.withDefaultNamespace("widget/button");
    private static final Identifier BUTTON_HIGHLIGHTED = Identifier.withDefaultNamespace("widget/button_highlighted");
    private static final Identifier BUTTON_DISABLED = Identifier.withDefaultNamespace("widget/button_disabled");

    private static final int PANEL_WIDTH = 236;
    private static final int ROWS_TOP = 32;
    private static final int ROW_HEIGHT = 14;
    private static final int ROW_INSET = 7;
    // Room on the left of each row for the bracket that joins the rows of a fork
    private static final int BRACKET_WIDTH = 8;
    private static final int VISIBLE_ROWS = 10;
    private static final int PANEL_HEIGHT = ROWS_TOP + VISIBLE_ROWS * ROW_HEIGHT + 20;
    private static final int PIP_WIDTH = 3;
    private static final int PIP_GAP = 1;
    // Beyond this many levels a row shows its level as text instead of pips
    private static final int MAX_PIPS = 10;

    // Panel colours, matching vanilla's container backgrounds
    private static final int PANEL_FILL = 0xFFC6C6C6;
    private static final int PANEL_LIGHT = 0xFFFFFFFF;
    private static final int PANEL_SHADOW = 0xFF555555;
    private static final int PANEL_OUTLINE = 0xFF000000;
    private static final int LABEL = 0xFF404040;
    private static final int GOOD = 0xFF207F20;
    private static final int BAD = 0xFFAA2020;
    private static final int TEXT_ON = 0xFFFFFFFF;
    private static final int TEXT_OFF = 0xFFA0A0A0;
    private static final int TEXT_MAXED = 0xFFFFD84A;
    private static final int PIP_BOUGHT = 0xFF55FF55;
    private static final int PIP_EMPTY = 0xFF3F3F3F;

    private final InteractionHand hand;
    private int firstRow;
    private int leftPos;
    private int topPos;

    /**
     * A row of the screen: one branch, and where it sits in its fork
     */
    private record Row(Modifiers.Branch branch, List<Modifiers.Branch> fork, int indexInFork) {
        boolean isFork() {
            return this.fork.size() > 1;
        }
    }

    public UpgradeScreen(InteractionHand hand) {
        super(Component.translatable("screen.lemongritandgrind.upgrades"));
        this.hand = hand;
    }

    @Override
    protected void init() {
        this.leftPos = (this.width - PANEL_WIDTH) / 2;
        this.topPos = (this.height - PANEL_HEIGHT) / 2;
    }

    private ItemStack tool() {
        return this.minecraft.player == null ? ItemStack.EMPTY : this.minecraft.player.getItemInHand(this.hand);
    }

    private List<Row> rows() {
        ItemStack tool = tool();
        if (!(tool.getItem() instanceof HeadedToolItem) || this.minecraft.level == null) {
            return List.of();
        }
        List<Row> rows = new ArrayList<>();
        for (List<Modifiers.Branch> fork : Modifiers.tree(tool, this.minecraft.level.registryAccess())) {
            for (int i = 0; i < fork.size(); i++) {
                rows.add(new Row(fork.get(i), fork, i));
            }
        }
        return rows;
    }

    private int availablePoints() {
        return this.minecraft.level == null ? 0 : Modifiers.availablePoints(tool(), this.minecraft.level.registryAccess());
    }

    /**
     * Closes the screen once the tool leaves the player's hand
     */
    @Override
    public void tick() {
        if (!(tool().getItem() instanceof HeadedToolItem)) {
            this.onClose();
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean isInGameUi() {
        return true;
    }

    /**
     * @return the index of the row under the mouse, or -1 if there isn't one
     */
    private int rowAt(double mouseX, double mouseY, int count) {
        int x = this.leftPos + ROW_INSET + BRACKET_WIDTH;
        int y = this.topPos + ROWS_TOP;
        if (mouseX < x || mouseX >= this.leftPos + PANEL_WIDTH - ROW_INSET || mouseY < y) {
            return -1;
        }
        int row = (int) ((mouseY - y) / ROW_HEIGHT);
        int index = this.firstRow + row;
        return row < VISIBLE_ROWS && index < count ? index : -1;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        int x = this.leftPos;
        int y = this.topPos;
        int w = PANEL_WIDTH;
        int h = PANEL_HEIGHT;
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();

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

        ItemStack tool = tool();
        graphics.item(tool, x + 8, y + 7);
        FormattedCharSequence name = this.font.split(tool.getHoverName(), w - 40).stream().findFirst().orElse(FormattedCharSequence.EMPTY);
        graphics.text(this.font, name, x + 28, y + 6, LABEL, false);
        int points = availablePoints();
        Component pointsLine = points < 0
                ? Component.translatable("screen.lemongritandgrind.upgrades.owes", HeadedToolItem.getProgress(tool).level(), -points)
                : Component.translatable("screen.lemongritandgrind.upgrades.points", HeadedToolItem.getProgress(tool).level(), points);
        graphics.text(this.font, pointsLine, x + 28, y + 17, points < 0 ? BAD : points > 0 ? GOOD : LABEL, false);

        List<Row> rows = rows();
        this.firstRow = Math.clamp(this.firstRow, 0, Math.max(0, rows.size() - VISIBLE_ROWS));
        if (rows.isEmpty()) {
            graphics.textWithWordWrap(this.font, Component.translatable("screen.lemongritandgrind.upgrades.none"), x + 8, y + ROWS_TOP + 2, w - 16, LABEL, false);
        }

        int hovered = rowAt(mouseX, mouseY, rows.size());
        int rowX = x + ROW_INSET + BRACKET_WIDTH;
        int rowWidth = w - 2 * ROW_INSET - BRACKET_WIDTH;
        for (int row = 0; row < VISIBLE_ROWS && this.firstRow + row < rows.size(); row++) {
            int index = this.firstRow + row;
            Row entry = rows.get(index);
            Modifiers.Branch branch = entry.branch();
            int rowY = y + ROWS_TOP + row * ROW_HEIGHT;

            if (entry.isFork()) {
                extractBracket(graphics, entry, rowY);
            }

            boolean locked = branch.lockedBy() != null;
            Identifier sprite = locked ? BUTTON_DISABLED : index == hovered ? BUTTON_HIGHLIGHTED : BUTTON;
            graphics.blitSprite(GuiPipeline.TEXTURED, sprite, rowX, rowY, rowWidth, ROW_HEIGHT);

            // Pips for the levels bought, or the level as text if there are too many to fit
            int pipsWidth = Math.min(branch.maxLevel(), MAX_PIPS) * (PIP_WIDTH + PIP_GAP);
            int pipsX = rowX + rowWidth - 5 - pipsWidth;
            if (branch.maxLevel() <= MAX_PIPS) {
                for (int level = 0; level < branch.maxLevel(); level++) {
                    int pipX = pipsX + level * (PIP_WIDTH + PIP_GAP);
                    graphics.fill(pipX, rowY + 4, pipX + PIP_WIDTH, rowY + 10, level < branch.level() ? PIP_BOUGHT : PIP_EMPTY);
                }
            } else {
                String levels = branch.level() + "/" + branch.maxLevel();
                graphics.text(this.font, levels, rowX + rowWidth - 5 - this.font.width(levels), rowY + 3, TEXT_ON, true);
            }

            // The cost of the next level, just left of the pips
            String cost = branch.isMaxed() ? "" : String.valueOf(branch.cost());
            int costX = pipsX - 4 - this.font.width(cost);
            int textColor = locked ? TEXT_OFF : branch.isMaxed() ? TEXT_MAXED : branch.level() > 0 ? TEXT_ON : TEXT_OFF;
            graphics.text(this.font, cost, costX, rowY + 3, !locked && branch.cost() <= points ? 0xFF7FFFFF : TEXT_OFF, true);

            Component label = branch.level() > 0 ? Enchantment.getFullname(branch.modifier(), branch.level()) : branch.modifier().value().description();
            FormattedCharSequence text = this.font.split(label, costX - rowX - 10).stream().findFirst().orElse(FormattedCharSequence.EMPTY);
            graphics.text(this.font, text, rowX + 5, rowY + 3, textColor, true);

            if (index == hovered) {
                graphics.requestCursor(locked ? CursorTypes.NOT_ALLOWED : CursorTypes.POINTING_HAND);
            }
        }

        graphics.text(this.font, Component.translatable("screen.lemongritandgrind.upgrades.controls"), x + 8, y + h - 14, LABEL, false);

        if (hovered >= 0) {
            extractRowTooltip(graphics, rows.get(hovered), points, mouseX, mouseY);
        }
    }

    /**
     * The bracket that joins the rows of a fork: a line down the left, with a tick into each row
     */
    private void extractBracket(GuiGraphicsExtractor graphics, Row entry, int rowY) {
        int lineX = this.leftPos + ROW_INSET + 2;
        int middle = rowY + ROW_HEIGHT / 2;
        boolean first = entry.indexInFork() == 0;
        boolean last = entry.indexInFork() == entry.fork().size() - 1;
        int top = first ? middle : rowY;
        int bottom = last ? middle : rowY + ROW_HEIGHT;
        boolean chosen = entry.fork().stream().anyMatch(branch -> branch.level() > 0);
        int color = chosen ? PANEL_SHADOW : 0xFF8B8B8B;
        graphics.verticalLine(lineX, top, bottom, color);
        graphics.horizontalLine(lineX, lineX + BRACKET_WIDTH - 3, middle, color);
    }

    private void extractRowTooltip(GuiGraphicsExtractor graphics, Row entry, int points, int mouseX, int mouseY) {
        Modifiers.Branch branch = entry.branch();
        List<FormattedCharSequence> lines = new ArrayList<>();
        lines.add(branch.modifier().value().description().copy().withStyle(ChatFormatting.WHITE).getVisualOrderText());
        lines.add(Component.translatable("screen.lemongritandgrind.upgrades.level", branch.level(), branch.maxLevel()).withStyle(ChatFormatting.GRAY).getVisualOrderText());

        Holder<Enchantment> lockedBy = branch.lockedBy();
        if (lockedBy != null) {
            lines.addAll(this.font.split(Component.translatable("screen.lemongritandgrind.upgrades.locked", lockedBy.value().description()).withStyle(ChatFormatting.RED), 200));
        } else if (branch.isMaxed()) {
            lines.add(Component.translatable("screen.lemongritandgrind.upgrades.maxed").withStyle(ChatFormatting.GOLD).getVisualOrderText());
        } else {
            Component next = Component.translatable("screen.lemongritandgrind.upgrades.next", Enchantment.getFullname(branch.modifier(), branch.level() + 1), branch.cost());
            lines.addAll(this.font.split(next.copy().withStyle(branch.cost() <= points ? ChatFormatting.GREEN : ChatFormatting.RED), 200));
        }

        // What choosing this branch would lock
        if (entry.isFork() && branch.level() == 0 && lockedBy == null) {
            List<Holder<Enchantment>> others = entry.fork().stream()
                    .map(Modifiers.Branch::modifier)
                    .filter(other -> !other.equals(branch.modifier()) && !Enchantment.areCompatible(other, branch.modifier()))
                    .toList();
            if (!others.isEmpty()) {
                Component names = ComponentUtils.formatList(others, other -> other.value().description());
                lines.addAll(this.font.split(Component.translatable("screen.lemongritandgrind.upgrades.would_lock", names).withStyle(ChatFormatting.DARK_GRAY), 200));
            }
        }
        if (branch.level() > 0) {
            lines.addAll(this.font.split(Component.translatable("screen.lemongritandgrind.upgrades.refund", branch.cost(), branch.level() * branch.cost()).withStyle(ChatFormatting.DARK_GRAY), 200));
        }
        graphics.setTooltipForNextFrame(lines, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        List<Row> rows = rows();
        int index = rowAt(event.x(), event.y(), rows.size());
        if (index >= 0) {
            ResourceKey<Enchantment> modifier = rows.get(index).branch().modifier().unwrapKey().orElse(null);
            UpgradePayload.@Nullable Action action = event.isLeftMouse() ? UpgradePayload.Action.BUY
                    : event.isRightMouse() ? (event.hasShiftDown() ? UpgradePayload.Action.REFUND_ALL : UpgradePayload.Action.REFUND)
                    : null;
            if (modifier != null && action != null) {
                ClientPacketDistributor.sendToServer(new UpgradePayload(this.hand, modifier, action));
            }
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (x >= this.leftPos && x < this.leftPos + PANEL_WIDTH && y >= this.topPos && y < this.topPos + PANEL_HEIGHT) {
            this.firstRow -= (int) Math.signum(scrollY);
            return true;
        }
        return super.mouseScrolled(x, y, scrollX, scrollY);
    }
}
