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
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleSmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SmithingRecipeDisplay;
import net.minecraft.world.level.Level;
import site.scalarstudios.lemongritandgrind.item.HeadedToolItem;
import site.scalarstudios.lemongritandgrind.item.LemonGritAndGrindItems;
import site.scalarstudios.lemongritandgrind.item.ToolHeadItem;
import site.scalarstudios.lemongritandgrind.tool.ToolHead;

import java.util.List;
import java.util.Optional;

/**
 * Puts the next head on a tool at the Smithing Table: something cheap to fit it on with in the template slot (a Stick,
 * from the lemongritandgrind:head_bindings tag), the tool in the base slot, and its next head in the addition slot. The tool
 * has to have reached the head's level, and keeps its level, experience, upgrades and name, with the new head undamaged.
 *
 * Each recipe names only the head, as in {"type": "lemongritandgrind:head_swap", "template": "#lemongritandgrind:head_bindings",
 * "head": "lemongritandgrind:copper_pickaxe_head"}: the tool that takes it is the same kind with the head one step down.
 */
public class HeadSwapRecipe extends SimpleSmithingRecipe {
    private static final Codec<ToolHeadItem> HEAD_CODEC = BuiltInRegistries.ITEM.byNameCodec().comapFlatMap(
            item -> item instanceof ToolHeadItem head ? DataResult.success(head) : DataResult.error(() -> "Not a tool head: " + item),
            head -> head
    );

    public static final MapCodec<HeadSwapRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Recipe.CommonInfo.MAP_CODEC.forGetter(recipe -> recipe.commonInfo),
            Ingredient.CODEC.fieldOf("template").forGetter(recipe -> recipe.template),
            HEAD_CODEC.fieldOf("head").forGetter(recipe -> recipe.head)
    ).apply(i, HeadSwapRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, HeadSwapRecipe> STREAM_CODEC = StreamCodec.composite(
            Recipe.CommonInfo.STREAM_CODEC, recipe -> recipe.commonInfo,
            Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.template,
            ByteBufCodecs.registry(Registries.ITEM).map(item -> (ToolHeadItem) item, head -> head), recipe -> recipe.head,
            HeadSwapRecipe::new
    );

    public static final RecipeSerializer<HeadSwapRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    private final Ingredient template;
    private final ToolHeadItem head;

    public HeadSwapRecipe(Recipe.CommonInfo commonInfo, Ingredient template, ToolHeadItem head) {
        super(commonInfo);
        this.template = template;
        this.head = head;
    }

    /**
     * @return the tool that takes this head: the same kind, with the head one step down
     */
    private Item tool() {
        ToolHead previous = ToolHead.values()[this.head.getHead().ordinal() - 1];
        return LemonGritAndGrindItems.tool(this.head.getType(), previous).get();
    }

    /**
     * @return the tool this makes, as shown in recipe viewers
     */
    public Item result() {
        return LemonGritAndGrindItems.tool(this.head.getType(), this.head.getHead()).get();
    }

    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        return super.matches(input, level) && HeadedToolItem.getProgress(input.base()).level() >= this.head.getHead().requiredLevel();
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input) {
        ItemStack tool = input.base();
        return tool.getItem() instanceof HeadedToolItem item ? item.withHead(tool, this.head.getHead()) : ItemStack.EMPTY;
    }

    @Override
    public Optional<Ingredient> templateIngredient() {
        return Optional.of(this.template);
    }

    @Override
    public Ingredient baseIngredient() {
        return Ingredient.of(tool());
    }

    @Override
    public Optional<Ingredient> additionIngredient() {
        return Optional.of(Ingredient.of(this.head));
    }

    @Override
    public RecipeSerializer<HeadSwapRecipe> getSerializer() {
        return LemonGritAndGrindRecipes.HEAD_SWAP.get();
    }

    @Override
    protected PlacementInfo createPlacementInfo() {
        return PlacementInfo.create(List.of(this.template, baseIngredient(), additionIngredient().orElseThrow()));
    }

    @Override
    public List<RecipeDisplay> display() {
        return List.of(new SmithingRecipeDisplay(
                this.template.display(),
                baseIngredient().display(),
                additionIngredient().orElseThrow().display(),
                new SlotDisplay.ItemStackSlotDisplay(new ItemStackTemplate(result())),
                new SlotDisplay.ItemSlotDisplay(Items.SMITHING_TABLE)
        ));
    }
}
