package com.mrsneack.client.modules;

import com.mrsneack.client.BrokenWarningsClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.jetbrains.annotations.NotNull;

public class NotificationsManager {
    private final ItemDamageManager itemDamageManager = new ItemDamageManager();

    private ItemStack trackedStack = ItemStack.EMPTY;
    private boolean warningSent;
    private boolean chatWarningSent;

    private static final DebugTraceManager traceManager = new DebugTraceManager();

    public void tick(@NotNull MinecraftClient client) {
        if (client.player == null || client.world == null) {
            reset();
            return;
        }

        ItemStack item = itemDamageManager.getHeldDamageableItem(client);
        if (item.isEmpty()) {
            reset();
            return;
        }

        if (item != trackedStack) {
            trackedStack = item;
            warningSent = false;
            chatWarningSent = false;
        }

        int durabilityPercentage = itemDamageManager.getDurabilityPercent(item);
        int warningThreshold = BrokenWarningsClient.config.durabilityPercentage;
        boolean notificationsEnabled = BrokenWarningsClient.config.isNotificationEnabled;

        if (durabilityPercentage >= 0 && durabilityPercentage <= warningThreshold && !warningSent && notificationsEnabled) {
            Text message = ColorManager.color(
                    Text.translatable(
                            "text.brokenwarnings.low_durability",
                            ColorManager.color(Text.translatable("text.brokenwarnings.attention"), BrokenWarningsClient.config.attentionColor),
                            item.getName(),
                            durabilityPercentage + "%"
                    ),
                    BrokenWarningsClient.config.warningColor
            );

            client.player.sendMessage(message, true);
            warningSent = true;
            traceManager.info(String.valueOf(durabilityPercentage));
        } else if (durabilityPercentage > warningThreshold) {
            warningSent = false;
        }

        int chatWarningThreshold = BrokenWarningsClient.config.chatMessageDurabilityPercentage;
        boolean chatEnabled = BrokenWarningsClient.config.isChatMessageEnabled;

        if (durabilityPercentage >= 0 && !chatWarningSent && durabilityPercentage <= chatWarningThreshold && chatEnabled) {
            Text message = Text.translatable(
                    "text.brokenwarnings.chat_low_durability",
                    ColorManager.color(Text.translatable("text.brokenwarnings.attention"), BrokenWarningsClient.config.attentionColor),
                    ColorManager.color(Text.literal(item.getName().getString()), BrokenWarningsClient.config.chatColor),
                    ColorManager.color(Text.literal(durabilityPercentage + "%"), BrokenWarningsClient.config.chatColor)
            );

            client.player.sendMessage(message, false);
            chatWarningSent = true;
            traceManager.info(String.valueOf(durabilityPercentage));
        } else if (durabilityPercentage > chatWarningThreshold) {
            chatWarningSent = false;
        }
    }

    private void reset() {
        trackedStack = ItemStack.EMPTY;
        chatWarningSent = false;
        warningSent = false;
    }
}
