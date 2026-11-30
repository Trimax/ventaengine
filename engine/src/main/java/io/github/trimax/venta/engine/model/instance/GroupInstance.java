package io.github.trimax.venta.engine.model.instance;

import java.util.List;

import org.joml.Vector3fc;

import lombok.NonNull;

/**
 * A node of a scene that has things in it: lights, objects, other groups. It has no shape of its own. The things in it are placed from
 * it, so moving a group moves all of them.
 */
public interface GroupInstance extends GroupMember {
    Vector3fc getPosition();

    Vector3fc getRotation();

    Vector3fc getScale();

    void setPosition(@NonNull final Vector3fc position);

    void setRotation(@NonNull final Vector3fc angles);

    void setScale(@NonNull final Vector3fc scale);

    /** What is in the group, in the order it was put in: the things and the groups, not what is in the groups in it */
    List<? extends GroupMember> getChildren();
}
