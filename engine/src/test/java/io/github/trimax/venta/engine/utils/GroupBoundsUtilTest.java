package io.github.trimax.venta.engine.utils;

import static org.junit.jupiter.api.Assertions.*;

import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import io.github.trimax.venta.engine.model.instance.implementation.TestObjects;

final class GroupBoundsUtilTest {
    private static final float EPSILON = 1e-3f;

    @Test
    void testGroupWithNothingInItHoldsASmallBoxRoundItsPlace() {
        final var group = TestObjects.group("Empty");
        group.setPosition(new Vector3f(10.f, 2.f, 0.f));

        final var box = GroupBoundsUtil.of(group);

        assertEquals(10.f - GroupBoundsUtil.POINT_RADIUS, box.min().x, EPSILON);
        assertEquals(2.f + GroupBoundsUtil.POINT_RADIUS, box.max().y, EPSILON);
    }

    @Test
    void testBoxHoldsTheObjectsOfTheGroupWhereTheGroupPutsThem() {
        final var group = TestObjects.group("Camp");
        group.setPosition(new Vector3f(100.f, 0.f, 0.f));
        final var object = TestObjects.object(null);
        object.setPosition(new Vector3f(0.f, 5.f, 0.f));
        object.setGroup(group);

        final var box = GroupBoundsUtil.of(group);

        // The model is a cube of the size 1 round the origin
        assertEquals(99.5f, box.min().x, EPSILON);
        assertEquals(100.5f, box.max().x, EPSILON);
        assertEquals(4.5f, box.min().y, EPSILON);
        assertEquals(5.5f, box.max().y, EPSILON);
    }

    @Test
    void testBoxGrowsWithAScaledGroup() {
        final var group = TestObjects.group("Camp");
        group.setScale(new Vector3f(4.f));
        final var object = TestObjects.object(null);
        object.setGroup(group);

        final var box = GroupBoundsUtil.of(group);

        assertEquals(-2.f, box.min().x, EPSILON);
        assertEquals(2.f, box.max().z, EPSILON);
    }

    @Test
    void testBoxHoldsEverythingInGroupsInTheGroupAndThingsWithoutAShape() {
        final var outer = TestObjects.group("Outer");
        final var inner = TestObjects.group("Inner");
        inner.setPosition(new Vector3f(0.f, 0.f, 20.f));
        inner.setGroup(outer);
        final var light = TestObjects.light("Lamp", new Vector3f(-30.f, 0.f, 0.f), 10.f, false);
        light.setGroup(inner);

        final var box = GroupBoundsUtil.of(outer);

        assertEquals(-30.f - GroupBoundsUtil.POINT_RADIUS, box.min().x, EPSILON);
        assertEquals(20.f + GroupBoundsUtil.POINT_RADIUS, box.max().z, EPSILON);
    }

    @Test
    void testBoxOfTheInnerGroupDoesNotHoldWhatIsOnlyInTheOuterOne() {
        final var outer = TestObjects.group("Outer");
        final var inner = TestObjects.group("Inner");
        inner.setGroup(outer);
        final var far = TestObjects.object(null);
        far.setPosition(new Vector3f(1000.f, 0.f, 0.f));
        far.setGroup(outer);

        assertTrue(GroupBoundsUtil.of(inner).max().x < 1.f);
        assertTrue(GroupBoundsUtil.of(outer).max().x > 999.f);
    }
}
