package site.scalarstudios.lemongritandgrind.tool;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ToolMaterial;
import org.jspecify.annotations.Nullable;
import site.scalarstudios.lemongritandgrind.LemonGritAndGrindTags;

/**
 * The heads a tool can carry, in the order they unlock. A tool starts with a Flint head and can only move up one step
 * at a time, at the Smithing Table, and only once it has reached the head's required level. The head sets the tool's mining
 * tier, speed, durability and damage, and is kept separate from the tool's level, experience and modifiers.
 */
public enum ToolHead {
    FLINT("flint", ChatFormatting.DARK_GRAY,
            new ToolMaterial(LemonGritAndGrindTags.Blocks.INCORRECT_FOR_FLINT_TOOL, 100, 3.0F, 0.5F, 10, LemonGritAndGrindTags.Items.FLINT_TOOL_MATERIALS),
            new SpearStats(0.75F, 0.82F, 0.7F, 4.5F, 13.0F, 9.0F, 5.1F, 13.75F, 4.6F)),
    COPPER("copper", ChatFormatting.GOLD,
            new ToolMaterial(LemonGritAndGrindTags.Blocks.INCORRECT_FOR_COPPER_TOOL, 190, 5.0F, 1.0F, 13, ItemTags.COPPER_TOOL_MATERIALS),
            new SpearStats(0.85F, 0.82F, 0.65F, 4.0F, 12.0F, 8.25F, 5.1F, 12.5F, 4.6F)),
    BRONZE("bronze", ChatFormatting.GOLD,
            new ToolMaterial(LemonGritAndGrindTags.Blocks.INCORRECT_FOR_BRONZE_TOOL, 225, 5.5F, 1.5F, 14, LemonGritAndGrindTags.Items.BRONZE_TOOL_MATERIALS),
            new SpearStats(0.9F, 0.885F, 0.625F, 3.25F, 11.5F, 7.5F, 5.1F, 11.875F, 4.6F)),
    IRON("iron", ChatFormatting.WHITE,
            new ToolMaterial(LemonGritAndGrindTags.Blocks.INCORRECT_FOR_IRON_TOOL, 250, 6.0F, 2.0F, 14, ItemTags.IRON_TOOL_MATERIALS),
            new SpearStats(0.95F, 0.95F, 0.6F, 2.5F, 11.0F, 6.75F, 5.1F, 11.25F, 4.6F)),
    STEEL("steel", ChatFormatting.GRAY,
            new ToolMaterial(LemonGritAndGrindTags.Blocks.INCORRECT_FOR_STEEL_TOOL, 1561, 8.0F, 3.0F, 10, LemonGritAndGrindTags.Items.STEEL_TOOL_MATERIALS),
            new SpearStats(1.05F, 1.075F, 0.5F, 3.0F, 10.0F, 6.5F, 5.1F, 10.0F, 4.6F)),
    NETHERITE("netherite", ChatFormatting.DARK_PURPLE,
            new ToolMaterial(LemonGritAndGrindTags.Blocks.INCORRECT_FOR_NETHERITE_TOOL, 2031, 9.0F, 4.0F, 15, ItemTags.NETHERITE_TOOL_MATERIALS),
            new SpearStats(1.15F, 1.2F, 0.4F, 2.5F, 9.0F, 5.5F, 5.1F, 8.75F, 4.6F));

    private final String name;
    private final ChatFormatting color;
    private final ToolMaterial material;
    private final SpearStats spearStats;

    ToolHead(String name, ChatFormatting color, ToolMaterial material, SpearStats spearStats) {
        this.name = name;
        this.color = color;
        this.material = material;
        this.spearStats = spearStats;
    }

    public String getName() {
        return this.name;
    }

    public ToolMaterial material() {
        return this.material;
    }

    public SpearStats spearStats() {
        return this.spearStats;
    }

    /**
     * @return the level a tool must reach before it can take this head: one level per step up the ladder
     */
    public int requiredLevel() {
        return this.ordinal() + 1;
    }

    /**
     * @return the head above this one, or null if this is the last
     */
    public @Nullable ToolHead next() {
        return this.ordinal() == values().length - 1 ? null : values()[this.ordinal() + 1];
    }

    public Component displayName() {
        return Component.translatable("head.lemongritandgrind." + this.name).withStyle(this.color);
    }

    /**
     * How a spear with this head charges and hits, in the same order as Item.Properties#spear takes them. Flint uses
     * vanilla stone's, Steel uses diamond's, and Bronze sits halfway between copper and iron.
     */
    public record SpearStats(float attackDuration, float damageMultiplier, float delay, float dismountTime, float dismountThreshold,
                             float knockbackTime, float knockbackThreshold, float damageTime, float damageThreshold) {
    }
}
