package site.scalarstudios.lemongritandgrind.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.jspecify.annotations.Nullable;
import site.scalarstudios.lemongritandgrind.LemonGritAndGrind;
import site.scalarstudios.lemongritandgrind.item.HeadedToolItem;
import site.scalarstudios.lemongritandgrind.item.component.ToolProgress;
import site.scalarstudios.lemongritandgrind.modifier.Modifiers;

/**
 * The /lgag command, for testing and for servers. Needs cheats (permission level 2), like /enchant.
 * - /lgag lvlup: levels up the tool in your main hand and rolls it a modifier, as if it had earned the experience
 * - /lgag maxlvlup: levels the tool up until it can't gain any more modifiers, every one it can have at its max level
 */
@EventBusSubscriber(modid = LemonGritAndGrind.MODID)
public class LemonGritAndGrindCommands {
    private static final SimpleCommandExceptionType ERROR_ALREADY_MAXED = new SimpleCommandExceptionType(Component.translatable("commands.lemongritandgrind.maxlvlup.already_maxed"));
    // A stop in case a datapack makes the modifiers endless, such as one with a huge max level
    private static final int MAX_LEVEL_UPS = 1000;
    private static final SimpleCommandExceptionType ERROR_NO_TOOL = new SimpleCommandExceptionType(Component.translatable("commands.lemongritandgrind.no_tool"));

    @SubscribeEvent
    static void onRegisterCommands(RegisterCommandsEvent event) {
        register(event.getDispatcher());
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("lgag")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("lvlup").executes(context -> levelUp(context.getSource())))
                .then(Commands.literal("maxlvlup").executes(context -> maxLevelUp(context.getSource()))));
    }

    private static int levelUp(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ItemStack tool = heldTool(player);
        Modifiers.Gained gained = levelUpOnce(tool, player);
        int level = HeadedToolItem.getProgress(tool).level();
        Component name = tool.getHoverName();
        source.sendSuccess(() -> gained == null
                ? Component.translatable("commands.lemongritandgrind.lvlup.no_modifier", name, level)
                : Component.translatable("commands.lemongritandgrind.lvlup", name, level, Enchantment.getFullname(gained.modifier(), gained.level())), true);
        return level;
    }

    private static int maxLevelUp(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ItemStack tool = heldTool(player);
        if (!Modifiers.canGain(tool, player.level())) {
            throw ERROR_ALREADY_MAXED.create();
        }
        int levelUps = 0;
        while (levelUps < MAX_LEVEL_UPS && Modifiers.canGain(tool, player.level())) {
            levelUpOnce(tool, player);
            levelUps++;
        }
        int level = HeadedToolItem.getProgress(tool).level();
        int times = levelUps;
        Component name = tool.getHoverName();
        source.sendSuccess(() -> Component.translatable("commands.lemongritandgrind.maxlvlup", name, times, level), true);
        return level;
    }

    /**
     * @return the tool in the player's main hand
     * @throws CommandSyntaxException if it isn't one of this mod's tools
     */
    private static ItemStack heldTool(ServerPlayer player) throws CommandSyntaxException {
        ItemStack tool = player.getMainHandItem();
        if (!(tool.getItem() instanceof HeadedToolItem)) {
            throw ERROR_NO_TOOL.create();
        }
        return tool;
    }

    /**
     * Gives the tool exactly the experience it still needs, so it levels up the same way it would from use
     *
     * @return the modifier it gained, or null if it couldn't gain one
     */
    private static Modifiers.@Nullable Gained levelUpOnce(ItemStack tool, ServerPlayer player) {
        ToolProgress progress = HeadedToolItem.getProgress(tool);
        return HeadedToolItem.addExperience(tool, player, progress.experienceToNextLevel() - progress.experience());
    }
}
