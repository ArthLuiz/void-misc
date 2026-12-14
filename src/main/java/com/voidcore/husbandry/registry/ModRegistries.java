package com.voidcore.husbandry.registry;

import com.voidcore.husbandry.VoidHusbandryMod;
import com.voidcore.husbandry.block.MayonnaiseMachineBlock;
import com.voidcore.husbandry.block.entity.MayonnaiseMachineBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRegistries {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(VoidHusbandryMod.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(VoidHusbandryMod.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, VoidHusbandryMod.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, VoidHusbandryMod.MOD_ID);

    public static final DeferredBlock<Block> MAYONNAISE_MACHINE = BLOCKS.register(
            "mayonnaise_machine",
            () -> new MayonnaiseMachineBlock(BlockBehaviour.Properties.of()
                    .strength(2.5F)
                    .sound(SoundType.WOOD)
                    .noOcclusion())
    );

    public static final DeferredItem<BlockItem> MAYONNAISE_MACHINE_ITEM =
            ITEMS.registerSimpleBlockItem("mayonnaise_machine", MAYONNAISE_MACHINE);

    public static final DeferredItem<Item> MAYONNAISE = registerMayo("mayonnaise", 4, 0.4f);
    public static final DeferredItem<Item> GOLDEN_MAYONNAISE = registerMayo("golden_mayonnaise", 8, 0.8f);
    public static final DeferredItem<Item> LARGE_MAYONNAISE = registerMayo("large_mayonnaise", 6, 0.6f);
    public static final DeferredItem<Item> DUCK_MAYONNAISE = registerMayo("duck_mayonnaise", 5, 0.5f);
    public static final DeferredItem<Item> LARGE_DUCK_MAYONNAISE = registerMayo("large_duck_mayonnaise", 7, 0.7f);

    public static final DeferredItem<Item> ANIMAL_FEED = ITEMS.registerSimpleItem("animal_feed");
    public static final DeferredItem<Item> CANDIED_ANIMAL_FEED = ITEMS.registerSimpleItem("candied_animal_feed");
    public static final DeferredItem<Item> MANA_FEED = ITEMS.registerSimpleItem("mana_feed");
    public static final DeferredItem<Item> MILK_PAIL = ITEMS.registerSimpleItem("milk_pail", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> MOOD_SCANNER = ITEMS.registerSimpleItem("mood_scanner", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> MIRACLE_POTION = ITEMS.registerSimpleItem("miracle_potion", new Item.Properties().stacksTo(16));
    public static final DeferredItem<Item> LARGE_EGG = ITEMS.registerSimpleItem("large_egg", new Item.Properties().stacksTo(16));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MayonnaiseMachineBlockEntity>> MAYONNAISE_MACHINE_BE =
            BLOCK_ENTITIES.register("mayonnaise_machine", () ->
                    BlockEntityType.Builder.of(MayonnaiseMachineBlockEntity::new, MAYONNAISE_MACHINE.get()).build(null));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB = CREATIVE_TABS.register("main", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.voidhusbandry"))
                    .icon(() -> MAYONNAISE_MACHINE_ITEM.get().getDefaultInstance())
                    .displayItems((params, output) -> {
                        output.accept(MAYONNAISE_MACHINE_ITEM.get());
                        output.accept(MAYONNAISE.get());
                        output.accept(GOLDEN_MAYONNAISE.get());
                        output.accept(LARGE_MAYONNAISE.get());
                        output.accept(DUCK_MAYONNAISE.get());
                        output.accept(LARGE_DUCK_MAYONNAISE.get());
                        output.accept(ANIMAL_FEED.get());
                        output.accept(CANDIED_ANIMAL_FEED.get());
                        output.accept(MANA_FEED.get());
                        output.accept(MILK_PAIL.get());
                        output.accept(MOOD_SCANNER.get());
                        output.accept(MIRACLE_POTION.get());
                        output.accept(LARGE_EGG.get());
                    })
                    .build());

    private static DeferredItem<Item> registerMayo(String name, int nutrition, float saturation) {
        return ITEMS.registerSimpleItem(name, new Item.Properties()
                .food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build()));
    }

    private ModRegistries() {}
}
