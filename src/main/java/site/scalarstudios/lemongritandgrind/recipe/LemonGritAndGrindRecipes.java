package site.scalarstudios.lemongritandgrind.recipe;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import site.scalarstudios.lemongritandgrind.LemonGritAndGrind;

public class LemonGritAndGrindRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, LemonGritAndGrind.MODID);

    // Putting a tool's next head on at the Smithing Table
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<HeadSwapRecipe>> HEAD_SWAP = SERIALIZERS.register("head_swap", () -> HeadSwapRecipe.SERIALIZER);

    public static void register(IEventBus eventBus) {
        SERIALIZERS.register(eventBus);
    }
}
