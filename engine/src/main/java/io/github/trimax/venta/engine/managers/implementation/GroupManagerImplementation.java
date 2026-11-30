package io.github.trimax.venta.engine.managers.implementation;

import io.github.trimax.venta.container.annotations.Component;
import io.github.trimax.venta.engine.managers.GroupManager;
import io.github.trimax.venta.engine.model.instance.GroupInstance;
import io.github.trimax.venta.engine.model.instance.implementation.Abettor;
import io.github.trimax.venta.engine.model.instance.implementation.GroupInstanceImplementation;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public final class GroupManagerImplementation
        extends AbstractManagerImplementation<GroupInstanceImplementation, GroupInstance>
        implements GroupManager {
    private final Abettor abettor;

    @Override
    public GroupInstance create(@NonNull final String name) {
        return store(abettor.createGroup(name));
    }

    @Override
    public void delete(@NonNull final GroupInstance instance) {
        if (instance instanceof GroupInstanceImplementation group)
            super.delete(group);
    }

    @Override
    protected void destroy(final GroupInstanceImplementation group) {
        log.info("Destroying group {} ({})", group.getID(), group.getName());

        // What was in the group is not deleted with it, and must not keep pointing at a group that is gone
        group.releaseChildren();
        group.setGroup(null);
    }
}
