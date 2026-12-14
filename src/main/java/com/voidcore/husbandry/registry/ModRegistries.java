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

    // Maioneses e derivados artesanais
    public static final DeferredItem<Item> MAYONNAISE = registerMayo("mayonnaise", 4, 0.4f);
    public static final DeferredItem<Item> GOLDEN_MAYONNAISE = registerMayo("golden_mayonnaise", 8, 0.8f);
    public static final DeferredItem<Item> LARGE_MAYONNAISE = registerMayo("large_mayonnaise", 6, 0.6f);
    public static final DeferredItem<Item> DUCK_MAYONNAISE = registerMayo("duck_mayonnaise", 5, 0.5f);
    public static final DeferredItem<Item> LARGE_DUCK_MAYONNAISE = registerMayo("large_duck_mayonnaise", 7, 0.7f);
    public static final DeferredItem<Item> GOOSE_MAYONNAISE = registerMayo("goose_mayonnaise", 6, 0.6f);
    public static final DeferredItem<Item> PARROT_MAYONNAISE = registerMayo("parrot_mayonnaise", 6, 0.6f);
    public static final DeferredItem<Item> SNIFFER_MAYONNAISE = registerMayo("sniffer_mayonnaise", 8, 0.8f);
    public static final DeferredItem<Item> PETRIFIED_MAYONNAISE = registerMayo("petrified_mayonnaise", 7, 0.7f);
    public static final DeferredItem<Item> SPRINGLING_MAYONNAISE = registerMayo("springling_mayonnaise", 7, 0.7f);
    public static final DeferredItem<Item> BIRT_MAYONNAISE = registerMayo("birt_mayonnaise", 7, 0.7f);
    public static final DeferredItem<Item> TRUFFLE_OIL = ITEMS.registerSimpleItem("truffle_oil", new Item.Properties().stacksTo(16));

    // Racoes, ferramentas e itens especiais de husbandry
    public static final DeferredItem<Item> ANIMAL_FEED = ITEMS.registerSimpleItem("animal_feed");
    public static final DeferredItem<Item> CANDIED_ANIMAL_FEED = ITEMS.registerSimpleItem("candied_animal_feed");
    public static final DeferredItem<Item> MANA_FEED = ITEMS.registerSimpleItem("mana_feed");
    public static final DeferredItem<Item> MILK_PAIL = ITEMS.registerSimpleItem("milk_pail", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> MAGIC_SHEARS = ITEMS.registerSimpleItem("magic_shears", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> MOOD_SCANNER = ITEMS.registerSimpleItem("mood_scanner", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> MIRACLE_POTION = ITEMS.registerSimpleItem("miracle_potion", new Item.Properties().stacksTo(16));
    public static final DeferredItem<Item> FRIENDSHIP_NECKLACE = ITEMS.registerSimpleItem("friendship_necklace", new Item.Properties().stacksTo(16));
    public static final DeferredItem<Item> ANIMAL_CRACKER = ITEMS.registerSimpleItem("animal_cracker", new Item.Properties().stacksTo(16));

    // Ovos, leites, la fina e trufas
    public static final DeferredItem<Item> LARGE_EGG = registerFood("large_egg", 3, 0.3f, 16);
    public static final DeferredItem<Item> LARGE_DUCK_EGG = registerFood("large_duck_egg", 4, 0.4f, 16);
    public static final DeferredItem<Item> OSTRICH_EGG = registerFood("ostrich_egg", 5, 0.5f, 16);
    public static final DeferredItem<Item> CRACKED_EGG = ITEMS.registerSimpleItem("cracked_egg", new Item.Properties().stacksTo(16));

    public static final DeferredItem<Item> MILK = registerFood("milk", 2, 0.2f, 16);
    public static final DeferredItem<Item> LARGE_MILK = registerFood("large_milk", 4, 0.4f, 16);
    public static final DeferredItem<Item> GOAT_MILK = registerFood("goat_milk", 3, 0.3f, 16);
    public static final DeferredItem<Item> LARGE_GOAT_MILK = registerFood("large_goat_milk", 5, 0.5f, 16);
    public static final DeferredItem<Item> SHEEP_MILK = registerFood("sheep_milk", 3, 0.3f, 16);
    public static final DeferredItem<Item> LARGE_SHEEP_MILK = registerFood("large_sheep_milk", 5, 0.5f, 16);

    public static final DeferredItem<Item> FINE_WOOL = ITEMS.registerSimpleItem("fine_wool", new Item.Properties().stacksTo(64));
    public static final DeferredItem<Item> TRUFFLE = registerFood("truffle", 3, 0.3f, 16);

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
                        output.accept(LARGE_MAYONNAISE.get());
                        output.accept(DUCK_MAYONNAISE.get());
                        output.accept(LARGE_DUCK_MAYONNAISE.get());
                        output.accept(GOLDEN_MAYONNAISE.get());
                        output.accept(GOOSE_MAYONNAISE.get());
                        output.accept(PARROT_MAYONNAISE.get());
                        output.accept(SNIFFER_MAYONNAISE.get());
                        output.accept(PETRIFIED_MAYONNAISE.get());
                        output.accept(SPRINGLING_MAYONNAISE.get());
                        output.accept(BIRT_MAYONNAISE.get());
                        output.accept(TRUFFLE_OIL.get());
                        output.accept(ANIMAL_FEED.get());
                        output.accept(CANDIED_ANIMAL_FEED.get());
                        output.accept(MANA_FEED.get());
                        output.accept(MILK_PAIL.get());
                        output.accept(MAGIC_SHEARS.get());
                        output.accept(MOOD_SCANNER.get());
                        output.accept(MIRACLE_POTION.get());
                        output.accept(FRIENDSHIP_NECKLACE.get());
                        output.accept(ANIMAL_CRACKER.get());
                        output.accept(LARGE_EGG.get());
                        output.accept(LARGE_DUCK_EGG.get());
                        output.accept(OSTRICH_EGG.get());
                        output.accept(CRACKED_EGG.get());
                        output.accept(MILK.get());
                        output.accept(LARGE_MILK.get());
                        output.accept(GOAT_MILK.get());
                        output.accept(LARGE_GOAT_MILK.get());
                        output.accept(SHEEP_MILK.get());
                        output.accept(LARGE_SHEEP_MILK.get());
                        output.accept(FINE_WOOL.get());
                        output.accept(TRUFFLE.get());
                    })
                    .build());

    private static DeferredItem<Item> registerMayo(String name, int nutrition, float saturation) {
        return registerFood(name, nutrition, saturation, 64);
    }

    private static DeferredItem<Item> registerFood(String name, int nutrition, float saturation, int maxStack) {
        return ITEMS.registerSimpleItem(name, new Item.Properties()
                .stacksTo(maxStack)
                .food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build()));
    }

    private ModRegistries() {}
}
