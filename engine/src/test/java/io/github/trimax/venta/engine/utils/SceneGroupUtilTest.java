package io.github.trimax.venta.engine.utils;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import io.github.trimax.venta.engine.model.common.scene.SceneGroup;
import io.github.trimax.venta.engine.model.dto.SceneDTO;

final class SceneGroupUtilTest {
    private static SceneGroup group(final String name, final String parent) {
        return new SceneGroup(name, null, null, null, parent);
    }

    @Test
    void testGroupsThatAreInEachOtherInATreeAreFine() {
        assertDoesNotThrow(() -> SceneGroupUtil.validate(List.of(group("Camp", null), group("Tents", "Camp"), group("Fire", "Camp"), group("Logs", "Fire"))));
        assertDoesNotThrow(() -> SceneGroupUtil.validate(List.of()));
    }

    @Test
    void testGroupThatIsListedBeforeItsParentIsFine() {
        assertDoesNotThrow(() -> SceneGroupUtil.validate(List.of(group("Logs", "Fire"), group("Fire", null))));
    }

    @Test
    void testTwoGroupsWithTheSameNameAreRefusedWithTheName() {
        final var exception = assertThrows(IllegalArgumentException.class, () -> SceneGroupUtil.validate(List.of(group("Camp", null), group("Camp", null))));

        assertTrue(exception.getMessage().contains("`Camp`"));
    }

    @Test
    void testGroupInAGroupThatIsNotThereIsRefusedWithBothNames() {
        final var exception = assertThrows(IllegalArgumentException.class, () -> SceneGroupUtil.validate(List.of(group("Tents", "Camp"))));

        assertTrue(exception.getMessage().contains("`Tents`") && exception.getMessage().contains("`Camp`"));
    }

    @Test
    void testGroupInItselfIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> SceneGroupUtil.validate(List.of(group("Camp", "Camp"))));
    }

    @Test
    void testGroupsInEachOtherInACircleAreRefused() {
        final var exception = assertThrows(IllegalArgumentException.class,
                () -> SceneGroupUtil.validate(List.of(group("A", "B"), group("B", "C"), group("C", "A"), group("Free", null))));

        assertTrue(exception.getMessage().contains("circle"));
    }

    @Test
    void testSceneFileWithGroupsIsRead() {
        final var scene = ParsingUtil.asObject("""
                {
                  "groups": [
                    {"name": "Camp", "position": {"x": 1, "y": 2, "z": 3}},
                    {"name": "Tents", "parent": "Camp", "angles": {"x": 0, "y": 1, "z": 0}, "scale": {"x": 2, "y": 2, "z": 2}}
                  ],
                  "objects": [
                    {"name": "Chest", "object": "chest.json", "position": {"x": 0, "y": 0, "z": 0}, "angles": {"x": 0, "y": 0, "z": 0}, "scale": {"x": 1, "y": 1, "z": 1}, "parent": "Tents"},
                    {"name": "Palm", "object": "palm.json", "position": {"x": 0, "y": 0, "z": 0}, "angles": {"x": 0, "y": 0, "z": 0}, "scale": {"x": 1, "y": 1, "z": 1}}
                  ],
                  "lights": [{"name": "Lamp", "light": "lamp.json", "position": {"x": 0, "y": 0, "z": 0}, "parent": "Camp"}]
                }
                """, SceneDTO.class);

        assertEquals(2, scene.groups().size());
        assertEquals("Camp", scene.groups().get(1).parent());
        assertNull(scene.groups().getFirst().parent());
        assertEquals(1.f, scene.groups().getFirst().position().x());
        assertEquals("Tents", scene.objects().get(0).parent());
        assertNull(scene.objects().get(1).parent());
        assertEquals("Camp", scene.lights().getFirst().parent());
    }

    @Test
    void testSceneFileWithoutGroupsIsReadAsBefore() {
        final var scene = ParsingUtil.asObject("{\"objects\": []}", SceneDTO.class);

        assertNull(scene.groups());
    }
}
