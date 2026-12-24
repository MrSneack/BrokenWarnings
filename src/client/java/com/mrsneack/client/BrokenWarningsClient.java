package com.mrsneack.client;

import com.mrsneack.client.modules.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class BrokenWarningsClient implements ClientModInitializer {

    public static final SaveManager saveManager = new SaveManager();
    public static final SaveManager.BrokenWarningsData config = saveManager.load();

    private final DebugTraceManager traceManager = new DebugTraceManager();
    private final NotificationsManager notificationManager = new NotificationsManager();
    public static final BreakProtectionManager breakProtectionManager = new BreakProtectionManager();
    private static final KeyBindManager keyBindManager = new KeyBindManager();

    @Override
    public void onInitializeClient() {
        if (config.debug) traceManager.info("DEBUG ENABLED");

        traceManager.info("Initialize client");

        CommandManager.initialize();
        traceManager.info("Registered client commands");

        traceManager.info("Break Protection register");
        breakProtectionManager.register();

        traceManager.info("Registered durability notifications");
        ClientTickEvents.END_CLIENT_TICK.register(notificationManager::tick);

        traceManager.info("Init keybind manager");
        keyBindManager.init();
    }
}
