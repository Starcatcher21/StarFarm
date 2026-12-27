package com.github.starcatcher21.starfarm.blocks;

import com.github.starcatcher21.starfarm.StarFarm;
import com.github.starcatcher21.starfarm.blocks.types.Sprinkler;
import com.github.starcatcher21.starlib.registries.BlockRegistry;
import com.github.starcatcher21.starlib.registries.Registration;
import com.github.starcatcher21.starlib.registries.RegistryEntry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//? }

public class Blocks {
    public static final Registration<Block> BLOCKS = new Registration<>(StarFarm.MOD_ID, BuiltInRegistries.BLOCK);
    public static final Registration<Item> ITEMS = new Registration<>(StarFarm.MOD_ID, BuiltInRegistries.ITEM);
    public static final BlockRegistry BLOCK_REGISTRY = new BlockRegistry(StarFarm.MOD_ID, BLOCKS, ITEMS);

    public static final RegistryEntry<Block> SPRINKLER = BLOCK_REGISTRY.register("sprinkler", Sprinkler::new, BlockBehaviour.Properties.of()
            .sound(SoundType.METAL)
            .requiresCorrectToolForDrops()
            .strength(2.0f)
    );
    public static final RegistryEntry<Block> GOLD_SPRINKLER = BLOCK_REGISTRY.register("gold_sprinkler", Sprinkler::new, BlockBehaviour.Properties.of()
            .sound(SoundType.METAL)
            .requiresCorrectToolForDrops()
            .strength(2.0f)
    );
    public static final RegistryEntry<Block> DIAMOND_SPRINKLER = BLOCK_REGISTRY.register("diamond_sprinkler", Sprinkler::new, BlockBehaviour.Properties.of()
            .sound(SoundType.METAL)
            .requiresCorrectToolForDrops()
            .strength(2.0f)
    );
    public static final RegistryEntry<Block> NETHERITE_SPRINKLER = BLOCK_REGISTRY.register("netherite_sprinkler", Sprinkler::new, BlockBehaviour.Properties.of()
            .sound(SoundType.METAL)
            .requiresCorrectToolForDrops()
            .strength(2.0f)
    );

    public static void init(
            //? if neoforge {
            IEventBus modEventBus
            //? }
    ) {
        BLOCKS.register(
                //? if neoforge {
                modEventBus
                //? }
        );
        ITEMS.register(
                //? if neoforge {
                modEventBus
                //? }
        );
    }

    
}
