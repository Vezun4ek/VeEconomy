package com.vezun4ek.vecon;

import com.vezun4ek.vecon.client.hud.MoneyHud;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public class VeConClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register(new MoneyHud());
    }
}