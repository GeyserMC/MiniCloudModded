package org.geysermc.mcm.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.geysermc.mcm.MiniCloudModded;

@Mod("minicloudmodded")
public final class MiniCloudModdedNeoForge {
    public MiniCloudModdedNeoForge(IEventBus modEventBus) {
        modEventBus.addListener(this::registerCommands);
    }

    private void registerCommands(RegisterCommandsEvent event) {
        MiniCloudModded.registerCommands(event.getDispatcher());
    }
}
