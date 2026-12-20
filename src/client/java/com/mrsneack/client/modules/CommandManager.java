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
        return Text.empty().append(ColorManager.gradient(Text.translatable("text.brokenwarnings.mod_name"), "#FF3400", "#FF7200")).append(ColorManager.color(Text.translatable("text.brokenwarnings.commands.info"), "#FF5D00")).append(ColorManager.color(Text.translatable("text.brokenwarnings.commands.info_2"), "#66DB5F"));
    }

    private static Text getStatus(boolean enabled) {
        return enabled ? ColorManager.color(Text.translatable("text.brokenwarnings.enabled"), "#00FF26") : ColorManager.color(Text.translatable("text.brokenwarnings.disabled"), "#FF0015");
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> register(String command) {
        return ClientCommandManager.literal(command)

                // Информация о командах
                .executes(context -> {
                    context.getSource().sendFeedback(getInfo());
                    return 1;
                })

                // Break Protection
                .then(ClientCommandManager.literal("BreakProtection").then(ClientCommandManager.argument("enabled", BoolArgumentType.bool()).executes(context -> {

                    boolean enabled = BoolArgumentType.getBool(context, "enabled");

                    BrokenWarningsClient.config.isBreakProtectionEnabled = enabled;

                    BrokenWarningsClient.saveManager.save();

                    Text toggleText = ColorManager.color(Text.translatable("text.brokenwarnings.commands.breakprotection.toggle"), "#FF5D00");
                    Text value = getStatus(enabled);

                    context.getSource().sendFeedback(Text.empty().append(toggleText).append(value));

                    return 1;
                })));
    }
}
