package io.github.trimax.venta.engine.model.instance.implementation;

import static org.junit.jupiter.api.Assertions.*;

import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

final class GroupInstanceTest {
    private static final float EPSILON = 1e-4f;

    private static void assertVector(final Vector3f expected, final Vector3f actual) {
        assertVector(expected, actual, "");
    }

    private static void assertVector(final Vector3f expected, final Vector3f actual, final String message) {
        assertEquals(expected.x, actual.x, EPSILON, message);
        assertEquals(expected.y, actual.y, EPSILON, message);
        assertEquals(expected.z, actual.z, EPSILON, message);
    }

    private static SceneInstanceImplementation scene() throws Exception {
        final var constructor = SceneInstanceImplementation.class.getDeclaredConstructor(String.class);
        constructor.setAccessible(true);
        return constructor.newInstance("scene");
    }

    @Test
    void testNewGroupIsInNoGroupAndHasNothingInIt() {
        final var group = TestObjects.group("Trees");

        assertNull(group.getGroup());
        assertTrue(group.getChildren().isEmpty());
        assertEquals("Trees", group.getName());
        assertVector(new Vector3f(), group.getWorldPosition());
    }

    @Test
    void testThingInAGroupIsInItsChildrenAndKnowsTheGroup() {
        final var group = TestObjects.group("Trees");
        final var object = TestObjects.object(null);

        object.setGroup(group);

        assertSame(group, object.getGroup());
        assertEquals(1, group.getChildren().size());
        assertSame(object, group.getChildren().getFirst());
    }

    @Test
    void testPlaceOfAnObjectInAGroupIsMeasuredFromTheGroup() {
        final var group = TestObjects.group("Camp");
        group.setPosition(new Vector3f(100.f, 0.f, 0.f));
        final var object = TestObjects.object(null);
        object.setPosition(new Vector3f(0.f, 3.f, 0.f));

        object.setGroup(group);

        assertVector(new Vector3f(100.f, 3.f, 0.f), object.getWorldPosition());
        assertVector(new Vector3f(0.f, 3.f, 0.f), new Vector3f(object.getPosition()), "The place that is set is still the local one");
        assertVector(new Vector3f(100.f, 3.f, 0.f), object.getTransform().getMatrix().getTranslation(new Vector3f()), "The matrix the renderers take is the world one");
    }

    @Test
    void testMovingAGroupMovesWhatIsInIt() {
        final var group = TestObjects.group("Camp");
        final var object = TestObjects.object(null);
        object.setGroup(group);

        group.setPosition(new Vector3f(0.f, 0.f, 9.f));

        assertVector(new Vector3f(0.f, 0.f, 9.f), object.getWorldPosition());
    }

    @Test
    void testLightInAGroupIsWhereTheGroupPutsItAndShinesWhereTheGroupTurnsIt() {
        final var group = TestObjects.group("Lamps");
        group.setPosition(new Vector3f(10.f, 0.f, 0.f));
        group.setRotation(new Vector3f(0.f, (float) Math.toRadians(90.0), 0.f));
        final var light = TestObjects.spot("Lamp", new Vector3f(1.f, 0.f, 0.f), new Vector3f(1.f, 0.f, 0.f), 10.f, 20.f, 30.f, false);

        light.setGroup(group);

        // A quarter turn round y takes x to -z, for a place and for a direction
        assertVector(new Vector3f(10.f, 0.f, -1.f), light.getWorldPosition());
        assertVector(new Vector3f(0.f, 0.f, -1.f), light.getWorldDirection());
        assertVector(new Vector3f(1.f, 0.f, 0.f), new Vector3f(light.getDirection()), "The direction that is set is the local one");
    }

    @Test
    void testLightInNoGroupIsInTheWorld() {
        final var light = TestObjects.light("Lamp", new Vector3f(1.f, 2.f, 3.f), 10.f, false);

        assertVector(new Vector3f(1.f, 2.f, 3.f), light.getWorldPosition());
        assertVector(new Vector3f(0.f, -1.f, 0.f), light.getWorldDirection());
        assertNotSame(light.getPosition(), light.getWorldPosition(), "A copy: the caller may change it");
    }

