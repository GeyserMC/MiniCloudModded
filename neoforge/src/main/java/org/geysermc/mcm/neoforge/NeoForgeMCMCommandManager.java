package org.geysermc.mcm.neoforge;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.permissions.Permission;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.server.permission.PermissionAPI;
import net.neoforged.neoforge.server.permission.nodes.PermissionNode;
import net.neoforged.neoforge.server.permission.nodes.PermissionTypes;
import org.geysermc.mcm.MCMCommandManager;
import org.incendo.cloud.SenderMapper;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.ExecutionException;

public class NeoForgeMCMCommandManager<S> extends MCMCommandManager<S> {
    private final Cache<String, PermissionNode<Boolean>> permissionNodeCache = CacheBuilder.newBuilder().maximumSize(100).build();

    public NeoForgeMCMCommandManager(ExecutionCoordinator<S> executionCoordinator, SenderMapper<CommandSourceStack, S> senderMapper) {
        super(executionCoordinator, senderMapper);

        NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent.class, event -> {
            NeoForgeMCMCommandManager.this.registerCommands(event.getDispatcher());
        });
    }

    @Override
    public boolean hasPermission(@NonNull S sender, @org.checkerframework.checker.nullness.qual.NonNull String permission) {
        if (permission.isEmpty()) {
            return true;
        }
        final CommandSourceStack source = this.senderMapper().reverse(sender);
        if (source.isPlayer()) {
            final PermissionNode<Boolean> node;
            try {
                node = permissionNodeCache.get(permission, () -> (PermissionNode<Boolean>) PermissionAPI.getRegisteredNodes().stream()
                        .filter(n -> n.getNodeName().equals(permission) && n.getType() == PermissionTypes.BOOLEAN)
                        .findFirst()
                        .orElse(null));
            } catch (CacheLoader.InvalidCacheLoadException e) {
                return false; // The permission is not registered
            } catch (ExecutionException e) {
                throw new RuntimeException("Exception location permission node " + permission, e);
            }
            return PermissionAPI.getPermission(source.getPlayer(), node);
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
