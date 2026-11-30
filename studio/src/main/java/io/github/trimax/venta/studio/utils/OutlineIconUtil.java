package io.github.trimax.venta.studio.utils;

import java.util.Map;

import io.github.trimax.venta.studio.model.outline.OutlineKind;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import lombok.NonNull;
import lombok.experimental.UtilityClass;

/**
 * The small pictures of the items of the hierarchy: a line picture of every kind of a thing in the color of its own, so what an item is can
 * be seen without reading it. They are drawn, not loaded, so they are sharp in any size and the same colors in every theme.
 */
@UtilityClass
public final class OutlineIconUtil {
    /** The size of a picture (pixels): the paths below are in a square of this size */
    public static final double SIZE = 14.0;

    private static final double LINE = 1.25;

    /** What the picture of a kind is drawn with: the lines, in a square of 14 by 14 */
    private static final Map<OutlineKind, String> PATHS = Map.of(
            // A folder
            OutlineKind.Group, "M1 3.5h4.5l1.5 1.5H13v7.5H1z",
            // A cube
            OutlineKind.Object, "M7 1l5.5 3v6L7 13 1.5 10V4z M1.5 4L7 7l5.5-3 M7 7v6",
            // A bulb
            OutlineKind.Light, "M7 1a4 4 0 0 1 2.2 7.3V10H4.8V8.3A4 4 0 0 1 7 1z M5.3 11.7h3.4 M6 13h2",
            // A flame
            OutlineKind.Emitter, "M7 1c.4 2.7 4.3 3.9 4.3 7.7a4.3 4.3 0 0 1-8.6 0c0-1.7.8-2.8 1.8-3.6.1 1.2.6 1.9 1.3 2.2C6 5.5 6.9 3.5 7 1z",
            // A card that faces the eye
            OutlineKind.Billboard, "M2 2h10v7H2z M7 9v4 M4.5 13h5",
            // A speaker
            OutlineKind.Sound, "M1.5 5.2h2.8L8 2v10L4.3 8.8H1.5z M10 4.8a3.2 3.2 0 0 1 0 4.4 M11.5 3a5.4 5.4 0 0 1 0 8",
            // Hills
            OutlineKind.Terrain, "M1 12l4-7 2.6 4 2-3L13 12z",
            // Waves
            OutlineKind.Water, "M1 5q1.5-2 3 0t3 0 3 0 3 0 M1 9q1.5-2 3 0t3 0 3 0 3 0",
            // Sliders
            OutlineKind.Setting, "M1.5 3.5h11 M1.5 7h11 M1.5 10.5h11 M4.5 2v3 M9.5 5.5v3 M5.5 9v3");

    private static final Map<OutlineKind, Color> COLORS = Map.of(
            OutlineKind.Group, Color.web("#d9b36a"),
            OutlineKind.Object, Color.web("#8fb4ff"),
            OutlineKind.Light, Color.web("#ffd24d"),
            OutlineKind.Emitter, Color.web("#ff8f56"),
            OutlineKind.Billboard, Color.web("#bb94ff"),
            OutlineKind.Sound, Color.web("#5fd1b0"),
            OutlineKind.Terrain, Color.web("#a9c36a"),
            OutlineKind.Water, Color.web("#4da6ff"),
            OutlineKind.Setting, Color.web("#8e97aa"));

    /** Whether a kind has a picture: the scene and the categories have none */
    public boolean has(@NonNull final OutlineKind kind) {
        return PATHS.containsKey(kind);
    }

    /** The picture of a kind, null for a kind that has none */
    public Node of(@NonNull final OutlineKind kind) {
        if (!has(kind))
            return null;

        final var picture = new SVGPath();
        picture.setContent(PATHS.get(kind));
        picture.setFill(Color.TRANSPARENT);
        picture.setStroke(COLORS.get(kind));
        picture.setStrokeWidth(LINE);
        picture.setStrokeLineCap(StrokeLineCap.ROUND);
        picture.setStrokeLineJoin(StrokeLineJoin.ROUND);

        // Every picture takes the same room, so the names are in a column whatever the shape of the picture is
        final var room = new StackPane(picture);
        room.setMinSize(SIZE + 2, SIZE + 2);
        room.setPrefSize(SIZE + 2, SIZE + 2);
        room.setMaxSize(SIZE + 2, SIZE + 2);

        return room;
    }
}
