package com.vezun4ek.vecon.money;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.WorldSavePath;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MoneyManager {
    public static final String CURRENCY_NAME = "VeCoin";

    private static final Map<UUID, Long> balances = new HashMap<>();
    private static long defaultStartingBalance = 0;
    private static MinecraftServer server;
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private static final String SAVE_DIR = "vecon";
    private static final String SAVE_FILE = "balances.json";

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, srv) -> {
            server = srv;
            balances.putIfAbsent(handler.player.getUuid(), defaultStartingBalance);
        });

        ServerLifecycleEvents.SERVER_STOPPING.register(srv -> saveBalances());
    }

    public static long getBalance(UUID uuid) {
        return balances.getOrDefault(uuid, defaultStartingBalance);
    }

    public static void setBalance(UUID uuid, long amount) {
        balances.put(uuid, Math.max(0, amount));
        saveBalances();
    }

    public static boolean addBalance(UUID uuid, long amount) {
        if (amount <= 0) return false;
        setBalance(uuid, getBalance(uuid) + amount);
        return true;
    }

    public static boolean removeBalance(UUID uuid, long amount) {
        if (amount <= 0) return false;
        long current = getBalance(uuid);
        if (current < amount) return false;
        setBalance(uuid, current - amount);
        return true;
    }

    public static void setDefaultStartingBalance(long amount) {
        defaultStartingBalance = Math.max(0, amount);
    }

    public static long getDefaultStartingBalance() {
        return defaultStartingBalance;
    }

    private static Path getSavePath() {
        if (server == null) return null;
        Path worldDir = server.getSavePath(WorldSavePath.ROOT);
        Path dir = worldDir.resolve(SAVE_DIR);
        if (!Files.exists(dir)) {
            try { Files.createDirectories(dir); } catch (IOException e) { e.printStackTrace(); }
        }
        return dir.resolve(SAVE_FILE);
    }

    private static void saveBalances() {
        Path path = getSavePath();
        if (path == null) return;

        try (Writer writer = new FileWriter(path.toFile())) {
            gson.toJson(balances, writer);
        } catch (IOException e) {
            System.err.println("[VeCon] Не удалось сохранить балансы!");
            e.printStackTrace();
        }
    }

    public static void loadBalances(MinecraftServer srv) {
        server = srv;
        Path path = getSavePath();
        if (path == null || !Files.exists(path)) return;

        try (Reader reader = new FileReader(path.toFile())) {
            Type type = new TypeToken<Map<UUID, Long>>(){}.getType();
            Map<UUID, Long> loaded = gson.fromJson(reader, type);
            if (loaded != null) {
                balances.clear();
                balances.putAll(loaded);
            }
        } catch (IOException e) {
            System.err.println("[VeCon] Не удалось загрузить балансы!");
            e.printStackTrace();
        }
    }
}