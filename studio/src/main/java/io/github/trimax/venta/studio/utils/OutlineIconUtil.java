package io.github.trimax.venta.studio.utils;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;

import io.github.trimax.venta.studio.model.outline.OutlineKind;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.SVGPath;
import lombok.NonNull;
import lombok.experimental.UtilityClass;

/**
 * The small pictures of the items of the hierarchy: a line picture of every kind of a thing, so what an item is can be seen without
 * reading it. The lines are the data of a path in {@code icons/outline.properties}, and how they are drawn (the color, the width) is in the
 * style sheet, in {@code .outline-icon-<kind>}, so the pictures are sharp in any size and follow the theme.
 */
@UtilityClass
public final class OutlineIconUtil {
    /** The size of a picture (pixels): the paths are in a square of this size */
    public static final double SIZE = 14.0;

    /**
     * The style class that every picture has; the one of its kind follows it: {@code outline-icon-object}.
     */
    public static final String STYLE_CLASS = "outline-icon";

    private static final String RESOURCE = "/icons/outline.properties";

    private static final Map<OutlineKind, String> PATHS = load();

    /** Whether a kind has a picture: the scene and the categories have none */
    public boolean has(@NonNull final OutlineKind kind) {
        return PATHS.containsKey(kind);
    }

    /** The data of the path of the picture of a kind, null for a kind that has none */
    public String pathOf(@NonNull final OutlineKind kind) {
        return PATHS.get(kind);
    }

    /**
     * The name of the style class of the picture of a kind: {@code outline-icon-object}.
     */
    public String styleOf(@NonNull final OutlineKind kind) {
        return STYLE_CLASS + "-" + kind.name().toLowerCase(Locale.ROOT);
    }

    /** The picture of a kind, null for a kind that has none */
    public Node of(@NonNull final OutlineKind kind) {
        if (!has(kind))
            return null;

        final var picture = new SVGPath();
        picture.setContent(PATHS.get(kind));
        picture.getStyleClass().addAll(STYLE_CLASS, styleOf(kind));

        // Every picture takes the same room, so the names are in a column whatever the shape of the picture is
        final var room = new StackPane(picture);
        room.setMinSize(SIZE + 2, SIZE + 2);
        room.setPrefSize(SIZE + 2, SIZE + 2);
        room.setMaxSize(SIZE + 2, SIZE + 2);

        return room;
    }

    private Map<OutlineKind, String> load() {
        final var properties = new Properties();
        try (final var stream = OutlineIconUtil.class.getResourceAsStream(RESOURCE)) {
            if (stream == null)
                throw new IllegalStateException("The pictures of the hierarchy are not in the resources: " + RESOURCE);

            properties.load(stream);
        } catch (final IOException exception) {
            throw new UncheckedIOException(exception);
        }

        return properties.entrySet().stream().collect(Collectors.toUnmodifiableMap(entry -> OutlineKind.valueOf((String) entry.getKey()), entry -> ((String) entry.getValue()).trim()));
    }
}
