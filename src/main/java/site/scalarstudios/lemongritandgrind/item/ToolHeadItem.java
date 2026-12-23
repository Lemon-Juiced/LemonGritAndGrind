package site.scalarstudios.lemongritandgrind.item;

import net.minecraft.world.item.Item;
import site.scalarstudios.lemongritandgrind.tool.ToolHead;
import site.scalarstudios.lemongritandgrind.tool.ToolType;

/**
 * A head for one kind of tool (such as a Copper Pickaxe Head), put on that tool at the Smithing Table
 */
public class ToolHeadItem extends Item {
    private final ToolType type;
    private final ToolHead head;

    public ToolHeadItem(ToolType type, ToolHead head, Properties properties) {
        super(properties);
        this.type = type;
        this.head = head;
    }

    public ToolType getType() {
        return this.type;
    }

    public ToolHead getHead() {
        return this.head;
    }
}
