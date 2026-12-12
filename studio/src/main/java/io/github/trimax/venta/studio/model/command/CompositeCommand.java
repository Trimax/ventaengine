package io.github.trimax.venta.studio.model.command;

import java.util.List;

import lombok.NonNull;

/**
 * Several commands that are one for the user: they are done in their order, and undone in the other one. Moving a thing into a group and
 * making the group are two changes of the file, and one step of the history.
 */
public final class CompositeCommand implements Command {
    private final List<Command> commands;
    private final String label;

    public CompositeCommand(@NonNull final String label, @NonNull final List<? extends Command> commands) {
        this.label = label;
        this.commands = List.copyOf(commands);
    }

    @Override
    public String label() {
        return label;
    }

    /** Whether there is nothing to do */
    public boolean isEmpty() {
        return commands.isEmpty();
    }

    /** Does the commands in their order; when one fails, the ones before it are undone and the failure goes on, so the scene is as it was */
    @Override
    public void execute() {
        var done = 0;
        try {
            for (final var command : commands) {
                command.execute();
                done++;
            }
        } catch (final RuntimeException exception) {
            for (int index = done - 1; index >= 0; index--) {
                try {
                    commands.get(index).revert();
                } catch (final RuntimeException again) {
                    exception.addSuppressed(again);
                }
            }

            throw exception;
        }
    }

    @Override
    public void revert() {
        for (int index = commands.size() - 1; index >= 0; index--)
            commands.get(index).revert();
    }
}
