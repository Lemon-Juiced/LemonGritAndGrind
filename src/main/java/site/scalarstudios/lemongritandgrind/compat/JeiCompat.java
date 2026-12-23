package site.scalarstudios.lemongritandgrind.compat;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.recipe.category.extensions.vanilla.smithing.ISmithingCategoryExtension;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import net.minecraft.resources.Identifier;
import site.scalarstudios.lemongritandgrind.LemonGritAndGrind;
import site.scalarstudios.lemongritandgrind.recipe.HeadSwapRecipe;

/**
 * Shows head swaps in JEI's Smithing Table category, which only draws the smithing recipe types it's told about. Only
 * loaded by JEI, so the mod runs fine without it.
 */
@JeiPlugin
public class JeiCompat implements IModPlugin {
    @Override
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath(LemonGritAndGrind.MODID, "jei_plugin");
    }

    @Override
    public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration) {
        registration.getSmithingCategory().addExtension(HeadSwapRecipe.class, new ISmithingCategoryExtension<HeadSwapRecipe>() {
            @Override
            public <T extends IIngredientAcceptor<T>> void setTemplate(HeadSwapRecipe recipe, T acceptor) {
                recipe.templateIngredient().ifPresent(acceptor::add);
            }

            @Override
            public <T extends IIngredientAcceptor<T>> void setBase(HeadSwapRecipe recipe, T acceptor) {
                acceptor.add(recipe.baseIngredient());
            }

            @Override
            public <T extends IIngredientAcceptor<T>> void setAddition(HeadSwapRecipe recipe, T acceptor) {
                recipe.additionIngredient().ifPresent(acceptor::add);
            }

            @Override
            public <T extends IIngredientAcceptor<T>> void setOutput(HeadSwapRecipe recipe, T acceptor) {
                acceptor.add(recipe.result());
            }
        });
    }
}
