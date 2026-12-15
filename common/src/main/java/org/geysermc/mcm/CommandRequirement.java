package org.geysermc.mcm;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSetSupplier;

import java.util.function.Predicate;

/**
 * Marks the permission check that cloud puts on a command node.
 * Minecraft 26.4 only accepts its own permission checks in the command tree,
 * so {@code CommandBoxMixin} converts this one with {@link #forContext()}.
 */
public record CommandRequirement(Predicate<CommandSourceStack> predicate) implements Predicate<CommandSourceStack> {
    @Override
    public boolean test(CommandSourceStack source) {
        return predicate.test(source);
    }

    /**
     * Creates the check that Minecraft uses when it builds the command list and suggestions for a player.
     */
    public <T extends PermissionSetSupplier> ContextCheck<T> forContext() {
        return new ContextCheck<>(predicate);
    }

    /**
     * Checks the requirement against a command tree context. Contexts without a player pass,
     * because cloud checks the permission again before it runs the command.
     */
    public record ContextCheck<T extends PermissionSetSupplier>(Predicate<CommandSourceStack> predicate)
            implements Predicate<T> {
        @Override
        public boolean test(T context) {
            return !(context instanceof SuggestionContext suggestionContext)
                    || !(suggestionContext.entity() instanceof ServerPlayer player)
                    || predicate.test(player.createCommandSourceStack());
        }
    }
}
