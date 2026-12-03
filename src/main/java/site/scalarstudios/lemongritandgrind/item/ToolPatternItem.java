package site.scalarstudios.lemongritandgrind.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStackTemplate;
import site.scalarstudios.lemongritandgrind.tool.ToolType;

/**
 * A paper pattern for one kind of tool head. Crafting a head with it gives the pattern back, so it's only made once.
 */
public class ToolPatternItem extends Item {
    private final ToolType type;

    public ToolPatternItem(ToolType type, Properties properties) {
        super(properties);
        this.type = type;
    }

    public ToolType getType() {
        return this.type;
    }

    @Override
    public ItemStackTemplate getCraftingRemainder(ItemInstance instance) {
        return new ItemStackTemplate(this);
    }
}
