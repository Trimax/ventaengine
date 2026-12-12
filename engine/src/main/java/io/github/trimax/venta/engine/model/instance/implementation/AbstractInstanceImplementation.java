package io.github.trimax.venta.engine.model.instance.implementation;

import io.github.trimax.venta.engine.enums.DrawMode;
import org.joml.Matrix4f;

import io.github.trimax.venta.engine.model.common.math.Transform;
import io.github.trimax.venta.engine.model.instance.AbstractInstance;
import io.github.trimax.venta.engine.model.instance.GroupInstance;
import io.github.trimax.venta.engine.model.instance.GroupMember;
import io.github.trimax.venta.engine.utils.IdentifierUtil;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class AbstractInstanceImplementation implements AbstractInstance {
    private final String id = IdentifierUtil.generate(6);
    private final GizmoInstanceImplementation gizmo;
    private final String name;

    /**
     * How the instance is drawn: filled, as lines or as points. The things that are not drawn as a surface (a light, a sound) keep it
     * and ignore it.
     */
    private DrawMode drawMode = DrawMode.Polygon;

    /** The scene the instance has been added to, or null; an instance belongs to one scene at most */
    private SceneInstanceImplementation parent;

    /**
     * The group the instance is in, or null for the scene itself; only the instances that are a {@link GroupMember} expose it.
     */
    private GroupInstanceImplementation group;

    protected AbstractInstanceImplementation(final String name) {
        this(null, name);
    }

    public final GroupInstanceImplementation getGroup() {
        return group;
    }

    /**
     * Puts the instance in a group, or in the scene itself (null).
     *
     * @throws IllegalArgumentException when the group is not a group of the engine, or the instance is the group or is above it
     */
    public final void setGroup(final GroupInstance group) {
        if (group != null && !(group instanceof GroupInstanceImplementation))
            throw new IllegalArgumentException(group + " is not a group of the engine");

        final var next = (GroupInstanceImplementation) group;
        if (next == this.group)
            return;

        final var previous = this.group;
        this.group = next;

        try {
            relink();
        } catch (final RuntimeException exception) {
            // The change is refused (a group can't be in itself): everything is as it was
            this.group = previous;
            relink();
            throw exception;
        }

        if (previous != null)
            previous.removeChild(this);

        if (next != null)
            next.addChild(this);
    }

    /** Makes what the instance places by (its transform) follow the group it is in now; called when the group changes */
    protected void relink() {
    }

    /** The transform of the group the instance is in, null for none: what an instance with a transform makes its parent */
    protected final Transform groupTransform() {
        return group == null ? null : group.getTransform();
    }

    /** The matrix of the group the instance is in in the world, null for none */
    protected final Matrix4f groupMatrix() {
        return group == null ? null : group.getTransform().getMatrix();
    }

    public final SceneInstanceImplementation getParent() {
        return parent;
    }

    /**
     * Only scenes change it, keeping it consistent with their contents.
     * An instance belongs to one scene at most: its state (e.g. position) would otherwise change in all of them.
     * Null detaches the instance from its scene.
     */
    final void setParent(final SceneInstanceImplementation parent) {
        if (parent != null && this.parent != null && this.parent != parent)
            throw new IllegalStateException(String.format(
                    "%s is already in scene %s. Remove it from that scene first or create another instance from the same prefab",
                    this, this.parent.getName()));

        this.parent = parent;
    }

    /** Detaches the instance from its scene */
    final void removeParent() {
        setParent(null);
    }

    public final DrawMode getDrawMode() {
        return drawMode;
    }

    public final void setDrawMode(@NonNull final DrawMode drawMode) {
        this.drawMode = drawMode;
    }

    @Override
    public final String getID() {
        return id;
    }

    @Override
    public final String getName() {
        return name;
    }

    public final GizmoInstanceImplementation getGizmo() {
        return gizmo;
    }

    @Override
    public final String toString() {
        return String.format("%s-%s-%s", getClass().getSimpleName(), id, name);
    }
}
