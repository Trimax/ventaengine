package io.github.trimax.venta.studio.utils;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import io.github.trimax.venta.studio.model.outline.OutlineKind;

/**
 * The pictures of the hierarchy are data in the resources: every kind of a thing has its picture, the picture is a path that can be
 * drawn, and the style sheet says how it is drawn.
 */
final class OutlineIconUtilTest {
    /** The kinds that are shown with a picture: the things of a scene and the settings */
    private static final List<OutlineKind> WITH_PICTURE = List.of(OutlineKind.Group, OutlineKind.Object, OutlineKind.Light, OutlineKind.Emitter,
            OutlineKind.Billboard, OutlineKind.Sound, OutlineKind.Terrain, OutlineKind.Water, OutlineKind.Setting);

    /** The data of a path: commands with their numbers, nothing else */
    private static final Pattern PATH = Pattern.compile("^(?:[MmLlHhVvCcSsQqTtAaZz]|-?\\d*\\.?\\d+(?:e-?\\d+)?|[\\s,])+$");

    private static String stylesheet() throws IOException {
        try (final var stream = OutlineIconUtilTest.class.getResourceAsStream("/styles/dark.css")) {
            assertNotNull(stream);
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    void testEveryKindThatIsShownHasAPicture() {
        for (final var kind : WITH_PICTURE) {
            assertTrue(OutlineIconUtil.has(kind), kind.name());
            assertNotNull(OutlineIconUtil.pathOf(kind), kind.name());
        }
    }

    @Test
    void testTheSceneAndTheCategoriesHaveNone() {
        assertFalse(OutlineIconUtil.has(OutlineKind.Scene));
        assertFalse(OutlineIconUtil.has(OutlineKind.Category));
        assertNull(OutlineIconUtil.pathOf(OutlineKind.Scene));
        assertNull(OutlineIconUtil.of(OutlineKind.Category));
    }

    @Test
    void testEveryPictureIsAPathThatCanBeDrawn() {
        for (final var kind : WITH_PICTURE) {
            final var path = OutlineIconUtil.pathOf(kind);

            assertTrue(PATH.matcher(path).matches(), kind + ": " + path);
            assertTrue(path.startsWith("M"), kind + " starts a line before it draws it");
        }
    }

    @Test
    void testEveryPictureStaysInItsSquare() {
        final var number = Pattern.compile("-?\\d*\\.?\\d+");

        for (final var kind : WITH_PICTURE) {
            final var path = OutlineIconUtil.pathOf(kind);
            // The commands that are written with numbers of the place (the capitals) are inside the square; the others are steps
            final var absolute = Pattern.compile("[MLCSQTHV]([^A-Za-z]*)").matcher(path);
            while (absolute.find())
                number.matcher(absolute.group(1)).results().forEach(value -> {
                    final var coordinate = Double.parseDouble(value.group());
                    assertTrue(coordinate >= 0.0 && coordinate <= OutlineIconUtil.SIZE, kind + ": " + coordinate);
                });
        }
    }

    @Test
    void testStyleSheetHasTheColorAndTheRuleOfEveryPicture() throws IOException {
        final var css = stylesheet();

        assertTrue(css.contains(".outline-icon {"), "How the lines are drawn");
        for (final var kind : WITH_PICTURE) {
            final var name = kind.name().toLowerCase(java.util.Locale.ROOT);

            assertTrue(css.contains("." + OutlineIconUtil.styleOf(kind) + " { -fx-stroke: -studio-icon-" + name + "; }"), "The rule of " + kind);
            assertTrue(css.contains("-studio-icon-" + name + ": #"), "The color of " + kind);
        }
    }

    @Test
    void testStyleClassOfAKindIsTheClassOfPicturesPlusItsName() {
        assertEquals("outline-icon-object", OutlineIconUtil.styleOf(OutlineKind.Object));
        assertEquals("outline-icon", OutlineIconUtil.STYLE_CLASS);
    }
}
