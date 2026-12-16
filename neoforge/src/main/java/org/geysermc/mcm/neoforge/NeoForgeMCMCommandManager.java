package org.geysermc.mcm.neoforge;

import net.minecraft.commands.CommandSourceStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.geysermc.mcm.MCMCommandManager;
import org.geysermc.mcm.PermissionCheck;
import org.incendo.cloud.SenderMapper;
import org.incendo.cloud.execution.ExecutionCoordinator;

public class NeoForgeMCMCommandManager<S> extends MCMCommandManager<S> {
    public NeoForgeMCMCommandManager(ExecutionCoordinator<S> executionCoordinator, SenderMapper<CommandSourceStack, S> senderMapper, PermissionCheck<S> permissionCheck) {
        super(executionCoordinator, senderMapper, permissionCheck);

        NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent.class, event -> {
            NeoForgeMCMCommandManager.this.registerCommands(event.getDispatcher());
        });
    }
}
