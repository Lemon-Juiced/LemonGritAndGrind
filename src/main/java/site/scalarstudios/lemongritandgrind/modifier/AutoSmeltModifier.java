package site.scalarstudios.lemongritandgrind.modifier;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

import java.util.Optional;

/**
 * The Auto-Smelt modifier: blocks broken with it drop whatever their drops would smelt into, so iron ore gives iron
 * ingots and sand gives glass. Drops that can't be smelted are left alone.
 */
public class AutoSmeltModifier extends LootModifier {
    public static final MapCodec<AutoSmeltModifier> CODEC = RecordCodecBuilder.mapCodec(i -> codecStart(i).apply(i, AutoSmeltModifier::new));

    public AutoSmeltModifier(Optional<Holder<LootItemCondition>> condition, int priority) {
        super(condition, priority);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (!context.hasParameter(LootContextParams.BLOCK_STATE)
                || !(context.getOptional(LootContextParams.TOOL) instanceof ItemStack tool)
                || Modifiers.getLevel(tool, Modifiers.AUTO_SMELT, context.getLevel()) <= 0) {
            return generatedLoot;
        }
        ServerLevel level = context.getLevel();
        ObjectArrayList<ItemStack> smelted = new ObjectArrayList<>();
        for (ItemStack drop : generatedLoot) {
            SingleRecipeInput input = new SingleRecipeInput(drop);
            smelted.add(level.recipeAccess().getRecipeFor(RecipeType.SMELTING, input, level)
                    .map(recipe -> {
                        ItemStack result = recipe.value().assemble(input);
                        return result.copyWithCount(result.getCount() * drop.getCount());
                    })
                    .orElse(drop));
        }
        return smelted;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
