package com.vezun4ek.vecon.client.screens;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class OpModifyScreen extends Screen {

    private final String action; // "add", "remove", "set"
    private TextFieldWidget playerField;
    private TextFieldWidget amountField;

    public OpModifyScreen(String action) {
        super(Text.literal("VeCoin — Операция"));
        this.action = action;
    }

    @Override
    protected void init() {
        int x = this.width / 2 - 100;
        int y = this.height / 2 - 50;

        playerField = new TextFieldWidget(textRenderer, x, y, 200, 20, Text.literal("Имя игрока"));
        amountField = new TextFieldWidget(textRenderer, x, y + 35, 200, 20, Text.literal("Сумма"));

        addDrawableChild(playerField);
        addDrawableChild(amountField);

        String buttonTitle = switch (action) {
            case "add" -> "§aДобавить";
            case "remove" -> "§cСнять";
            case "set" -> "§eУстановить";
            default -> "Выполнить";
        };

        addDrawableChild(ButtonWidget.builder(Text.literal(buttonTitle), button -> {
            String target = playerField.getText().trim();
            String amountStr = amountField.getText().trim();

            if (target.isEmpty() || amountStr.isEmpty()) return;

            try {
                int amount = Integer.parseInt(amountStr);
                client.player.networkHandler.sendCommand("eco " + action + " " + target + " " + amount);
                close();
            } catch (Exception ignored) {}
        }).dimensions(x, y + 75, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Назад"), button ->
                        client.setScreen(new OpEconomyScreen()))
                .dimensions(x, y + 105, 200, 20).build());
    }
}