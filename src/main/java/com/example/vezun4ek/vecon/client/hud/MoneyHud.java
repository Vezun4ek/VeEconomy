package com.vezun4ek.vecon.client.hud;

import com.vezun4ek.vecon.money.MoneyManager;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public class MoneyHud implements HudRenderCallback {

    @Override
    public void onHudRender(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        long balance = MoneyManager.getBalance(client.player.getUuid());
        Text text = Text.literal("§6" + balance + " §eVeCoin");

        TextRenderer renderer = client.textRenderer;
        int x = 10;
        int y = client.getWindow().getScaledHeight() - 22;

        // Полупрозрачный фон
        context.fill(x - 5, y - 4, x + renderer.getWidth(text) + 8, y + 15, 0x88000000);
        context.drawText(renderer, text, x, y, 0xFFFFFF, true);
    }
}