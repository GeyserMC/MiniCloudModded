package org.geysermc.mcm.fabric;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import org.geysermc.mcm.MCMCommandManager;
import org.geysermc.mcm.PermissionCheck;
import org.incendo.cloud.SenderMapper;
import org.incendo.cloud.execution.ExecutionCoordinator;

public class FabricMCMCommandManager<S> extends MCMCommandManager<S> {
    public FabricMCMCommandManager(ExecutionCoordinator<S> executionCoordinator, SenderMapper<CommandSourceStack, S> senderMapper, PermissionCheck<S> permissionCheck) {
        super(executionCoordinator, senderMapper, permissionCheck);

        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> {
            FabricMCMCommandManager.this.registerCommands(dispatcher);
        });
    }
}
