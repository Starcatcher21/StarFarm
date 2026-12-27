package com.github.starcatcher21.starfarm.creative;

import com.github.starcatcher21.starfarm.StarFarm;
import com.github.starcatcher21.starfarm.blocks.Blocks;
import com.github.starcatcher21.starlib.registries.CreativeTabRegistry;
import com.github.starcatcher21.starlib.registries.Registration;
import com.github.starcatcher21.starlib.registries.RegistryEntry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//? }

public class ItemGroup {
    public static final Registration<CreativeModeTab> TAB = new Registration<>(StarFarm.MOD_ID, BuiltInRegistries.CREATIVE_MODE_TAB);

    public static final RegistryEntry<CreativeModeTab> STARFARM_GROUP = TAB.register( "starfarm_group", () -> CreativeTabRegistry.create(
            builder -> builder
                    .icon(() -> new ItemStack(Items.WHEAT))
                    .title(Component.translatable("itemGroup.Starfarm"))
                    .displayItems((parameters, output) -> {
                        output.accept(Blocks.SPRINKLER.get());
                        output.accept(Blocks.GOLD_SPRINKLER.get());
                        output.accept(Blocks.DIAMOND_SPRINKLER.get());
                        output.accept(Blocks.NETHERITE_SPRINKLER.get());
                    })
    ));

    public static void init(
            //? if neoforge {
            IEventBus modEventBus
            //? }
    ) {
        TAB.register(
                //? if neoforge {
                modEventBus
                //? }
        );
    }
}
