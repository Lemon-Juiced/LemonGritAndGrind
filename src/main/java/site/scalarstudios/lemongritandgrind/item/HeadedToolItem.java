package site.scalarstudios.lemongritandgrind.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbility;
import site.scalarstudios.lemongritandgrind.item.component.LemonGritAndGrindComponents;
import org.jspecify.annotations.Nullable;
import site.scalarstudios.lemongritandgrind.item.component.ToolProgress;
import site.scalarstudios.lemongritandgrind.modifier.Modifiers;
import site.scalarstudios.lemongritandgrind.tool.ToolHead;
import site.scalarstudios.lemongritandgrind.tool.ToolType;

import java.util.function.Consumer;
import java.util.function.BiConsumer;

/**
 * A tool with a head that earns experience as it's used. There's one of these items for every tool type and head (such
 * as copper_pickaxe), each set up like the vanilla tool of that tier. Swapping the head at the Smithing Table turns the
 * tool into the item for its new head, keeping its level, experience, upgrades and name.
 *
 * Every level up gives the tool upgrade points, and Shift + Right Click with it opens its upgrade tree, where the points
 * buy modifiers (see Modifiers).
 *
 * These tools never break. Like an Elytra, a tool stops at its last point of durability and is broken: it mines like a
 * bare hand, hits like a fist, can't use its right-click, earns no experience and its modifiers do nothing, except
 * Mending, so it can still mend itself. Repairing it in an anvil with its head's material brings it back.
 */
public class HeadedToolItem extends Item {
    // Opens the upgrade screen for the tool in a hand. Set by the client, so this class never touches client code
    private static BiConsumer<Player, InteractionHand> upgradeScreenOpener = (player, hand) -> {};

    private final ToolType type;
    private final ToolHead head;

    public HeadedToolItem(ToolType type, ToolHead head, Properties properties) {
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

    public static void setUpgradeScreenOpener(BiConsumer<Player, InteractionHand> opener) {
        upgradeScreenOpener = opener;
    }

    /**
     * Shift + Right Click opens the tool's upgrade tree, wherever the player is looking, broken or not
     *
     * @return whether the screen was opened
     */
    private static boolean openUpgrades(Level level, @Nullable Player player, InteractionHand hand) {
        if (player == null || !player.isSecondaryUseActive()) {
            return false;
        }
        if (level.isClientSide()) {
            upgradeScreenOpener.accept(player, hand);
        }
        return true;
    }

    /**
     * @param stack the tool, or anything that has its components
     * @return whether the tool is broken: down to its last point of durability, which it never goes below
     */
    public static boolean isBroken(DataComponentGetter stack) {
        Integer maxDamage = stack.get(DataComponents.MAX_DAMAGE);
        return maxDamage != null && stack.get(DataComponents.UNBREAKABLE) == null
                && stack.getOrDefault(DataComponents.DAMAGE, 0) >= maxDamage - 1;
    }

    /**
     * Every way a tool takes damage ends here, so this is what keeps it from breaking: the damage stops one short of
     * the max, which is the broken state
     */
    @Override
    public void setDamage(ItemStack stack, int damage) {
        super.setDamage(stack, Math.min(damage, stack.getMaxDamage() - 1));
    }

    /**
     * A broken tool mines like a bare hand
     */
    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return isBroken(stack) ? 1.0F : super.getDestroySpeed(stack, state);
    }

