package com.voidcore.husbandry.compat.emi;

import com.voidcore.husbandry.registry.ModRegistries;
import com.voidcore.husbandry.tapper.TapperProducts;
import com.wdiscute.artisan.registry.ArtisanDataMaps;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.HashSet;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.ModList;

@EmiEntrypoint
public final class VoidHusbandryEmiPlugin implements EmiPlugin {
    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("voidhusbandry", path);
    }

    @Override
    public void register(EmiRegistry registry) {
        EmiStack tapper = EmiStack.of(ModRegistries.AUTO_TAPPER_ITEM.get());
        EmiRecipeCategory tapping = new EmiRecipeCategory(id("tapping"), tapper);
        registry.addCategory(tapping);
        registry.addWorkstation(tapping, tapper);

        Item spout = ModList.get().isLoaded("create")
                ? BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse("create:spout")).orElse(null) : null;
        EmiRecipeCategory filling = null;
        if (spout != null) {
            EmiStack spoutStack = EmiStack.of(spout);
            filling = new EmiRecipeCategory(id("spout_filling"), spoutStack);
            registry.addCategory(filling);
            registry.addWorkstation(filling, spoutStack);
        }

        var displayedFluids = new HashSet<Item>();
        for (var product : TapperProducts.ENTRIES) {
            if (filling != null && displayedFluids.add(product.item().get())) {
                registry.addRecipe(new FillingRecipe(filling, product));
            }
            Block log = BuiltInRegistries.BLOCK.getOptional(product.logKey()).orElse(null);
            if (log == null) continue;
            var data = ArtisanDataMaps.getTapper(log.defaultBlockState());
            int hours = data == null ? product.hours() : Math.max(1, data.first());
            registry.addRecipe(new TappingRecipe(tapping, product, log, hours));
        }
    }

    private record TappingRecipe(EmiRecipeCategory category, TapperProducts.Entry product,
                                 Block log, int hours) implements EmiRecipe {
        @Override public EmiRecipeCategory getCategory() { return category; }
        @Override public ResourceLocation getId() { return id("/tapping/" + product.logId().replace(':', '/')); }
        @Override public List<EmiIngredient> getInputs() { return List.of(); }
        @Override public List<EmiIngredient> getCatalysts() {
            return List.of(EmiStack.of(log), EmiStack.of(ModRegistries.AUTO_TAPPER_ITEM.get()));
        }
        @Override public List<EmiStack> getOutputs() { return List.of(EmiStack.of(product.item().get(), product.bottles())); }
        @Override public int getDisplayWidth() { return 180; }
        @Override public int getDisplayHeight() { return 54; }
        @Override public boolean supportsRecipeTree() { return false; }
        @Override public void addWidgets(WidgetHolder widgets) {
            widgets.addSlot(EmiStack.of(log), 2, 2).catalyst(true);
            widgets.addSlot(EmiStack.of(ModRegistries.AUTO_TAPPER_ITEM.get()), 22, 2).catalyst(true);
            widgets.addSlot(getOutputs().get(0), 116, 2).recipeContext(this);
            widgets.addText(Component.translatable("emi.voidhusbandry.tapping.time", hours), 2, 24, 0x777777, false);
            widgets.addText(Component.translatable("emi.voidhusbandry.tapping.bottle"), 2, 38, 0x777777, false);
        }
    }

    private record FillingRecipe(EmiRecipeCategory category, TapperProducts.Entry product) implements EmiRecipe {
        @Override public EmiRecipeCategory getCategory() { return category; }
        @Override public ResourceLocation getId() {
            return id("/spout/" + BuiltInRegistries.ITEM.getKey(product.item().get()).getPath());
        }
        @Override public List<EmiIngredient> getInputs() {
            return List.of(EmiStack.of(Items.GLASS_BOTTLE), EmiStack.of(product.fluid().get(), 250));
        }
        @Override public List<EmiStack> getOutputs() { return List.of(EmiStack.of(product.item().get())); }
        @Override public int getDisplayWidth() { return 180; }
        @Override public int getDisplayHeight() { return 38; }
        @Override public void addWidgets(WidgetHolder widgets) {
            widgets.addSlot(getInputs().get(0), 2, 2);
            widgets.addSlot(getInputs().get(1), 22, 2);
            widgets.addSlot(getOutputs().get(0), 116, 2).recipeContext(this);
            widgets.addText(Component.translatable("emi.voidhusbandry.spout.amount"), 2, 25, 0x777777, false);
        }
    }
}
