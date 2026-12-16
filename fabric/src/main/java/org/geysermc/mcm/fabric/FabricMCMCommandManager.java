package org.geysermc.mcm.fabric;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.permission.v1.PermissionNode;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.Permission;
import org.geysermc.mcm.MCMCommandManager;
import org.incendo.cloud.SenderMapper;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.jspecify.annotations.NonNull;

public class FabricMCMCommandManager<S> extends MCMCommandManager<S> {
    public FabricMCMCommandManager(ExecutionCoordinator<S> executionCoordinator, SenderMapper<CommandSourceStack, S> senderMapper) {
        super(executionCoordinator, senderMapper);

        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> {
            FabricMCMCommandManager.this.registerCommands(dispatcher);
        });
    }

    @Override
    public boolean hasPermission(@NonNull S sender, @NonNull String permission) {
        if (permission.isEmpty()) {
            return true;
        }
        final CommandSourceStack source = this.senderMapper().reverse(sender);
        if (source.isPlayer()) {
            // FIXME any permission without a . will use the default namespace, not entirely sure how to handle this
            return Boolean.TRUE.equals(source.getPlayer().checkPermission(PermissionNode.of(
                    Identifier.parse(permission.replaceFirst("\\.", ":")
                            .replace(".", "/"))
            )));
        }

        // noinspection ConstantConditions - vanilla annotations are lying
        if (source.getServer() == null) {
            // Handle 1.21.11 quirk, this is a best effort impl. for 'restricted' checking...
            // If necessary we could use Mixin to allow explicitly setting the flag.
            return false;
        }

        return source.permissions().hasPermission(
                new Permission.HasCommandLevel(source.getServer().operatorUserPermissions().level())
        );
    }
}
