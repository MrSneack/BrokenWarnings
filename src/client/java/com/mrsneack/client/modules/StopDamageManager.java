package com.mrsneack.client.modules;

import com.mrsneack.client.BrokenWarningsClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import org.jetbrains.annotations.NotNull;

public class StopDamageManager {
    private final ItemDamageManager itemDamageManager = new ItemDamageManager();
    private static final DebugTraceManager traceManager = new DebugTraceManager();
    private int feedbackCooldown = 0;

    public void init() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.inGameHud != null) {
            client.inGameHud.setTitleTicks(10, 20, 10);
        }
    }

    public void tick(@NotNull MinecraftClient client) {
        if (client.player == null || client.world == null || client.interactionManager == null) {
            return;
        }
        if (feedbackCooldown > 0) {
            feedbackCooldown--;
        }
        if (!BrokenWarningsClient.config.isBlockEnabled) {
            return;
        }
        ItemStack heldItem = itemDamageManager.getHeldDamageableItem(client);
        if (heldItem.isEmpty()) {
            return;
        }
        int durabilityPercentage = itemDamageManager.getDurabilityPercent(heldItem);
        int blockUsing = BrokenWarningsClient.config.stopDurabilityPercentage;
        if (durabilityPercentage < 0 || durabilityPercentage > blockUsing) {
            return;
        }
        if (!client.interactionManager.isBreakingBlock()) {
            return;
        }
        client.interactionManager.cancelBlockBreaking();
        if (feedbackCooldown == 0) {
            client.inGameHud.setTitle(ColorManager.color(Text.translatable("text.brokenwarnings.title"), BrokenWarningsClient.config.titleColor));
            client.player.playSound(SoundEvents.BLOCK_ANVIL_PLACE, 1.0f, 1.0f);
            feedbackCooldown = 20;
            traceManager.info("Block");
        }
    }
}