    @Test
    void testGroupsInGroupsAreMeasuredFromEachOther() {
        final var outer = TestObjects.group("Outer");
        outer.setPosition(new Vector3f(0.f, 10.f, 0.f));
        outer.setScale(new Vector3f(2.f));
        final var inner = TestObjects.group("Inner");
        inner.setPosition(new Vector3f(1.f, 0.f, 0.f));
        final var light = TestObjects.light("Lamp", new Vector3f(0.f, 0.f, 1.f), 10.f, false);

        inner.setGroup(outer);
        light.setGroup(inner);

        assertVector(new Vector3f(2.f, 10.f, 2.f), light.getWorldPosition());
        assertVector(new Vector3f(2.f, 10.f, 0.f), inner.getWorldPosition());
        assertSame(outer, inner.getGroup());
        assertEquals(1, outer.getChildren().size(), "Only what is in the group itself, not what is in the groups in it");
    }

    @Test
    void testGroupCanNotBeInItselfOrInWhatIsInIt() {
        final var outer = TestObjects.group("Outer");
        final var inner = TestObjects.group("Inner");
        inner.setGroup(outer);

        assertThrows(IllegalArgumentException.class, () -> outer.setGroup(outer));
        assertThrows(IllegalArgumentException.class, () -> outer.setGroup(inner));

        assertNull(outer.getGroup(), "A refused change changes nothing");
        assertEquals(1, outer.getChildren().size());
        assertTrue(inner.getChildren().isEmpty());
    }

    @Test
    void testThingMovedToAnotherGroupLeavesTheFirstOne() {
        final var first = TestObjects.group("First");
        final var second = TestObjects.group("Second");
        second.setPosition(new Vector3f(5.f, 0.f, 0.f));
        final var object = TestObjects.object(null);

        object.setGroup(first);
        object.setGroup(second);

        assertTrue(first.getChildren().isEmpty());
        assertEquals(1, second.getChildren().size());
        assertVector(new Vector3f(5.f, 0.f, 0.f), object.getWorldPosition());
    }

    @Test
    void testThingTakenOutOfAGroupIsInTheWorldAgain() {
        final var group = TestObjects.group("Camp");
        group.setPosition(new Vector3f(5.f, 0.f, 0.f));
        final var object = TestObjects.object(null);
        object.setGroup(group);

        object.setGroup(null);

        assertNull(object.getGroup());
        assertTrue(group.getChildren().isEmpty());
        assertVector(new Vector3f(), object.getWorldPosition());
    }

    @Test
    void testReleasingTheChildrenPutsThemInTheWorldAndKeepsTheirLocalPlaces() {
        final var group = TestObjects.group("Camp");
        group.setPosition(new Vector3f(5.f, 0.f, 0.f));
        final var object = TestObjects.object(null);
        object.setPosition(new Vector3f(0.f, 1.f, 0.f));
        object.setGroup(group);

        group.releaseChildren();

        assertNull(object.getGroup());
        assertTrue(group.getChildren().isEmpty());
        assertVector(new Vector3f(0.f, 1.f, 0.f), object.getWorldPosition());
    }

    @Test
    void testGroupIsAddedToASceneLikeAnyOtherThing() throws Exception {
        final var scene = scene();
        final var group = TestObjects.group("Camp");

        scene.add(group);

        assertTrue(scene.getGroups().contains(group));
        assertTrue(scene.contains(group));

        scene.remove(group);
        assertTrue(scene.getGroups().isEmpty());
    }

    @Test
    void testTakingAThingOutOfTheSceneKeepsItsGroup() throws Exception {
        // The studio takes the things after a new one out of the scene and puts them back: they must stay in their groups
        final var scene = scene();
        final var group = TestObjects.group("Camp");
        final var object = TestObjects.object(null);
        scene.add(group);
        scene.add(object);
        object.setGroup(group);

        scene.remove(object);
        scene.add(object);

        assertSame(group, object.getGroup());
    }

    @Test
    void testDetachingTheSceneFreesTheGroupsToo() throws Exception {
        final var scene = scene();
        final var group = TestObjects.group("Camp");
        scene.add(group);

        scene.detachAll();

        assertTrue(scene.getGroups().isEmpty());
        assertNull(group.getParent());
    }
}
