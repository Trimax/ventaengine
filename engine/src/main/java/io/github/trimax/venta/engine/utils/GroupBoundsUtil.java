package io.github.trimax.venta.engine.utils;

import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import io.github.trimax.venta.engine.model.common.geo.BoundingBox;
import io.github.trimax.venta.engine.model.instance.GroupInstance;
import io.github.trimax.venta.engine.model.instance.GroupMember;
import io.github.trimax.venta.engine.model.instance.implementation.ObjectInstanceImplementation;
import io.github.trimax.venta.engine.model.instance.implementation.TerrainSurfaceInstanceImplementation;
import io.github.trimax.venta.engine.model.instance.implementation.WaterSurfaceInstanceImplementation;
import lombok.NonNull;
import lombok.experimental.UtilityClass;

/**
 * The box in the world that holds everything that is in a group at any depth, for an editor to frame the group with.
 */
@UtilityClass
public final class GroupBoundsUtil {
    /** A thing that has no shape (a light, a sound) holds this much room round its place, and so does a group with nothing in it (meters) */
    public static final float POINT_RADIUS = 0.3f;

    /**
     * The box of a group in the world, aligned with the axes of the world.
     *
     * @return the box; a small one round the place of the group when there is nothing in it
     */
    public BoundingBox of(@NonNull final GroupInstance group) {
        final var min = new Vector3f(Float.POSITIVE_INFINITY);
        final var max = new Vector3f(Float.NEGATIVE_INFINITY);

        add(group, min, max);

        if (min.x > max.x) {
            final var place = group.getWorldPosition();
            min.set(place).sub(POINT_RADIUS, POINT_RADIUS, POINT_RADIUS);
            max.set(place).add(POINT_RADIUS, POINT_RADIUS, POINT_RADIUS);
        }

        return new BoundingBox(min, max);
    }

    private void add(final GroupInstance group, final Vector3f min, final Vector3f max) {
        for (final var child : group.getChildren())
            switch (child) {
                case GroupInstance inner -> add(inner, min, max);
                case ObjectInstanceImplementation object -> corners(object.getBox(), object.getTransform().getMatrix(), min, max);
                case TerrainSurfaceInstanceImplementation terrain -> corners(GroundUtil.box(terrain), terrain.getTransform().getMatrix(), min, max);
                case WaterSurfaceInstanceImplementation water -> corners(GroundUtil.box(water), water.getTransform().getMatrix(), min, max);
                case GroupMember member -> around(member.getWorldPosition(), min, max);
            }
    }

    private void corners(final BoundingBox box, final Matrix4fc matrix, final Vector3f min, final Vector3f max) {
        for (int corner = 0; corner < 8; corner++) {
            final var point = matrix.transformPosition(new Vector3f(
                    (corner & 1) == 0 ? box.min().x : box.max().x,
                    (corner & 2) == 0 ? box.min().y : box.max().y,
                    (corner & 4) == 0 ? box.min().z : box.max().z));

            min.min(point);
            max.max(point);
        }
    }

    private void around(final Vector3fc place, final Vector3f min, final Vector3f max) {
        min.min(new Vector3f(place).sub(POINT_RADIUS, POINT_RADIUS, POINT_RADIUS));
        max.max(new Vector3f(place).add(POINT_RADIUS, POINT_RADIUS, POINT_RADIUS));
    }
}
