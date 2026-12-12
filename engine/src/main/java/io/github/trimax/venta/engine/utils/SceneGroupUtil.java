package io.github.trimax.venta.engine.utils;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import io.github.trimax.venta.engine.model.common.scene.SceneGroup;
import lombok.NonNull;
import lombok.experimental.UtilityClass;

/**
 * Checks the groups of a scene file before anything is made of them: the names are not shared, every group that is named is there, and
 * the groups are not in each other in a circle. A scene that is wrong is refused with the group that is wrong named.
 */
@UtilityClass
public final class SceneGroupUtil {
    /**
     * Checks the groups of a scene.
     *
     * @throws IllegalArgumentException when two groups have a name, a group is in one that is not there, or a group is in itself (directly or
     *                                  through the groups it is in)
     */
    public void validate(@NonNull final List<SceneGroup> groups) {
        final var parents = new HashMap<String, String>();
        for (final var group : groups) {
            if (parents.containsKey(group.getName()))
                throw new IllegalArgumentException(String.format("Two groups of the scene are called `%s`", group.getName()));

            parents.put(group.getName(), group.getParent());
        }

        for (final var group : groups) {
            if (group.getParent() != null && !parents.containsKey(group.getParent()))
                throw new IllegalArgumentException(String.format("The group `%s` is in the group `%s`, which the scene doesn't have", group.getName(), group.getParent()));
        }

        for (final var name : parents.keySet())
            checkCircle(name, parents);
    }

    /** Walks up from a group: a group that is met twice is in itself */
    private void checkCircle(final String start, final Map<String, String> parents) {
        final var met = new HashSet<String>();

        for (var name = start; name != null; name = parents.get(name))
            if (!met.add(name))
                throw new IllegalArgumentException(String.format("The group `%s` is in itself: the groups are in each other in a circle", start));
    }
}
