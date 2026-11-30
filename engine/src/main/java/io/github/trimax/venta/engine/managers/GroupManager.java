package io.github.trimax.venta.engine.managers;

import io.github.trimax.venta.engine.model.instance.GroupInstance;
import lombok.NonNull;

public interface GroupManager extends AbstractManager<GroupInstance> {
    /** Makes a group: in no group, at the place of the world, as big as the world */
    GroupInstance create(@NonNull final String name);

    /** Deletes the group; what was in it stays in the scene, in no group */
    void delete(@NonNull final GroupInstance instance);
}
