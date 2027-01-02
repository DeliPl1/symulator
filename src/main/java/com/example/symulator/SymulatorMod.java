package com.example.symulator;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;

public class SymulatorMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Opis.register();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) ->
            dispatcher.register(ClientCommandManager.literal("symulator").executes(ctx -> {
                var client = ctx.getSource().getClient();
                client.send(() -> client.setScreen(new EnchantScreen()));
                return 1;
            })));
    }
}
