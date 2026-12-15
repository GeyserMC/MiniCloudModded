package org.geysermc.mcm;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import net.minecraft.commands.CommandSourceStack;
import org.incendo.cloud.Command;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.SenderMapper;
import org.incendo.cloud.SenderMapperHolder;
import org.incendo.cloud.brigadier.BrigadierManagerHolder;
import org.incendo.cloud.brigadier.CloudBrigadierCommand;
import org.incendo.cloud.brigadier.CloudBrigadierManager;
import org.incendo.cloud.brigadier.suggestion.TooltipSuggestion;
import org.incendo.cloud.brigadier.util.BrigadierUtil;
import org.incendo.cloud.component.CommandComponent;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.permission.Permission;
import org.incendo.cloud.suggestion.SuggestionFactory;
import org.jspecify.annotations.NonNull;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class MCMCommandManager<S> extends CommandManager<S>
        implements BrigadierManagerHolder<S, CommandSourceStack>,
        SenderMapperHolder<CommandSourceStack, S> {
    private final SenderMapper<CommandSourceStack, S> senderMapper;
    private final CloudBrigadierManager<S, CommandSourceStack> brigadierManager;
    private final SuggestionFactory<S, ? extends TooltipSuggestion> suggestionFactory;
    private final PermissionCheck<S> permissionCheck;
    private final Set<Command<S>> commands;

    public MCMCommandManager(ExecutionCoordinator<S> executionCoordinator,
                             SenderMapper<CommandSourceStack, S> senderMapper,
                             PermissionCheck<S> permissionCheck) {
        this(executionCoordinator, senderMapper, permissionCheck, ConcurrentHashMap.newKeySet());
    }

    private MCMCommandManager(ExecutionCoordinator<S> executionCoordinator,
                              SenderMapper<CommandSourceStack, S> senderMapper,
                              PermissionCheck<S> permissionCheck,
                              Set<Command<S>> commands) {
        super(executionCoordinator, commands::add);
        this.senderMapper = senderMapper;
        this.permissionCheck = permissionCheck;
        this.commands = commands;
        this.suggestionFactory = super.suggestionFactory().mapped(TooltipSuggestion::tooltipSuggestion);
        this.brigadierManager = new CloudBrigadierManager<>(this, senderMapper);
    }

    /**
     * Adds all registered commands and their aliases to the root of the dispatcher.
     */
    public void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        RootCommandNode<CommandSourceStack> root = dispatcher.getRoot();
        for (Command<S> command : commands) {
            CommandComponent<S> component = command.rootComponent();
            CommandNode<CommandSourceStack> node = CommandNodeConverter.convert(brigadierManager.literalBrigadierNodeFactory().createNode(
                    component.name(),
                    command,
                    new CloudBrigadierCommand<>(this, brigadierManager)
            ));

            root.addChild(node);
            for (String alias : component.alternativeAliases()) {
                root.addChild(BrigadierUtil.buildRedirect(alias, node));
            }
        }
    }

    @Override
    public boolean hasPermission(@NonNull S sender, String permission) {
        return permission.isEmpty() || permissionCheck.hasPermission(sender, Permission.of(permission));
    }

    @Override
    public @NonNull SenderMapper<CommandSourceStack, S> senderMapper() {
        return senderMapper;
    }

    @Override
    public @NonNull SuggestionFactory<S, ? extends TooltipSuggestion> suggestionFactory() {
        return suggestionFactory;
    }

    @Override
    public boolean hasBrigadierManager() {
        return true;
    }

    @Override
    public @NonNull CloudBrigadierManager<S, CommandSourceStack> brigadierManager() {
        return brigadierManager;
    }
}
