package com.vezun4ek.vecon.client.screens;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class PayScreen extends Screen {

    private TextFieldWidget playerField;
    private TextFieldWidget amountField;

    public PayScreen() {
        super(Text.literal("Перевод VeCoin"));
    }

    @Override
    protected void init() {
        int x = this.width / 2 - 100;
        int y = this.height / 2 - 40;

        playerField = new TextFieldWidget(this.textRenderer, x, y, 200, 20, Text.literal("Имя игрока"));
        playerField.setMaxLength(16);
        playerField.setPlaceholder(Text.literal("Введите ник..."));

        amountField = new TextFieldWidget(this.textRenderer, x, y + 35, 200, 20, Text.literal("Сумма"));
        amountField.setMaxLength(10);
        amountField.setPlaceholder(Text.literal("100"));

        addDrawableChild(playerField);
        addDrawableChild(amountField);

        // Кнопка Перевести
        addDrawableChild(ButtonWidget.builder(Text.literal("§aПеревести"), button -> {
            String target = playerField.getText().trim();
            String amountStr = amountField.getText().trim();

            if (target.isEmpty() || amountStr.isEmpty()) {
                client.player.sendMessage(Text.literal("§cЗаполните все поля!"), false);
                return;
            }

            try {
                int amount = Integer.parseInt(amountStr);
                if (amount <= 0) throw new NumberFormatException();

                // Отправляем команду на сервер
                client.player.networkHandler.sendCommand("pay " + target + " " + amount);
                close();
            } catch (Exception e) {
                client.player.sendMessage(Text.literal("§cНеверная сумма!"), false);
            }
        }).dimensions(x, y + 75, 200, 20).build());

        // Кнопка Назад
        addDrawableChild(ButtonWidget.builder(Text.literal("Назад"), button ->
                        client.setScreen(new MoneyScreen()))
                .dimensions(x, y + 105, 200, 20).build());
    }
}