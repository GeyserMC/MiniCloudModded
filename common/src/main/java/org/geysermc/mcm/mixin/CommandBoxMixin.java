package org.geysermc.mcm.mixin;

import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.commands.CommandBox;
import net.minecraft.server.permissions.PermissionSetSupplier;
import org.geysermc.mcm.CommandRequirement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

/**
 * Lets the command tree keep cloud's permission checks, similar to how Paper keeps plugin requirements.
 * Without this, Minecraft rejects every requirement that is not one of its own permission checks.
 */
@Mixin(CommandBox.class)
public class CommandBoxMixin {
    @SuppressWarnings("unchecked")
    @Inject(method = "convertNodePermissionCheck", at = @At("HEAD"), cancellable = true)
    private static <T extends PermissionSetSupplier> void mcm$convertCommandRequirement(
            Predicate<? extends PermissionSetSupplier> original,
            CallbackInfoReturnable<Predicate<T>> cir) {
        if (original instanceof CommandRequirement requirement) {
            cir.setReturnValue(requirement.forContext());
        } else if (original instanceof CommandRequirement.ContextCheck<?> check) {
            // NeoForge converts nodes that were already converted
            cir.setReturnValue((Predicate<T>) check);
        }
    }

    @SuppressWarnings("unchecked")
    @Inject(method = "canNodeRun", at = @At("HEAD"), cancellable = true)
    private static void mcm$checkCommandRequirement(
            CommandNode<? extends PermissionSetSupplier> node,
            PermissionSetSupplier context,
            CallbackInfoReturnable<Boolean> cir) {
        if (node.getRequirement() instanceof CommandRequirement.ContextCheck<?> check) {
            cir.setReturnValue(((CommandRequirement.ContextCheck<PermissionSetSupplier>) check).test(context));
        }
    }
}
