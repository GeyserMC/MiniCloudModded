package org.geysermc.mcm.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import org.geysermc.mcm.MiniCloudModded;

public final class MiniCloudModdedFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> {
            MiniCloudModded.registerCommands(dispatcher);
        });
    }
}
