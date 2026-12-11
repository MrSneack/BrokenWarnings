package com.mrsneack.client;

import com.mrsneack.client.modules.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class BrokenWarningsClient implements ClientModInitializer {

    private static final SaveManager saveManager = new SaveManager();
    public static final SaveManager.BrokenWarningsData config = saveManager.load();

    private final DebugTraceManager traceManager = new DebugTraceManager();
    private final NotificationsManager notificationManager = new NotificationsManager();
    private final StopDamageManager stopDamageManager = new StopDamageManager();

    @Override
    public void onInitializeClient() {
        if (config.debug) {
            traceManager.info("DEBUG ENABLED");
        }

        traceManager.info("Initialize client");

//        CommandManager.initialize();
//        traceManager.info("Registered client commands");
        traceManager.info("StopDamageManager init");
        stopDamageManager.init();

        ClientTickEvents.END_CLIENT_TICK.register(notificationManager::tick);
        ClientTickEvents.START_CLIENT_TICK.register(stopDamageManager::tick);
        traceManager.info("Registered durability notifications");
    }
}
