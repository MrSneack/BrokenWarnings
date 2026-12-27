package com.mrsneack.client.modules;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mrsneack.client.BrokenWarningsClient;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.text.Text;

import java.awt.*;

public final class CommandManager {

    private CommandManager() {
    }

    public static void initialize() {
        ClientCommandRegistrationCallback.EVENT.register((commandDispatcher, commandRegistryAccess) -> {
            commandDispatcher.register(register("BrokenWarnings"));
            commandDispatcher.register(register("Bw"));
        });
    }

    private static Text getInfo() {
        String name_hex_from = BrokenWarningsClient.config.mod_name_from;
        String name_hex_to = BrokenWarningsClient.config.mod_name_to;
        String command_hex = BrokenWarningsClient.config.commands;
        String info_1_hex = BrokenWarningsClient.config.info_1;
        String info_2_hex = BrokenWarningsClient.config.info_2;
        String info_3_hex = BrokenWarningsClient.config.info_3;
        return Text.empty().append(ColorManager.gradient(Text.translatable("text.brokenwarnings.mod_name"), name_hex_from, name_hex_to)).append(ColorManager.color(Text.translatable("text.brokenwarnings.commands.info"), command_hex)).append(ColorManager.color(Text.translatable("text.brokenwarnings.commands.info_2"), info_1_hex)).append(ColorManager.color(Text.translatable("text.brokenwarnings.commands.info_3"),info_2_hex));
    }

    private static Text getStatus(boolean enabled) {
        String en_hex = BrokenWarningsClient.config.enabled_text;
        String dis_hex = BrokenWarningsClient.config.disabled_text;
        return enabled ? ColorManager.color(Text.translatable("text.brokenwarnings.enabled"), en_hex) : ColorManager.color(Text.translatable("text.brokenwarnings.disabled"), dis_hex);
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> register(String command) {
        return ClientCommandManager.literal(command)

                // Информация о командах
                .executes(context -> {
                    context.getSource().sendFeedback(getInfo());
                    return 1;
                })
                // Chat notifications
                .then(ClientCommandManager.literal("ChatNotifications").then(ClientCommandManager.argument("enabled", BoolArgumentType.bool()).executes(context -> {
                    boolean enabled = BoolArgumentType.getBool(context, "enabled");
                    BrokenWarningsClient.config.isChatMessageEnabled = enabled;
                    BrokenWarningsClient.saveManager.save();

                    String hex_output = BrokenWarningsClient.config.chatCommandOutput;
                    Text toggleText = ColorManager.color(Text.translatable("text.brokenwarnings.commands.chat_notifications.toggle"), hex_output);
                    Text value = getStatus(enabled);

                    context.getSource().sendFeedback(Text.empty().append(toggleText).append(value));
                    return 1;
                })))
                // Break Protection
                .then(ClientCommandManager.literal("BreakProtection").then(ClientCommandManager.argument("enabled", BoolArgumentType.bool()).executes(context -> {
                    boolean enabled = BoolArgumentType.getBool(context, "enabled");
                    BrokenWarningsClient.config.isBreakProtectionEnabled = enabled;
                    BrokenWarningsClient.saveManager.save();

                    String hex_output = BrokenWarningsClient.config.brokenProtectionCommandOutput;
                    Text toggleText = ColorManager.color(Text.translatable("text.brokenwarnings.commands.breakprotection.toggle"), hex_output);
                    Text value = getStatus(enabled);

                    context.getSource().sendFeedback(Text.empty().append(toggleText).append(value));
                    return 1;
                })));
    }
}
