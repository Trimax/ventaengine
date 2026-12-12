package io.github.trimax.venta.engine.model.instance.implementation;

import java.util.List;

import org.joml.Vector3f;

import io.github.trimax.venta.container.tree.Node;
import io.github.trimax.venta.engine.model.common.hierarchy.LodLevel;
import io.github.trimax.venta.engine.model.common.hierarchy.MeshReference;
import io.github.trimax.venta.engine.model.common.math.Transform;
import io.github.trimax.venta.engine.model.entity.implementation.MaterialEntityImplementation;
import io.github.trimax.venta.engine.model.entity.implementation.TestMeshes;
import io.github.trimax.venta.engine.model.prefabs.implementation.TestPrefabs;

/**
 * Objects for the tests of other packages: the constructors of the instances are not public.
 */
public final class TestObjects {
    private TestObjects() {
    }

    /** A model that is one mesh: a cube of the size 1 without a material of its own */
    public static Node<MeshReference> model() {
        return new Node<>("part", new MeshReference(TestMeshes.cube(1), null, new Transform()), List.of());
    }

    /** A level of detail that is a model of the size 1 */
    public static LodLevel level(final float screenSize) {
        return new LodLevel(model(), screenSize, false);
    }

    /** A level of detail that is a card turned to the camera */
    public static LodLevel card(final float screenSize) {
        return new LodLevel(model(), screenSize, true);
    }

    /** An object with a cube as the main model and levels of detail */
    public static ObjectInstanceImplementation object(final MaterialEntityImplementation material, final LodLevel... levels) {
        final var gizmo = new GizmoInstanceImplementation("gizmo", TestMeshes.program(), TestMeshes.cube(1),
                new Vector3f(), new Vector3f(), new Vector3f(1));

        return new ObjectInstanceImplementation("object", TestMeshes.program(), material, model(), List.of(levels), gizmo);
    }

    /**
     * A point light that is on.
     *
     * @param range       how far it reaches, 0 for a light without a range
     * @param castShadows whether it has a shadow map when it is near enough
     */
    public static LightInstanceImplementation light(final String name, final Vector3f position, final float range, final boolean castShadows) {
        final var gizmo = new GizmoInstanceImplementation("gizmo", TestMeshes.program(), TestMeshes.cube(1),
                new Vector3f(), new Vector3f(), new Vector3f(1));

        final var light = new LightInstanceImplementation(name, TestPrefabs.light(), gizmo);
        light.setPosition(position);
        light.setRange(range);
        light.setCastShadows(castShadows);

        return light;
    }

    /**
     * A spot light for the tests: a light with a cone, shining along a direction.
     *
     * @param range how far it reaches, 0 for a light without a range
     */
    public static LightInstanceImplementation spot(final String name, final Vector3f position, final Vector3f direction,
                                                   final float innerAngle, final float outerAngle, final float range, final boolean castShadows) {
        final var light = light(name, position, range, castShadows);
        light.setCone(new io.github.trimax.venta.engine.model.common.shared.Cone(innerAngle, outerAngle));
        light.setDirection(direction);

        return light;
    }

    /** A group that is in the world and in no group */
    public static GroupInstanceImplementation group(final String name) {
        return new GroupInstanceImplementation(name);
    }
}
