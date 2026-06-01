package com.vezun4ek.vecon.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.vezun4ek.vecon.client.screens.MoneyScreen;
import com.vezun4ek.vecon.client.screens.OpEconomyScreen;
import com.vezun4ek.vecon.money.MoneyManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import static net.minecraft.server.command.CommandManager.*;

public class EconomyCommands {

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {

        // /money — открыть главное меню
        dispatcher.register(literal("money")
                .executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        player.sendMessage(Text.literal("§aОткрывается меню VeCoin..."), false);
                        // Открываем клиентский экран
                        player.getServer().execute(() -> {
                            // Простой способ — отправляем сообщение, игрок может нажать /money menu, но лучше использовать Packet
                            // Для упрощения сейчас используем клиентскую сторону
                        });
                    }
                    return 1;
                }));

        // /money menu — открыть GUI
        dispatcher.register(literal("money")
                .then(literal("menu")
                        .executes(context -> {
                            ServerPlayerEntity player = context.getSource().getPlayer();
                            if (player != null) {
                                // Открываем экран на клиенте (через сеть)
                                player.networkHandler.sendPacket(
                                        new net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket(
                                                0, net.minecraft.screen.ScreenHandlerType.GENERIC_9X1, Text.literal("VeCoin Menu")));
                                // Лучше использовать ClientPlayConnectionEvents или Custom Payload в будущем
                            }
                            return 1;
                        })));

        // /pay <игрок> <сумма>
        dispatcher.register(literal("pay")
                .then(argument("player", StringArgumentType.word())
                        .then(argument("amount", IntegerArgumentType.integer(1))
                                .executes(context -> {
                                    ServerPlayerEntity sender = context.getSource().getPlayer();
                                    String targetName = StringArgumentType.getString(context, "player");
                                    int amount = IntegerArgumentType.getInteger(context, "amount");

                                    ServerPlayerEntity target = context.getSource().getServer().getPlayerManager().getPlayer(targetName);

                                    if (target == null) {
                                        sender.sendMessage(Text.literal("§cИгрок не найден!"), false);
                                        return 0;
                                    }

                                    if (MoneyManager.removeBalance(sender.getUuid(), amount)) {
                                        MoneyManager.addBalance(target.getUuid(), amount);
                                        sender.sendMessage(Text.literal("§aВы перевели " + amount + " VeCoin игроку " + targetName), false);
                                        target.sendMessage(Text.literal("§aВам перевели " + amount + " VeCoin от " + sender.getName().getString()), false);
                                    } else {
                                        sender.sendMessage(Text.literal("§cНедостаточно средств!"), false);
                                    }
                                    return 1;
                                }))));

        // /eco — только для OP
        dispatcher.register(literal("eco")
                .requires(source -> source.hasPermissionLevel(2))
                .executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayer();
                    if (player != null) {
                        player.sendMessage(Text.literal("§6Открывается OP меню VeCoin..."), false);
                    }
                    return 1;
                })
                .then(literal("add")
                        .then(argument("player", StringArgumentType.word())
                                .then(argument("amount", IntegerArgumentType.integer(1))
                                        .executes(context -> executeEcoAction(context, "add")))))
                .then(literal("remove")
                        .then(argument("player", StringArgumentType.word())
                                .then(argument("amount", IntegerArgumentType.integer(1))
                                        .executes(context -> executeEcoAction(context, "remove")))))
                .then(literal("set")
                        .then(argument("player", StringArgumentType.word())
                                .then(argument("amount", IntegerArgumentType.integer(0))
                                        .executes(context -> executeEcoAction(context, "set")))))
        );
    }

    private static int executeEcoAction(com.mojang.brigadier.context.CommandContext<ServerCommandSource> context, String action) {
        ServerPlayerEntity sender = context.getSource().getPlayer();
        String targetName = StringArgumentType.getString(context, "player");
        int amount = IntegerArgumentType.getInteger(context, "amount");

        ServerPlayerEntity target = context.getSource().getServer().getPlayerManager().getPlayer(targetName);

        if (target == null) {
            sender.sendMessage(Text.literal("§cИгрок не найден!"), false);
            return 0;
        }

        switch (action) {
            case "add" -> {
                MoneyManager.addBalance(target.getUuid(), amount);
                sender.sendMessage(Text.literal("§aДобавлено " + amount + " VeCoin игроку " + targetName), false);
            }
            case "remove" -> {
                if (MoneyManager.removeBalance(target.getUuid(), amount)) {
                    sender.sendMessage(Text.literal("§aСнято " + amount + " VeCoin у игрока " + targetName), false);
                } else {
                    sender.sendMessage(Text.literal("§cНедостаточно средств у игрока!"), false);
                }
            }
            case "set" -> {
                MoneyManager.setBalance(target.getUuid(), amount);
                sender.sendMessage(Text.literal("§aБаланс игрока " + targetName + " установлен на " + amount + " VeCoin"), false);
            }
        }
        return 1;
    }
}