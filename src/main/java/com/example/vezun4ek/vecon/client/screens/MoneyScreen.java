package com.vezun4ek.vecon.client.screens;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class MoneyScreen extends Screen {

    private long balance;

    public MoneyScreen() {
        super(Text.literal("VeCoin — Меню"));
    }

    @Override
    protected void init() {
        int centerX = width / 2;
        int centerY = height / 2;

        balance = com.vezun4ek.vecon.money.MoneyManager.getBalance(client.player.getUuid());

        addDrawableChild(ButtonWidget.builder(Text.literal("Перевести VeCoin"), button ->
                        client.setScreen(new PayScreen()))
                .dimensions(centerX - 100, centerY - 10, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), button -> close())
                .dimensions(centerX - 50, centerY + 50, 100, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("§6Ваш баланс: §e" + balance + " VeCoin"),
                width / 2, height / 2 - 50, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }
}