package com.vezun4ek.vecon;

import com.vezun4ek.vecon.command.EconomyCommands;
import com.vezun4ek.vecon.money.MoneyManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public class VeConMod implements ModInitializer {
    public static final String MOD_ID = "vecon";

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            MoneyManager.loadBalances(server);
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            EconomyCommands.register(dispatcher);
        });
    }
}