    /**
     * A broken tool gets no drops from blocks that need a tool
     */
    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return !isBroken(stack) && super.isCorrectToolForDrops(stack, state);
    }

    /**
     * Shift + Right Click opens the upgrade tree. Otherwise a broken spear can't charge
     */
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (openUpgrades(level, player, hand)) {
            return InteractionResult.SUCCESS;
        }
        return isBroken(player.getItemInHand(hand)) ? InteractionResult.PASS : super.use(level, player, hand);
    }

    /**
     * A broken tool can't strip, till, make paths or do anything else other mods ask tools to do
     */
    @Override
    public boolean canPerformAction(ItemInstance stack, ItemAbility ability) {
        return !isBroken(stack) && super.canPerformAction(stack, ability);
    }

    /**
     * A broken tool's modifiers do nothing, except Mending (anything that repairs with experience), so it can still
     * mend itself
     */
    @Override
    public int getEnchantmentLevel(ItemInstance stack, Holder<Enchantment> enchantment) {
        if (isBroken(stack) && !repairsWithExperience(enchantment)) {
            return 0;
        }
        return super.getEnchantmentLevel(stack, enchantment);
    }

    @Override
    public ItemEnchantments getAllEnchantments(ItemStack stack, HolderLookup.RegistryLookup<Enchantment> lookup) {
        ItemEnchantments enchantments = super.getAllEnchantments(stack, lookup);
        if (!isBroken(stack)) {
            return enchantments;
        }
        ItemEnchantments.Mutable working = new ItemEnchantments.Mutable(enchantments);
        working.removeIf(enchantment -> !repairsWithExperience(enchantment));
        return working.toImmutable();
    }

    private static boolean repairsWithExperience(Holder<Enchantment> enchantment) {
        return enchantment.value().effects().has(EnchantmentEffectComponents.REPAIR_WITH_XP);
    }

    /**
     * A broken tool's durability bar shows empty rather than a sliver for its last point
     */
    @Override
    public int getBarWidth(ItemStack stack) {
        return isBroken(stack) ? 0 : super.getBarWidth(stack);
    }

    public static ToolProgress getProgress(ItemStack stack) {
        return stack.getOrDefault(LemonGritAndGrindComponents.TOOL_PROGRESS.get(), ToolProgress.DEFAULT);
    }

    /**
     * Makes a copy of a tool with a new head. The new head comes undamaged, and the tool keeps its level, experience,
     * enchantments and any name given to it in an anvil.
     *
     * @param stack the tool to copy
     * @param head the head to put on it
     * @return the tool with its new head
     */
    public ItemStack withHead(ItemStack stack, ToolHead head) {
        ItemStack result = stack.transmuteCopy(LemonGritAndGrindItems.tool(this.type, head).get(), 1);
        // Set back to 0 rather than removed: a tool with no damage at all can't take any
        result.set(DataComponents.DAMAGE, 0);
        return result;
    }

    /**
     * Gives back the damage of a tool that lost it entirely, which stopped it taking durability damage. Head swaps used
     * to do this. Also clears the modifiers a tool from before the upgrade tree had switched off: they were never paid
     * for, so the tool keeps those points to spend
     */
    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, owner, slot);
        if (stack.get(DataComponents.DAMAGE) == null && stack.get(DataComponents.MAX_DAMAGE) != null) {
            stack.set(DataComponents.DAMAGE, 0);
        }
        if (stack.has(LemonGritAndGrindComponents.SWITCHED_OFF_MODIFIERS.get())) {
            stack.remove(LemonGritAndGrindComponents.SWITCHED_OFF_MODIFIERS.get());
        }
    }

    /**
     * 1 experience for every block a tool breaks that it's made for: a pickaxe earns nothing for breaking dirt, and
     * blocks that break instantly don't count
     */
    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity owner) {
        // Checked before the tool takes damage for this block, so the block that breaks it still counts
        boolean earns = earnsFromBreaking(stack, state, level, pos);
        boolean used = super.mineBlock(stack, level, state, pos, owner);
        if (earns) {
            addExperience(stack, owner, 1);
        }
        return used;
    }

    /**
     * @param stack the tool
     * @param state the block it breaks, as it was before breaking
     * @param level the level the block is in
     * @param pos where the block is
     * @return whether breaking the block earns the tool experience: it has to be a block the tool is made for, and one
     * that doesn't break instantly
     */
    public boolean earnsFromBreaking(ItemStack stack, BlockState state, BlockGetter level, BlockPos pos) {
        return this.type.earnsFromBlocks() && state.getDestroySpeed(level, pos) != 0.0F && stack.isCorrectToolForDrops(state);
    }

    /**
     * 1 experience for every block a tool changes with its right-click action: stripping, scraping or unwaxing with an
     * axe, making a path with a shovel, or tilling with a hoe. Hits are counted in ToolExperienceEvents
     */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        // Shift + Right Click on a block opens the upgrade tree too, rather than stripping or tilling it
        if (openUpgrades(context.getLevel(), context.getPlayer(), context.getHand())) {
            return InteractionResult.SUCCESS;
        }
        if (isBroken(context.getItemInHand())) {
            return InteractionResult.PASS;
        }
        InteractionResult result = super.useOn(context);
        if (this.type.earnsFromBlocks() && result.consumesAction() && !context.getLevel().isClientSide() && context.getPlayer() != null) {
            addExperience(context.getItemInHand(), context.getPlayer(), 1);
        }
        return result;
    }

    /**
     * Gives a tool experience, letting its owner know if that takes it up a level. Each level gained earns the tool
     * upgrade points, which are worked out from its level rather than stored
     *
     * @param stack the tool
     * @param owner the entity using it
     * @param amount the experience to add
     * @return the number of levels the tool gained
     */
    public static int addExperience(ItemStack stack, LivingEntity owner, int amount) {
        if (!(owner.level() instanceof ServerLevel level) || stack.isEmpty()) {
            return 0;
        }
        ToolProgress before = getProgress(stack);
        ToolProgress after = before.withExperience(amount);
        stack.set(LemonGritAndGrindComponents.TOOL_PROGRESS.get(), after);
        int gained = after.level() - before.level();
        if (gained <= 0) {
            return 0;
        }
        if (owner instanceof Player player) {
            Component message = Component.translatable("message.lemongritandgrind.level_up", stack.getHoverName(), after.level(),
                    Modifiers.availablePoints(stack, level.registryAccess()));
            player.sendOverlayMessage(message.copy().withStyle(ChatFormatting.GOLD));
            level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5F, 1.2F);
        }
        return gained;
    }

    /**
     * Modifiers only come from upgrade points, so the enchanting table offers nothing for these tools
     */
    @Override
    public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
        return false;
    }

    /**
     * Modifiers only come from upgrade points, so enchanted books can't be put on these tools in an anvil
     */
    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        ToolProgress progress = getProgress(stack);
        if (isBroken(stack)) {
            builder.accept(Component.translatable("tooltip.lemongritandgrind.broken").withStyle(ChatFormatting.RED));
        }
        builder.accept(Component.translatable("tooltip.lemongritandgrind.head", this.head.displayName()).withStyle(ChatFormatting.GRAY));
        builder.accept(Component.translatable("tooltip.lemongritandgrind.level", progress.level(), progress.experience(), progress.experienceToNextLevel()).withStyle(ChatFormatting.GRAY));

        ToolHead next = this.head.next();
        if (next != null) {
            if (progress.level() >= next.requiredLevel()) {
                builder.accept(Component.translatable("tooltip.lemongritandgrind.next_head_ready", next.displayName()).withStyle(ChatFormatting.GREEN));
            } else {
                builder.accept(Component.translatable("tooltip.lemongritandgrind.next_head_locked", next.displayName(), next.requiredLevel()).withStyle(ChatFormatting.DARK_GRAY));
            }
        }

        // The modifiers bought show as enchantments; this is what's left to spend
        HolderLookup.Provider registries = context.registries();
        if (registries != null) {
            int points = Modifiers.availablePoints(stack, registries);
            builder.accept(Component.translatable("tooltip.lemongritandgrind.points", points)
                    .withStyle(points > 0 ? ChatFormatting.AQUA : points < 0 ? ChatFormatting.RED : ChatFormatting.GRAY));
            builder.accept(Component.translatable("tooltip.lemongritandgrind.open_upgrades").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
