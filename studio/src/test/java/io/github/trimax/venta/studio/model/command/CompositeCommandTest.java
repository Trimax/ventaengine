package io.github.trimax.venta.studio.model.command;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

final class CompositeCommandTest {
    private final List<String> log = new ArrayList<>();

    private Command command(final String name, final boolean fails) {
        return new Command() {
            @Override
            public String label() {
                return name;
            }

            @Override
            public void execute() {
                if (fails)
                    throw new IllegalStateException(name);

                log.add("+" + name);
            }

            @Override
            public void revert() {
                log.add("-" + name);
            }
        };
    }

    @Test
    void testCommandsAreDoneInTheirOrderAndUndoneInTheOther() {
        final var composite = new CompositeCommand("Group", List.of(command("a", false), command("b", false), command("c", false)));

        composite.execute();
        composite.revert();

        assertEquals(List.of("+a", "+b", "+c", "-c", "-b", "-a"), log);
        assertEquals("Group", composite.label());
    }

    @Test
    void testFailureUndoesWhatWasDoneAndGoesOn() {
        final var composite = new CompositeCommand("Group", List.of(command("a", false), command("b", false), command("c", true), command("d", false)));

        assertThrows(IllegalStateException.class, composite::execute);

        assertEquals(List.of("+a", "+b", "-b", "-a"), log, "The scene is as it was, and d was not tried");
    }

    @Test
    void testCompositeIsInTheHistoryAsOneStep() {
        final var history = new History();

        history.perform(new CompositeCommand("Group", List.of(command("a", false), command("b", false))));
        history.undo();

        assertFalse(history.canUndo(), "One undo took back both");
        assertTrue(history.canRedo());
    }

    @Test
    void testEmptyCompositeIsKnown() {
        assertTrue(new CompositeCommand("Nothing", List.of()).isEmpty());
        assertFalse(new CompositeCommand("Something", List.of(command("a", false))).isEmpty());
    }

    @Test
    void testCommandsAreNotMergedWithTheNext() {
        assertNull(new CompositeCommand("Group", List.of()).mergeKey());
    }
}
