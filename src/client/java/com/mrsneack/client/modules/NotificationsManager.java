package com.mrsneack.client.modules;

import com.mrsneack.client.BrokenWarningsClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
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
        }

        int durabilityPercentage = itemDamageManager.getDurabilityPercent(item);
        int warningThreshold = BrokenWarningsClient.config.durabilityPercentage;
        boolean notificationsEnabled = BrokenWarningsClient.config.isNotificationEnabled;

        if (durabilityPercentage >= 0 && durabilityPercentage <= warningThreshold && !warningSent &&  notificationsEnabled) {
            Text message = Text.translatable(
                    "text.brokenwarnings.low_durability",
                    Text.translatable("text.brokenwarnings.attention").formatted(Formatting.DARK_RED),
                    item.getName(),
                    durabilityPercentage + "%"
            ).formatted(Formatting.GOLD);

            client.player.sendMessage(message, true);
            warningSent = true;
            traceManager.info(String.valueOf(durabilityPercentage));
        } else if (durabilityPercentage > warningThreshold) {
            warningSent = false;
        }

        int chatWarningThreshold = BrokenWarningsClient.config.chatMessageDurabilityPercentage;
        boolean chatEnabled = BrokenWarningsClient.config.isChatMessageEnabled;

        if(durabilityPercentage >= 0 && !chatWarningSent && durabilityPercentage <= chatWarningThreshold && chatEnabled) {
            Text message = Text.translatable("text.brokenwarnings.chat_low_durability", Text.translatable("text.brokenwarnings.attention").formatted(Formatting.RED), Text.literal(item.getName().getString()).formatted(Formatting.YELLOW), Text.literal(durabilityPercentage + "%").formatted(Formatting.YELLOW));

            client.player.sendMessage(message, false);
            chatWarningSent = true;
            traceManager.info(String.valueOf(durabilityPercentage));
        } 
    }

    private void reset() {
        trackedStack = ItemStack.EMPTY;
        chatWarningSent = false;
        warningSent = false;
    }
}
