package com.voidcore.husbandry.compat.jei;

import com.voidcore.husbandry.registry.ModRegistries;
import com.voidcore.husbandry.tapper.TapperProducts;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

@JeiPlugin
public final class VoidHusbandryJeiPlugin implements IModPlugin {
    private static final RecipeType<TapperProducts.Entry> TAPPING =
            RecipeType.create("voidhusbandry", "tapping", TapperProducts.Entry.class);

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath("voidhusbandry", "jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new TappingCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        List<TapperProducts.Entry> recipes = TapperProducts.ENTRIES.stream()
                .filter(entry -> BuiltInRegistries.BLOCK.getOptional(entry.logKey())
                        .map(block -> block.asItem() != Items.AIR).orElse(false))
                .toList();
        registration.addRecipes(TAPPING, recipes);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(ModRegistries.AUTO_TAPPER_ITEM.get(), TAPPING);
    }

    private static final class TappingCategory implements IRecipeCategory<TapperProducts.Entry> {
        private final IDrawable background;
        private final IDrawable icon;

        private TappingCategory(IGuiHelper gui) {
            background = gui.createBlankDrawable(132, 44);
            icon = gui.createDrawableItemLike(ModRegistries.AUTO_TAPPER_ITEM.get());
        }

        @Override
        public RecipeType<TapperProducts.Entry> getRecipeType() { return TAPPING; }

        @Override
        public Component getTitle() { return Component.translatable("jei.category.voidhusbandry.tapping"); }

        @Override
        public IDrawable getBackground() { return background; }

        @Override
        public IDrawable getIcon() { return icon; }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, TapperProducts.Entry recipe, IFocusGroup focuses) {
            Block log = BuiltInRegistries.BLOCK.getOptional(recipe.logKey()).orElseThrow();
            builder.addInputSlot(4, 4).addItemStack(new ItemStack(log));
            builder.addSlot(mezz.jei.api.recipe.RecipeIngredientRole.CATALYST, 55, 4).addItemStack(new ItemStack(ModRegistries.AUTO_TAPPER_ITEM.get()));
            builder.addOutputSlot(106, 4)
                    .addFluidStack(recipe.fluid().get(), recipe.amountPerOperation())
                    .setFluidRenderer(recipe.amountPerOperation(), true, 16, 16);
        }

        @Override
        public void draw(TapperProducts.Entry recipe, IRecipeSlotsView slots, GuiGraphics graphics,
                         double mouseX, double mouseY) {
            graphics.fill(0, 0, 132, 44, 0xff4b2b19);
            graphics.fill(1, 1, 131, 43, 0xff795237);
            for (int x : new int[] {3, 54, 105}) {
                graphics.fill(x, 3, x + 18, 21, 0xff4b2b19);
                graphics.fill(x + 1, 4, x + 17, 20, 0xff634129);
            }
            drawArrow(graphics, 26, 11);
            drawArrow(graphics, 77, 11);
            graphics.renderItem(new ItemStack(Items.CLOCK), 40, 25);
            graphics.drawString(Minecraft.getInstance().font,
                    Component.translatable(recipe.days() == 1
                            ? "jei.voidhusbandry.tapping.day" : "jei.voidhusbandry.tapping.days", recipe.days()),
                    60, 29, 0xfff4e6d3, true);
        }

        private static void drawArrow(GuiGraphics graphics, int x, int y) {
            int color = 0xff4b2b19;
            graphics.fill(x, y, x + 13, y + 3, color);
            for (int i = 0; i < 5; i++) {
                graphics.fill(x + 12 + i, y - 4 + i, x + 13 + i, y + 7 - i, color);
            }
        }

        @Override
        public List<Component> getTooltipStrings(TapperProducts.Entry recipe, IRecipeSlotsView slots,
                                                  double mouseX, double mouseY) {
            if (mouseX >= 38 && mouseX < 130 && mouseY >= 24 && mouseY < 44) {
                return List.of(Component.translatable("jei.voidhusbandry.tapping.reference"),
                        Component.translatable("jei.voidhusbandry.tapping.rate", recipe.amountPerOperation()));
            }
            return List.of();
        }
    }
}
