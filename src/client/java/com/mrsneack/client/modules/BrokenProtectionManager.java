package com.mrsneack.client.modules;

import com.mrsneack.client.BrokenWarningsClient;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

public class BrokenProtectionManager {

    private final ItemDamageManager itemDamageManager = new ItemDamageManager();
    private static final DebugTraceManager traceManager = new DebugTraceManager();
    private int timer = 0;

    public void register() {
        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {

            MinecraftClient client = MinecraftClient.getInstance();

            if (client.player == null || client.world == null || client.interactionManager == null) {
                return ActionResult.PASS;
            }
            if (!BrokenWarningsClient.config.isBreakProtectionEnabled) {
                return ActionResult.PASS;
            }
            ItemStack heldItem = itemDamageManager.getHeldDamageableItem(client);
            if (heldItem.isEmpty()) {
                return ActionResult.PASS;
            }
            int durabilityPercentage = itemDamageManager.getDurabilityPercent(heldItem);
            int blockUsing = BrokenWarningsClient.config.stopDurabilityPercentage;
            if (durabilityPercentage < 0 || durabilityPercentage > blockUsing) {
                return ActionResult.PASS;
            }
            if(timer() <= 0){
                client.inGameHud.setTitleTicks(10, 20, 10);
                client.inGameHud.setTitle(ColorManager.color(Text.translatable("text.brokenwarnings.title"), BrokenWarningsClient.config.titleColor));
                client.player.playSound(SoundEvents.BLOCK_ANVIL_PLACE, 1.0f, 1.0f);
                timer = 20;
            }
            client.interactionManager.cancelBlockBreaking();
            traceManager.info("Block");

            return ActionResult.FAIL;
        });
    }
    private int timer() {
        if(timer > 0){timer--;}
        return timer;
    }
}
