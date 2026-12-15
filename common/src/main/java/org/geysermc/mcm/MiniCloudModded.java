package org.geysermc.mcm;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.SenderMapper;
import org.incendo.cloud.execution.ExecutionCoordinator;

import java.util.ArrayList;
import java.util.List;

public class MiniCloudModded {
    private static final List<MCMCommandManager<?>> MANAGERS = new ArrayList<>();

    public static <S> CommandManager<S> register(ExecutionCoordinator<S> executionCoordinator, SenderMapper<CommandSourceStack, S> senderMapper, PermissionCheck<S> permissionCheck) {
        MCMCommandManager<S> commandManager = new MCMCommandManager<>(executionCoordinator, senderMapper, permissionCheck);

        MANAGERS.add(commandManager);

        return commandManager;
    }

    public static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        MANAGERS.forEach(manager -> manager.registerCommands(dispatcher));
    }
}
