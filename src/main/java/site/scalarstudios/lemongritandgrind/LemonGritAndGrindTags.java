package site.scalarstudios.lemongritandgrind;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;

public class LemonGritAndGrindTags {
    public static class Blocks {
        // The blocks each head can't get drops from, one tag per step of the head ladder
        public static final TagKey<Block> INCORRECT_FOR_FLINT_TOOL = tag("incorrect_for_flint_tool");
        public static final TagKey<Block> INCORRECT_FOR_COPPER_TOOL = tag("incorrect_for_copper_tool");
        public static final TagKey<Block> INCORRECT_FOR_BRONZE_TOOL = tag("incorrect_for_bronze_tool");
        public static final TagKey<Block> INCORRECT_FOR_IRON_TOOL = tag("incorrect_for_iron_tool");
        public static final TagKey<Block> INCORRECT_FOR_STEEL_TOOL = tag("incorrect_for_steel_tool");
        public static final TagKey<Block> INCORRECT_FOR_NETHERITE_TOOL = tag("incorrect_for_netherite_tool");

        private static TagKey<Block> tag(String name) {
            return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(LemonGritAndGrind.MODID, name));
        }
    }

    public static class Enchantments {
        // The enchantments tools can buy as modifiers with their upgrade points
        public static final TagKey<Enchantment> MODIFIERS = TagKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath(LemonGritAndGrind.MODID, "modifiers"));
    }

    public static class Items {
        // The items that repair a tool with each head, for the heads vanilla has no tag for
        public static final TagKey<Item> FLINT_TOOL_MATERIALS = tag("flint_tool_materials");
        public static final TagKey<Item> BRONZE_TOOL_MATERIALS = tag("bronze_tool_materials");
        public static final TagKey<Item> STEEL_TOOL_MATERIALS = tag("steel_tool_materials");

        // What fits a new head on in a crafting grid, alongside the tool and head: just a Stick
        public static final TagKey<Item> HEAD_BINDINGS = tag("head_bindings");

        private static TagKey<Item> tag(String name) {
            return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(LemonGritAndGrind.MODID, name));
        }
    }
}
