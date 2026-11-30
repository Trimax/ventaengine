package io.github.trimax.venta.studio.utils;

import static org.junit.jupiter.api.Assertions.*;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

final class WorldUtilTest {
    private static final float EPSILON = 1e-3f;

    private static void assertVector(final Vector3f expected, final Vector3f actual) {
        assertEquals(expected.x, actual.x, EPSILON);
        assertEquals(expected.y, actual.y, EPSILON);
        assertEquals(expected.z, actual.z, EPSILON);
    }

    private static Matrix4f matrix(final float x, final float y, final float z, final float ax, final float ay, final float az, final float sx, final float sy, final float sz) {
        return WorldUtil.compose(new Vector3f(x, y, z), new Vector3f(ax, ay, az), new Vector3f(sx, sy, sz));
    }

    @Test
    void testMatrixTakenApartAndPutTogetherIsTheSameMatrix() {
        final var original = matrix(1.f, -2.f, 3.f, 0.3f, -0.7f, 1.1f, 2.f, 3.f, 0.5f);

        final var local = WorldUtil.decompose(original);

        assertTrue(local.exact());
        assertVector(new Vector3f(1.f, -2.f, 3.f), local.position());
        assertVector(new Vector3f(2.f, 3.f, 0.5f), local.scale());
        assertTrue(WorldUtil.compose(local.position(), local.angles(), local.scale()).equals(original, EPSILON));
    }

    @Test
    void testAnglesAreTheOnesTheMatrixWasMadeWith() {
        final var local = WorldUtil.decompose(matrix(0.f, 0.f, 0.f, 0.2f, 0.4f, -0.6f, 1.f, 1.f, 1.f));

        assertVector(new Vector3f(0.2f, 0.4f, -0.6f), local.angles());
    }

    @Test
    void testThingKeepsItsPlaceInTheWorldWhenItGoesToAGroup() {
        final var world = matrix(5.f, 1.f, 2.f, 0.f, 0.5f, 0.f, 1.f, 1.f, 1.f);
        final var group = matrix(10.f, 0.f, 0.f, 0.f, 1.2f, 0.f, 2.f, 2.f, 2.f);

        final var local = WorldUtil.inGroup(world, group);

        assertTrue(local.exact());
        assertTrue(new Matrix4f(group).mul(WorldUtil.compose(local.position(), local.angles(), local.scale())).equals(world, EPSILON), "The group and the new numbers put it where it was");
    }

    @Test
    void testThingGoingToTheSceneItselfKeepsItsMatrix() {
        final var world = matrix(5.f, 1.f, 2.f, 0.1f, 0.2f, 0.3f, 1.f, 2.f, 3.f);

        final var local = WorldUtil.inGroup(world, null);

        assertTrue(WorldUtil.compose(local.position(), local.angles(), local.scale()).equals(world, EPSILON));
    }

    @Test
    void testThingThatLeavesAGroupGetsTheNumbersOfItsPlaceInTheWorld() {
        final var group = matrix(10.f, 0.f, 0.f, 0.f, 0.f, 0.f, 3.f, 3.f, 3.f);
        final var inGroup = matrix(1.f, 1.f, 0.f, 0.f, 0.f, 0.f, 1.f, 1.f, 1.f);
        final var world = new Matrix4f(group).mul(inGroup);

        final var local = WorldUtil.inGroup(world, null);

        assertVector(new Vector3f(13.f, 3.f, 0.f), local.position());
        assertVector(new Vector3f(3.f), local.scale());
    }

    @Test
    void testTurnedThingInAGroupThatIsScaledUnequallyCanNotBeKeptExactly() {
        final var group = matrix(0.f, 0.f, 0.f, 0.f, 0.f, 0.f, 1.f, 4.f, 1.f);
        final var world = matrix(0.f, 0.f, 0.f, 0.f, 0.f, 0.7f, 1.f, 1.f, 1.f);

        final var local = WorldUtil.inGroup(world, group);

        assertFalse(local.exact(), "A turn in a squeezed group is a shear");
    }

    @Test
    void testDirectionInAGroupPointsWhereTheWorldDirectionPoints() {
        final var group = matrix(0.f, 0.f, 0.f, 0.f, (float) Math.toRadians(90.0), 0.f, 1.f, 1.f, 1.f);

        // A quarter turn round y takes x to -z: to shine along -z in the world, the light shines along x in the group
        assertVector(new Vector3f(1.f, 0.f, 0.f), WorldUtil.directionInGroup(new Vector3f(0.f, 0.f, -1.f), group));
        assertVector(new Vector3f(0.f, -1.f, 0.f), WorldUtil.directionInGroup(new Vector3f(0.f, -1.f, 0.f), null));
    }

    @Test
    void testMirroredMatrixKeepsItsMirror() {
        final var mirrored = matrix(0.f, 0.f, 0.f, 0.f, 0.f, 0.f, -1.f, 1.f, 1.f);

        final var local = WorldUtil.decompose(mirrored);

        assertTrue(local.scale().x < 0.f);
        assertTrue(local.exact());
    }
}
