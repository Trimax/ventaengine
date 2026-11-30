package io.github.trimax.venta.studio.utils;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import io.github.trimax.venta.studio.model.document.SceneDocument;
import io.github.trimax.venta.studio.model.outline.OutlineKind;
import io.github.trimax.venta.studio.utils.GroupTreeUtil.Member;

final class GroupTreeUtilTest {
    private static final String SCENE = """
            {
              "groups": [
                {"name": "Camp"},
                {"name": "Tents", "parent": "Camp"},
                {"name": "Lonely"},
                {"name": "Small", "parent": "Tents"}
              ],
              "objects": [
                {"name": "Chest", "object": "chest.json", "position": {"x": 0, "y": 0, "z": 0}, "angles": {"x": 0, "y": 0, "z": 0}, "scale": {"x": 1, "y": 1, "z": 1}, "parent": "Small"},
                {"name": "Palm", "object": "palm.json", "position": {"x": 0, "y": 0, "z": 0}, "angles": {"x": 0, "y": 0, "z": 0}, "scale": {"x": 1, "y": 1, "z": 1}}
              ],
              "lights": [{"name": "Lamp", "light": "lamp.json", "position": {"x": 0, "y": 5, "z": 0}, "parent": "Camp"}]
            }
            """;

    private final SceneDocument document = new SceneDocument("s.json", SCENE);

    @Test
    void testWhatIsDirectlyInAGroupIsListedGroupsFirst() {
        assertEquals(List.of(new Member(OutlineKind.Group, 1), new Member(OutlineKind.Light, 0)), GroupTreeUtil.childrenOf(document, "Camp"));
        assertEquals(List.of(new Member(OutlineKind.Group, 0), new Member(OutlineKind.Group, 2), new Member(OutlineKind.Object, 1)), GroupTreeUtil.childrenOf(document, null),
                "What is in no group");
        assertTrue(GroupTreeUtil.childrenOf(document, "Lonely").isEmpty());
    }

    @Test
    void testSubtreeHasEverythingUnderAGroupAtAnyDepth() {
        final var subtree = GroupTreeUtil.subtree(document, 0);

        assertEquals(List.of(new Member(OutlineKind.Group, 1), new Member(OutlineKind.Group, 3), new Member(OutlineKind.Object, 0), new Member(OutlineKind.Light, 0)), subtree,
                "A group comes before what is in it");
        assertTrue(GroupTreeUtil.subtree(document, 2).isEmpty());
    }

    @Test
    void testGroupCanNotBePutInItselfOrInWhatIsInIt() {
        assertFalse(GroupTreeUtil.canPut(document, OutlineKind.Group, 0, 0), "Camp in Camp");
        assertFalse(GroupTreeUtil.canPut(document, OutlineKind.Group, 0, 3), "Camp in Small, which is in Tents, which is in Camp");
        assertTrue(GroupTreeUtil.canPut(document, OutlineKind.Group, 3, 0), "Small in Camp is fine: Camp is above it");
        assertTrue(GroupTreeUtil.canPut(document, OutlineKind.Group, 0, 2), "Camp in Lonely");
    }

    @Test
    void testThingsAndTheSceneItselfAreFine() {
        assertTrue(GroupTreeUtil.canPut(document, OutlineKind.Object, 0, 0));
        assertTrue(GroupTreeUtil.canPut(document, OutlineKind.Group, 0, -1), "No group: the scene itself");
    }

    @Test
    void testGroupOfAThingIsItsPlaceAmongTheGroups() {
        assertEquals(3, GroupTreeUtil.groupOf(document, OutlineKind.Object, 0));
        assertEquals(-1, GroupTreeUtil.groupOf(document, OutlineKind.Object, 1));
        assertEquals(0, GroupTreeUtil.groupOf(document, OutlineKind.Group, 1));
        assertEquals(0, GroupTreeUtil.groupOf(document, OutlineKind.Light, 0));
    }
}
