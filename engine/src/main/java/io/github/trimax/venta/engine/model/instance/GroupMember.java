package io.github.trimax.venta.engine.model.instance;

import org.joml.Vector3f;

/**
 * Something that can be in a group: a thing of a scene, or a group. What is in a group is placed from the group: its place, angles and
 * size are measured from it, and when the group moves, turns or grows, it does with it. What is in no group is in the scene itself.
 */
public interface GroupMember extends AbstractInstance {
    /** The group that this is in, null when it is in the scene itself */
    GroupInstance getGroup();

    /**
     * Puts this in a group, or (null) in the scene itself. The place, the angles and the size of this stay as they are, measured from the
     * new group: it is not where it was in the world, unless the caller makes it so.
     *
     * @throws IllegalArgumentException when the group is this one, or is in this one (a group can't be in itself)
     */
    void setGroup(GroupInstance group);

    /** Where this is in the world: its place is measured from the groups it is in */
    Vector3f getWorldPosition();
}
