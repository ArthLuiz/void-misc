package com.voidcore.husbandry.client;

import com.voidcore.husbandry.VoidHusbandryMod;
import com.voidcore.husbandry.registry.ModRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;

@EventBusSubscriber(modid = VoidHusbandryMod.MOD_ID, value = Dist.CLIENT)
public final class ClientTooltips {

    private ClientTooltips() {}

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;

        List<Component> lines = event.getToolTip();
        Item item = stack.getItem();

        if (item == ModRegistries.ANIMAL_FEED.get()) {
            lines.add(Component.literal("Alimenta animais manualmente ou usando Comedouros").withStyle(ChatFormatting.GRAY));
            lines.add(Component.literal("Aumenta a afeição e o humor diariamente").withStyle(ChatFormatting.GREEN));
        } else if (item == ModRegistries.CANDIED_ANIMAL_FEED.get()) {
            lines.add(Component.literal("Alimenta animais manualmente ou usando Comedouros").withStyle(ChatFormatting.GRAY));
            lines.add(Component.literal("Aumenta a afeição em um coração cheio").withStyle(ChatFormatting.GREEN));
        } else if (item == ModRegistries.MANA_FEED.get()) {
            lines.add(Component.literal("Ração encantada para animais de fazenda").withStyle(ChatFormatting.GRAY));
            lines.add(Component.literal("Concede alto bônus de afeição e humor").withStyle(ChatFormatting.GREEN));
        } else if (item == ModRegistries.MILK_PAIL.get()) {
            lines.add(Component.literal("Ordenha vacas, cabras e ovelhas").withStyle(ChatFormatting.GRAY));
            lines.add(Component.literal("Coleta leite fresco sem ferir o animal").withStyle(ChatFormatting.GREEN));
        } else if (item == ModRegistries.MAGIC_SHEARS.get()) {
            lines.add(Component.literal("Tosquia lã fina de animais confiáveis").withStyle(ChatFormatting.GRAY));
            lines.add(Component.literal("Exige 5+ corações de afeição no animal").withStyle(ChatFormatting.GREEN));
        } else if (item == ModRegistries.MOOD_SCANNER.get()) {
            lines.add(Component.literal("Inspeciona o estado diário do animal").withStyle(ChatFormatting.GRAY));
            lines.add(Component.literal("Mostra afeição, humor e dias de produção").withStyle(ChatFormatting.GREEN));
        } else if (item == ModRegistries.MIRACLE_POTION.get()) {
            lines.add(Component.literal("Elixir raro de criação e afeto").withStyle(ChatFormatting.GRAY));
            lines.add(Component.literal("Aumenta a afeição e habilita reprodução").withStyle(ChatFormatting.GREEN));
        } else if (item == ModRegistries.FRIENDSHIP_NECKLACE.get()) {
            lines.add(Component.literal("Presente de laço com o animal").withStyle(ChatFormatting.GRAY));
            lines.add(Component.literal("Aumenta a afeição em meio coração").withStyle(ChatFormatting.GREEN));
        } else if (item == ModRegistries.ANIMAL_CRACKER.get()) {
            lines.add(Component.literal("Guloseima especial permanente").withStyle(ChatFormatting.GRAY));
            lines.add(Component.literal("Dobra a produção de itens do animal").withStyle(ChatFormatting.GREEN));
        } else if (item == ModRegistries.FEED_TROUGH_ITEM.get()) {
            lines.add(Component.literal("Comedouro para animais próximos").withStyle(ChatFormatting.GRAY));
            lines.add(Component.literal("Distribui rações no dia sazonal automaticamente").withStyle(ChatFormatting.GREEN));
        } else if (item == ModRegistries.TAPPER_ITEM.get()) {
            lines.add(Component.literal("Instalado na lateral de troncos de árvore").withStyle(ChatFormatting.GRAY));
            lines.add(Component.literal("Extrai resinas sazonais como Breu de Pinheiro").withStyle(ChatFormatting.GREEN));
        } else if (item == ModRegistries.PINE_TAR.get()) {
            lines.add(Component.literal("Resina espessa extraída de troncos").withStyle(ChatFormatting.GRAY));
            lines.add(Component.literal("Insumo artesanal e de venda valiosa").withStyle(ChatFormatting.GREEN));
        } else if (item == ModRegistries.CRACKED_EGG.get()) {
            lines.add(Component.literal("Ovo rachado de uso artesanal").withStyle(ChatFormatting.GRAY));
            lines.add(Component.literal("Utilizado em receitas e preparos").withStyle(ChatFormatting.GREEN));
        } else if (item == ModRegistries.TRUFFLE_OIL.get()) {
            lines.add(Component.literal("Essência refinada de trufa").withStyle(ChatFormatting.GRAY));
            lines.add(Component.literal("Alto valor comercial e culinário").withStyle(ChatFormatting.GREEN));
        } else if (isMayo(item)) {
            lines.add(Component.literal("Conserva artesanal de ovos").withStyle(ChatFormatting.GRAY));
            lines.add(Component.literal("Recupera energia ou gera lucro").withStyle(ChatFormatting.GREEN));
        }
    }

    private static boolean isMayo(Item item) {
        return item == ModRegistries.MAYONNAISE.get()
                || item == ModRegistries.LARGE_MAYONNAISE.get()
                || item == ModRegistries.GOLDEN_MAYONNAISE.get()
                || item == ModRegistries.GOOSE_MAYONNAISE.get()
                || item == ModRegistries.PARROT_MAYONNAISE.get()
                || item == ModRegistries.SNIFFER_MAYONNAISE.get()
                || item == ModRegistries.PETRIFIED_MAYONNAISE.get()
                || item == ModRegistries.SPRINGLING_MAYONNAISE.get()
                || item == ModRegistries.BIRT_MAYONNAISE.get();
    }
}
