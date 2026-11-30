package io.github.trimax.venta.engine.model.instance.implementation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.joml.Vector3f;
import org.joml.Vector3fc;

import io.github.trimax.venta.engine.model.common.math.Transform;
import io.github.trimax.venta.engine.model.instance.GroupInstance;
import io.github.trimax.venta.engine.model.instance.GroupMember;
import lombok.Getter;
import lombok.NonNull;

/**
 * A group of a scene: the place, angles and size that what is in it is measured from. It is not drawn.
 */
public final class GroupInstanceImplementation extends AbstractInstanceImplementation implements GroupInstance {
    @Getter
    private final Transform transform = new Transform();

    private final Set<AbstractInstanceImplementation> children = new LinkedHashSet<>();

    GroupInstanceImplementation(@NonNull final String name) {
        super(name);
    }

    @Override
    public Vector3fc getPosition() {
        return transform.getPosition();
    }

    @Override
    public Vector3fc getRotation() {
        return transform.getRotation();
    }

    @Override
    public Vector3fc getScale() {
        return transform.getScale();
    }

    @Override
    public Vector3f getWorldPosition() {
        return transform.getMatrix().getTranslation(new Vector3f());
    }

    @Override
    public void setPosition(@NonNull final Vector3fc position) {
        transform.setPosition(position);
    }

    @Override
    public void setRotation(@NonNull final Vector3fc angles) {
        transform.setRotation(angles);
    }

    @Override
    public void setScale(@NonNull final Vector3fc scale) {
        transform.setScale(scale);
    }

    @Override
    public List<GroupMember> getChildren() {
        final var members = new ArrayList<GroupMember>();
        for (final var child : children)
            if (child instanceof GroupMember member)
                members.add(member);

        return Collections.unmodifiableList(members);
    }

    @Override
    protected void relink() {
        transform.setParent(groupTransform());
    }

    /** Called by the instance that is put in this group */
    void addChild(final AbstractInstanceImplementation child) {
        children.add(child);
    }

    /** Called by the instance that is taken out of this group */
    void removeChild(final AbstractInstanceImplementation child) {
        children.remove(child);
    }

    /** What is in the group is in the scene itself again: used when the group is deleted */
    public void releaseChildren() {
        new ArrayList<>(children).forEach(child -> child.setGroup(null));
    }
}
