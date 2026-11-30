package io.github.trimax.venta.engine.model.common.math;

import static org.junit.jupiter.api.Assertions.*;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

final class TransformHierarchyTest {
    private static final float EPSILON = 1e-4f;

    private static Vector3f at(final Transform transform, final float x, final float y, final float z) {
        return transform.getMatrix().transformPosition(new Vector3f(x, y, z));
    }

    private static void assertVector(final Vector3f expected, final Vector3f actual) {
        assertVector(expected, actual, "");
    }

    private static void assertVector(final Vector3f expected, final Vector3f actual, final String message) {
        assertEquals(expected.x, actual.x, EPSILON, message);
        assertEquals(expected.y, actual.y, EPSILON, message);
        assertEquals(expected.z, actual.z, EPSILON, message);
    }

    @Test
    void testTransformWithoutAParentIsInTheWorld() {
        final var transform = new Transform();
        transform.setPosition(new Vector3f(1.f, 2.f, 3.f));

        assertVector(new Vector3f(1.f, 2.f, 3.f), at(transform, 0.f, 0.f, 0.f));
        assertSame(transform.getLocalMatrix(), transform.getMatrix(), "Nothing is above it: the matrix is the local one");
    }

    @Test
    void testPlaceOfAThingInAGroupIsMeasuredFromTheGroup() {
        final var group = new Transform();
        group.setPosition(new Vector3f(10.f, 0.f, 0.f));
        final var thing = new Transform();
        thing.setPosition(new Vector3f(0.f, 2.f, 0.f));
        thing.setParent(group);

        assertVector(new Vector3f(10.f, 2.f, 0.f), at(thing, 0.f, 0.f, 0.f));
        assertVector(new Vector3f(0.f, 2.f, 0.f), thing.getPosition(), "The place of the thing is still the local one");
    }

    @Test
    void testTurnedGroupTurnsTheThingsInIt() {
        final var group = new Transform();
        group.setRotation(new Vector3f(0.f, (float) Math.toRadians(90.0), 0.f));
        final var thing = new Transform();
        thing.setPosition(new Vector3f(1.f, 0.f, 0.f));
        thing.setParent(group);

        // A quarter turn round y takes x to -z
        assertVector(new Vector3f(0.f, 0.f, -1.f), at(thing, 0.f, 0.f, 0.f));
    }

    @Test
    void testScaleOfAGroupScalesThePlacesAndTheSizesOfTheThingsInIt() {
        final var group = new Transform();
        group.setScale(new Vector3f(2.f));
        final var thing = new Transform();
        thing.setPosition(new Vector3f(1.f, 0.f, 0.f));
        thing.setScale(new Vector3f(3.f));
        thing.setParent(group);

        assertVector(new Vector3f(2.f, 0.f, 0.f), at(thing, 0.f, 0.f, 0.f));
        assertVector(new Vector3f(2.f + 6.f, 0.f, 0.f), at(thing, 1.f, 0.f, 0.f), "A point one unit from the thing is six units from it in the world");
    }

    @Test
    void testGroupsInGroupsAreMultipliedInOrder() {
        final var outer = new Transform();
        outer.setPosition(new Vector3f(0.f, 5.f, 0.f));
        outer.setScale(new Vector3f(2.f));
        final var inner = new Transform();
        inner.setPosition(new Vector3f(1.f, 0.f, 0.f));
        inner.setParent(outer);
        final var thing = new Transform();
        thing.setPosition(new Vector3f(0.f, 0.f, 1.f));
        thing.setParent(inner);

        assertVector(new Vector3f(2.f, 5.f, 2.f), at(thing, 0.f, 0.f, 0.f));

        final var expected = new Matrix4f(outer.getLocalMatrix()).mul(inner.getLocalMatrix()).mul(thing.getLocalMatrix());
        assertTrue(expected.equals(thing.getMatrix(), EPSILON));
    }

    @Test
    void testChangeOfAGroupIsSeenByTheThingsInItWithoutAskingThemToChange() {
        final var group = new Transform();
        final var thing = new Transform();
        thing.setParent(group);
        assertVector(new Vector3f(0.f), at(thing, 0.f, 0.f, 0.f));

        group.setPosition(new Vector3f(4.f, 0.f, 0.f));

        assertVector(new Vector3f(4.f, 0.f, 0.f), at(thing, 0.f, 0.f, 0.f));
    }

    @Test
    void testChangeOfAGroupHighUpIsSeenAtTheBottom() {
        final var top = new Transform();
        final var middle = new Transform();
        final var bottom = new Transform();
        middle.setParent(top);
        bottom.setParent(middle);
        assertVector(new Vector3f(0.f), at(bottom, 0.f, 0.f, 0.f));

        top.move(new Vector3f(0.f, 7.f, 0.f));

        assertVector(new Vector3f(0.f, 7.f, 0.f), at(bottom, 0.f, 0.f, 0.f));
    }

    @Test
    void testMatrixIsNotMadeAgainWhenNothingChanged() {
        final var group = new Transform();
        final var thing = new Transform();
        thing.setParent(group);

        final var first = thing.getMatrix();
        first.m30(99.f);

        assertEquals(99.f, thing.getMatrix().m30(), "Nothing changed: the matrix that was made is the one that is given");
    }

    @Test
    void testThingTakenOutOfAGroupIsInTheWorldAgain() {
        final var group = new Transform();
        group.setPosition(new Vector3f(5.f, 0.f, 0.f));
        final var thing = new Transform();
        thing.setParent(group);
        assertVector(new Vector3f(5.f, 0.f, 0.f), at(thing, 0.f, 0.f, 0.f));

        thing.setParent(null);

        assertVector(new Vector3f(0.f), at(thing, 0.f, 0.f, 0.f));
        assertNull(thing.getParent());
    }

    @Test
    void testMovingAThingToAnotherGroupChangesItsWorldPlace() {
        final var first = new Transform();
        first.setPosition(new Vector3f(1.f, 0.f, 0.f));
        final var second = new Transform();
        second.setPosition(new Vector3f(0.f, 0.f, 8.f));
        final var thing = new Transform();

        thing.setParent(first);
        assertVector(new Vector3f(1.f, 0.f, 0.f), at(thing, 0.f, 0.f, 0.f));
        thing.setParent(second);
        assertVector(new Vector3f(0.f, 0.f, 8.f), at(thing, 0.f, 0.f, 0.f));
    }

    @Test
    void testGroupCanNotBeInItselfOrInWhatIsInIt() {
        final var outer = new Transform();
        final var inner = new Transform();
        inner.setParent(outer);

        assertThrows(IllegalArgumentException.class, () -> outer.setParent(outer));
        assertThrows(IllegalArgumentException.class, () -> outer.setParent(inner));
        assertNull(outer.getParent(), "A refused change changes nothing");
    }

    @Test
    void testCopyOfATransformIsNotInTheGroupOfTheOriginal() {
        final var group = new Transform();
        group.setPosition(new Vector3f(3.f, 0.f, 0.f));
        final var thing = new Transform();
        thing.setPosition(new Vector3f(1.f, 0.f, 0.f));
        thing.setParent(group);

        final var copy = new Transform(thing);

        assertNull(copy.getParent());
        assertVector(new Vector3f(1.f, 0.f, 0.f), at(copy, 0.f, 0.f, 0.f));
    }
}
