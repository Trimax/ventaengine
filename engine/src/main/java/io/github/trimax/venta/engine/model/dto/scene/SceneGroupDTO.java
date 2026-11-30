package io.github.trimax.venta.engine.model.dto.scene;

import org.joml.Vector3f;

import lombok.NonNull;

/**
 * A group of a scene: the place, angles and size that the things in it are measured from. The things and the groups name the group
 * they are in by its name ({@code parent}); what names none is in the scene itself.
 *
 * @param name     what the group is called, the things name it
 * @param position the place of the group, in the group it is in; the origin when it is not set
 * @param angles   the angles of the group (radians), none when it is not set
 * @param scale    the size of the group, 1 when it is not set
 * @param parent   the name of the group this one is in, null for none
 */
public record SceneGroupDTO(@NonNull String name,
                            Vector3f position,
                            Vector3f angles,
                            Vector3f scale,
                            String parent) {
}
