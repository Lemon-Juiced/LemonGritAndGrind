package site.scalarstudios.lemongritandgrind.menu;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import site.scalarstudios.lemongritandgrind.block.LemonGritAndGrindBlocks;
import site.scalarstudios.lemongritandgrind.item.HeadedToolItem;
import site.scalarstudios.lemongritandgrind.item.ToolHeadItem;
import site.scalarstudios.lemongritandgrind.modifier.Modifiers;

/**
 * The Tool Forge's menu: a tool and its next head go in, the tool with its new head comes out. The head must be for the
 * same kind of tool, be the next one up from the tool's current head, and the tool must have reached the head's level.
 * Anything left in the inputs goes back to the player when the screen is closed, like the Smithing Table. A tool in the
 * Tool Forge also lists its modifiers beside it, and clicking one switches it on or off
 */
public class ToolForgeMenu extends ItemCombinerMenu {
    public static final int TOOL_SLOT = 0;
    public static final int HEAD_SLOT = 1;
    public static final int RESULT_SLOT = 2;

    // Slot positions, matching textures/gui/tool_forge.png (the result sits in the middle of the big 24x24 slot)
    public static final int TOOL_X = 38;
    public static final int HEAD_X = 56;
    public static final int RESULT_X = 117;
    public static final int SLOT_Y = 35;

    /**
     * Client side constructor
     */
    public ToolForgeMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    /**
     * Server side constructor
     */
    public ToolForgeMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(LemonGritAndGrindMenuTypes.TOOL_FORGE.get(), containerId, inventory, access, ItemCombinerMenuSlotDefinition.create()
                .withSlot(TOOL_SLOT, TOOL_X, SLOT_Y, stack -> stack.getItem() instanceof HeadedToolItem)
                .withSlot(HEAD_SLOT, HEAD_X, SLOT_Y, stack -> stack.getItem() instanceof ToolHeadItem)
                .withResultSlot(RESULT_SLOT, RESULT_X, SLOT_Y)
                .build());
    }

    @Override
    protected boolean isValidBlock(BlockState state) {
        return state.is(LemonGritAndGrindBlocks.TOOL_FORGE.get());
    }

    @Override
    public void createResult() {
        this.resultSlots.setItem(0, swapHead(this.inputSlots.getItem(TOOL_SLOT), this.inputSlots.getItem(HEAD_SLOT)));
    }

    /**
     * Gets what a tool and a head make at the Tool Forge
     *
     * @param tool the tool
     * @param head the head to put on it
     * @return the tool with its new head, or empty if the head doesn't fit or the tool isn't ready for it
     */
    public static ItemStack swapHead(ItemStack tool, ItemStack head) {
        if (tool.getItem() instanceof HeadedToolItem toolItem
                && head.getItem() instanceof ToolHeadItem headItem
                && headItem.getType() == toolItem.getType()
                && headItem.getHead() == toolItem.getHead().next()
                && HeadedToolItem.getProgress(tool).level() >= headItem.getHead().requiredLevel()) {
            return toolItem.withHead(tool, headItem.getHead());
        }
        return ItemStack.EMPTY;
    }

    /**
     * The screen's modifier buttons: switches the tool's modifier at that place in Modifiers.entries on or off
     */
    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        ItemStack tool = this.inputSlots.getItem(TOOL_SLOT);
        if (!(tool.getItem() instanceof HeadedToolItem) || !Modifiers.toggle(tool, buttonId)) {
            return false;
        }
        this.inputSlots.setItem(TOOL_SLOT, tool);
        this.access.execute((level, pos) -> level.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.6F, 1.4F));
        return true;
    }

    @Override
    protected void onTake(Player player, ItemStack carried) {
        carried.onCraftedBy(player, carried.getCount());
        shrinkInput(TOOL_SLOT);
        shrinkInput(HEAD_SLOT);
        this.access.execute((level, pos) -> level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.0F));
    }

    private void shrinkInput(int slot) {
        ItemStack stack = this.inputSlots.getItem(slot);
        if (!stack.isEmpty()) {
            stack.shrink(1);
            this.inputSlots.setItem(slot, stack);
        }
    }

    @Override
    protected boolean canMoveIntoInputSlots(ItemStack stack) {
        return stack.getItem() instanceof HeadedToolItem || stack.getItem() instanceof ToolHeadItem;
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack carried, Slot target) {
        return target.container != this.resultSlots && super.canTakeItemForPickAll(carried, target);
    }
}
