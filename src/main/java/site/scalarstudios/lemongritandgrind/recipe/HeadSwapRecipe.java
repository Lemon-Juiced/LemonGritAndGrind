package site.scalarstudios.lemongritandgrind.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.Level;
import site.scalarstudios.lemongritandgrind.item.HeadedToolItem;
import site.scalarstudios.lemongritandgrind.item.LemonGritAndGrindItems;
import site.scalarstudios.lemongritandgrind.item.ToolHeadItem;
import site.scalarstudios.lemongritandgrind.tool.ToolHead;

import java.util.List;

/**
 * Puts the next head on a tool in any crafting grid, shapeless: the tool, its next head, and something cheap to fit it
 * on with (a Stick, from the lemongritandgrind:head_bindings tag). The tool has to have reached the head's level, and
 * keeps its level, experience, upgrades and name, with the new head undamaged.
 *
 * Each recipe names only the head, as in {"type": "lemongritandgrind:head_swap", "binding": "#lemongritandgrind:head_bindings",
 * "head": "lemongritandgrind:copper_pickaxe_head"}: the tool that takes it is the same kind with the head one step down.
 * It is a shapeless recipe underneath, so the recipe book and recipe viewers show it like any other.
 */
public class HeadSwapRecipe extends ShapelessRecipe {
    private static final Codec<ToolHeadItem> HEAD_CODEC = BuiltInRegistries.ITEM.byNameCodec().comapFlatMap(
            item -> item instanceof ToolHeadItem head ? DataResult.success(head) : DataResult.error(() -> "Not a tool head: " + item),
            head -> head
    );

    public static final MapCodec<HeadSwapRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Recipe.CommonInfo.MAP_CODEC.forGetter(recipe -> recipe.commonInfo),
            Ingredient.CODEC.fieldOf("binding").forGetter(recipe -> recipe.binding),
            HEAD_CODEC.fieldOf("head").forGetter(recipe -> recipe.head)
    ).apply(i, HeadSwapRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, HeadSwapRecipe> STREAM_CODEC = StreamCodec.composite(
            Recipe.CommonInfo.STREAM_CODEC, recipe -> recipe.commonInfo,
            Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.binding,
            ByteBufCodecs.registry(Registries.ITEM).map(item -> (ToolHeadItem) item, head -> head), recipe -> recipe.head,
            HeadSwapRecipe::new
    );

    public static final RecipeSerializer<HeadSwapRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    private final Ingredient binding;
    private final ToolHeadItem head;

    public HeadSwapRecipe(Recipe.CommonInfo commonInfo, Ingredient binding, ToolHeadItem head) {
        super(commonInfo, new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.EQUIPMENT, ""), new ItemStackTemplate(result(head)),
                List.of(Ingredient.of(tool(head)), Ingredient.of(head), binding));
        this.binding = binding;
        this.head = head;
    }

    /**
     * @return the tool that takes this head: the same kind, with the head one step down
     */
    private static Item tool(ToolHeadItem head) {
        ToolHead previous = ToolHead.values()[head.getHead().ordinal() - 1];
        return LemonGritAndGrindItems.tool(head.getType(), previous).get();
    }

    /**
     * @return the tool this head makes
     */
    private static Item result(ToolHeadItem head) {
        return LemonGritAndGrindItems.tool(head.getType(), head.getHead()).get();
    }

    /**
     * @return the tool in the grid, or an empty stack if there isn't one
     */
    private static ItemStack findTool(CraftingInput input) {
        for (ItemStack stack : input.items()) {
            if (stack.getItem() instanceof HeadedToolItem) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return super.matches(input, level) && HeadedToolItem.getProgress(findTool(input)).level() >= this.head.getHead().requiredLevel();
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        ItemStack tool = findTool(input);
        return tool.getItem() instanceof HeadedToolItem item ? item.withHead(tool, this.head.getHead()) : ItemStack.EMPTY;
    }

    // The parent's serializer is typed for plain shapeless recipes, so this one is cast to fit; it only ever writes
    // HeadSwapRecipes
    @Override
    @SuppressWarnings("unchecked")
    public RecipeSerializer<ShapelessRecipe> getSerializer() {
        return (RecipeSerializer<ShapelessRecipe>) (RecipeSerializer<?>) LemonGritAndGrindRecipes.HEAD_SWAP.get();
    }
}
