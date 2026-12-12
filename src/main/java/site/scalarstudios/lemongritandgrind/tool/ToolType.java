package site.scalarstudios.lemongritandgrind.tool;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

/**
 * The kinds of tool that carry a head. The baselines are added to the head's damage bonus the same way vanilla tools
 * add them to their material's, so a tool of a given head hits about as hard as the vanilla tool of that tier.
 */
public enum ToolType {
    PICKAXE("pickaxe", 1.0F, -2.8F),
    AXE("axe", 5.0F, -3.0F),
    SHOVEL("shovel", 1.5F, -3.0F),
    HOE("hoe", 0.0F, -1.0F),
    SWORD("sword", 3.0F, -2.4F),
    SPEAR("spear", 0.0F, 0.0F),
    // A two-handed sword: harder, slower hits than the sword's, for about the same damage over time
    CLAYMORE("claymore", 5.0F, -2.8F);

    private final String name;
    private final float attackDamageBaseline;
    private final float attackSpeedBaseline;

    ToolType(String name, float attackDamageBaseline, float attackSpeedBaseline) {
        this.name = name;
        this.attackDamageBaseline = attackDamageBaseline;
        this.attackSpeedBaseline = attackSpeedBaseline;
    }

    public String getName() {
        return this.name;
    }

    /**
     * @return whether the tool earns experience from breaking blocks and its right-click action: every tool but the
     * sword, spear and claymore
     */
    public boolean earnsFromBlocks() {
        return this != SWORD && this != SPEAR && this != CLAYMORE;
    }

    /**
     * @return whether the tool earns experience from hitting mobs: the sword, spear and claymore, and the axe, which is
     * a weapon as much as a tool
     */
    public boolean earnsFromHits() {
        return this == SWORD || this == SPEAR || this == CLAYMORE || this == AXE;
    }

    /**
     * Sets up a tool of this type with a head, using vanilla's own tool properties so it behaves exactly like the
     * vanilla tool of the same tier
     *
     * @param properties the item properties to add to
     * @param head the head the tool carries
     * @return the same properties, for chaining
     */
    public Item.Properties applyProperties(Item.Properties properties, ToolHead head) {
        ToolMaterial material = head.material();
        if (head == ToolHead.NETHERITE) {
            properties.fireResistant();
        }
        return switch (this) {
            case PICKAXE -> properties.pickaxe(material, this.attackDamageBaseline, this.attackSpeedBaseline);
            case AXE -> properties.axe(material, this.attackDamageBaseline, this.attackSpeedBaseline);
            case SHOVEL -> properties.shovel(material, this.attackDamageBaseline, this.attackSpeedBaseline);
            case HOE -> properties.hoe(material, this.attackDamageBaseline, this.attackSpeedBaseline);
            case SWORD, CLAYMORE -> properties.sword(material, this.attackDamageBaseline, this.attackSpeedBaseline);
            case SPEAR -> {
                ToolHead.SpearStats s = head.spearStats();
                yield properties.spear(material, s.attackDuration(), s.damageMultiplier(), s.delay(), s.dismountTime(), s.dismountThreshold(),
                        s.knockbackTime(), s.knockbackThreshold(), s.damageTime(), s.damageThreshold());
            }
        };
    }
}
