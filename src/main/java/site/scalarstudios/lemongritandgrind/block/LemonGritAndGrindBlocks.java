package site.scalarstudios.lemongritandgrind.block;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import site.scalarstudios.lemongritandgrind.LemonGritAndGrind;
import site.scalarstudios.lemongritandgrind.item.LemonGritAndGrindItems;

import java.util.function.Function;
import java.util.function.Supplier;

public class LemonGritAndGrindBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(LemonGritAndGrind.MODID);

    // Tool Forge, where a tool's head is swapped for the next one. Made from flint and planks, so it needs no metal
    public static final DeferredBlock<ToolForgeBlock> TOOL_FORGE = registerBlock("tool_forge", ToolForgeBlock::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.WOOD)
            .instrument(NoteBlockInstrument.BASS)
            .strength(2.5F)
            .sound(BlockSoundSets.WOOD)
            .ignitedByLava());

    // Tin Ore, found alongside copper and mined with a Copper head or better
    public static final DeferredBlock<Block> TIN_ORE = registerBlock("tin_ore", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE)
            .instrument(NoteBlockInstrument.BASEDRUM)
            .requiresCorrectToolForDrops()
            .strength(3.0F, 3.0F));
    public static final DeferredBlock<Block> DEEPSLATE_TIN_ORE = registerBlock("deepslate_tin_ore", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.DEEPSLATE)
            .instrument(NoteBlockInstrument.BASEDRUM)
            .requiresCorrectToolForDrops()
            .strength(4.5F, 3.0F)
            .sound(BlockSoundSets.DEEPSLATE));

    // Storage blocks for raw tin and tin ingots
    public static final DeferredBlock<Block> RAW_TIN_BLOCK = registerBlock("raw_tin_block", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.TERRACOTTA_WHITE)
            .instrument(NoteBlockInstrument.BASEDRUM)
            .requiresCorrectToolForDrops()
            .strength(5.0F, 6.0F));
    public static final DeferredBlock<Block> TIN_BLOCK = registerBlock("tin_block", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .requiresCorrectToolForDrops()
            .strength(3.0F, 6.0F)
            .sound(BlockSoundSets.METAL));

    // Manganese Ore, found a little deeper than tin and mined with a Bronze head or better
    public static final DeferredBlock<Block> MANGANESE_ORE = registerBlock("manganese_ore", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE)
            .instrument(NoteBlockInstrument.BASEDRUM)
            .requiresCorrectToolForDrops()
            .strength(3.0F, 3.0F));
    public static final DeferredBlock<Block> DEEPSLATE_MANGANESE_ORE = registerBlock("deepslate_manganese_ore", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.DEEPSLATE)
            .instrument(NoteBlockInstrument.BASEDRUM)
            .requiresCorrectToolForDrops()
            .strength(4.5F, 3.0F)
            .sound(BlockSoundSets.DEEPSLATE));

    // Storage blocks for raw manganese and manganese ingots
    public static final DeferredBlock<Block> RAW_MANGANESE_BLOCK = registerBlock("raw_manganese_block", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.TERRACOTTA_PINK)
            .instrument(NoteBlockInstrument.BASEDRUM)
            .requiresCorrectToolForDrops()
            .strength(5.0F, 6.0F));
    public static final DeferredBlock<Block> MANGANESE_BLOCK = registerBlock("manganese_block", Block::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_PINK)
            .requiresCorrectToolForDrops()
            .strength(5.0F, 6.0F)
            .sound(BlockSoundSets.METAL));

    /**
     * Registers a block along with the item that places it
     */
    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Function<BlockBehaviour.Properties, T> function, Supplier<BlockBehaviour.Properties> properties) {
        DeferredBlock<T> block = BLOCKS.registerBlock(name, function, properties);
        LemonGritAndGrindItems.ITEMS.registerItem(name, itemProperties -> new BlockItem(block.get(), itemProperties.useBlockDescriptionPrefix()));
        return block;
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
