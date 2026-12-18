package com.mrsneack.client.modules;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mrsneack.client.BrokenWarningsClient;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.text.Text;

public final class CommandManager {

    private CommandManager() {
    }

    public static void initialize() {
        ClientCommandRegistrationCallback.EVENT.register((commandDispatcher, commandRegistryAccess) -> {
            commandDispatcher.register(register("brokenwarnings"));
            commandDispatcher.register(register("bw"));
        });
    }

    private static Text getInfo() {
        return ColorManager.color(Text.translatable("text.brokenwarnings.commands.info"), "#3BEDA3");
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> register(String command) {
        return ClientCommandManager.literal(command)

                // Информация о командах
                .executes(context -> {
                    context.getSource().sendFeedback(getInfo());
                    return 1;
                })

                // Break Protection
                .then(ClientCommandManager.literal("breakprotection").then(ClientCommandManager.argument("enabled", BoolArgumentType.bool()).executes(context -> {

                    boolean enabled = BoolArgumentType.getBool(context, "enabled");

                    BrokenWarningsClient.config.isBreakProtectionEnabled = enabled;

                    SaveManager saveManager = new SaveManager();
                    saveManager.save();

                    context.getSource().sendFeedback(Text.translatable(enabled
                            ? "text.brokenwarnings.commands.breakprotection.enabled"
                            : "text.brokenwarnings.commands.breakprotection.disabled"));

                    return 1;
                })));
    }
}
