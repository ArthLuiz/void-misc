package com.voidcore.husbandry.client.screen;

import com.voidcore.husbandry.network.AnimalStatusPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class AnimalStatusScreen extends Screen {
    private final AnimalStatusPayload data;

    public AnimalStatusScreen(AnimalStatusPayload data) {
        super(Component.literal(data.animalName()));
        this.data = data;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Intentionally empty: avoid calling vanilla blur / menu blur shader pass on open Screen
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int boxWidth = 216;
        int boxHeight = 144;
        int x = (this.width - boxWidth) / 2;
        int y = (this.height - boxHeight) / 2;

        graphics.fill(x, y, x + boxWidth, y + boxHeight, 0xF2241710);
        graphics.renderOutline(x, y, boxWidth, boxHeight, 0xFFD9A05B);

        graphics.drawCenteredString(this.font, "§6§l" + data.animalName(), x + boxWidth / 2, y + 10, 0xFFFFFF);

        int hearts = data.affection() / 100;
        graphics.drawString(this.font, "§c♥ Affection: §f" + hearts + "/10 (" + data.affection() + ")", x + 14, y + 32, 0xFFFFFF);

        String moodLabel = data.mood() >= 200 ? "§aRadiante" : (data.mood() >= 120 ? "§eContente" : "§cEstressado");
        graphics.drawString(this.font, "§e★ Mood: " + moodLabel + " §7(" + data.mood() + "/255)", x + 14, y + 50, 0xFFFFFF);

        String petTxt = data.pettedToday() ? "§a✔ Feito hoje" : "§7✘ Pendente";
        String fedTxt = data.fedToday() ? "§a✔ Alimentado" : "§7✘ Com fome";
        graphics.drawString(this.font, "§bCarinho: " + petTxt, x + 14, y + 70, 0xFFFFFF);
        graphics.drawString(this.font, "§6Ração: " + fedTxt, x + 14, y + 86, 0xFFFFFF);

        String cdTxt = data.cooldownDays() > 0
                ? "§e" + data.cooldownDays() + " dia(s) restante(s)"
                : "§aPronto para produzir";
        graphics.drawString(this.font, "§dCooldown: " + cdTxt, x + 14, y + 104, 0xFFFFFF);
        graphics.drawString(this.font, "§8Dia Sazonal: #" + data.seasonDay(), x + 14, y + 124, 0xAAAAAA);

        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
