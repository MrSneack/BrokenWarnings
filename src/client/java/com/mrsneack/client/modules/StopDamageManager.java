package com.mrsneack.client.modules;

import net.minecraft.client.MinecraftClient;

public class StopDamageManager {
    public StopDamageManager() {}
    public void tick(MinecraftClient client) {
        if(client.player == null || client.world == null) {
            return;
        }

    }
}
