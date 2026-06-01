package com.vezun4ek.vecon.client.screens;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class OpEconomyScreen extends Screen {

    public OpEconomyScreen() {
        super(Text.literal("§6VeCoin — Админ Панель"));
    }

    @Override
    protected void init() {
        int x = this.width / 2 - 100;
        int y = this.height / 2 - 70;

        addDrawableChild(ButtonWidget.builder(Text.literal("§aДобавить VeCoin"), button ->
                        client.setScreen(new OpModifyScreen("add")))
                .dimensions(x, y, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("§cСнять VeCoin"), button ->
                        client.setScreen(new OpModifyScreen("remove")))
                .dimensions(x, y + 30, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("§eУстановить баланс"), button ->
                        client.setScreen(new OpModifyScreen("set")))
                .dimensions(x, y + 60, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), button -> close())
                .dimensions(x, y + 110, 200, 20).build());
    }
}