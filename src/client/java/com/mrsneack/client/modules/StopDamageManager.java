package com.mrsneack.client.modules;

import com.mrsneack.client.BrokenWarningsClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class StopDamageManager {
    private ItemStack item = ItemStack.EMPTY;
    private boolean blocking = false;
    private final ItemDamageManager itemDamageManager = new  ItemDamageManager();

    private static final DebugTraceManager traceManager = new DebugTraceManager();

    public void tick(@NotNull MinecraftClient client){
        if(client.player == null || client.world == null) {
            return;
        }
        ItemStack heldItem = itemDamageManager.getHeldDamageableItem(client);
        if (heldItem.isEmpty()) {
            reset();
            return;
        }

        if (heldItem != item) {
            item = heldItem;
            blocking = false;
        }

        boolean blockEnabled = BrokenWarningsClient.config.isBlockEnabled;
        int blockUsing = BrokenWarningsClient.config.stopDurabilityPercentage;
        int durabilityPercentage = itemDamageManager.getDurabilityPercent(item);

        if(!blockEnabled) {
            blocking = false;
        }
        if (durabilityPercentage >= 0 && durabilityPercentage <= blockUsing && blockEnabled && !blocking) {
            blocking = true;
            traceManager.info("Block");

        } else if (durabilityPercentage > blockUsing) {
            blocking = false;
        }
    }
    private void reset() {
        item =  ItemStack.EMPTY;
        blocking = false;
    }
}
