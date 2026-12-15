package org.geysermc.mcm;

import org.incendo.cloud.permission.Permission;

public interface PermissionCheck<S> {
    boolean hasPermission(S sender, Permission permission);
}
