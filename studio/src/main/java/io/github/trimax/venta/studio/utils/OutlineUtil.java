package io.github.trimax.venta.studio.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.IntStream;

import org.joml.Vector3f;

import io.github.trimax.venta.engine.model.dto.SceneDTO;
import io.github.trimax.venta.studio.model.outline.OutlineItem;
import io.github.trimax.venta.studio.model.outline.OutlineKind;
import io.github.trimax.venta.studio.model.outline.OutlineNode;
import io.github.trimax.venta.studio.model.outline.OutputSettings;
import lombok.NonNull;
import lombok.experimental.UtilityClass;

/**
 * Makes the hierarchy of a scene from its file: the settings of the environment, then the things of the scene by their kinds.
 * The categories that have nothing in them are not in the hierarchy.
 */
@UtilityClass
public final class OutlineUtil {
    public OutlineNode build(@NonNull final String sceneName, @NonNull final SceneDTO scene) {
        final var children = new ArrayList<OutlineNode>();

        final var groups = things(scene.groups(), OutlineKind.Group, dto -> dto.name(), dto -> "", dto -> dto.parent());
        final var objects = things(scene.objects(), OutlineKind.Object, dto -> dto.name(), dto -> dto.object(), dto -> dto.parent());
        final var lights = things(scene.lights(), OutlineKind.Light, dto -> dto.name(), dto -> dto.light(), dto -> dto.parent());
        final var terrains = things(scene.terrainSurfaces(), OutlineKind.Terrain, dto -> dto.name(), dto -> dto.terrainSurface(), dto -> dto.parent());
        final var waters = things(scene.waterSurfaces(), OutlineKind.Water, dto -> dto.name(), dto -> dto.waterSurface(), dto -> dto.parent());
        final var emitters = things(scene.emitters(), OutlineKind.Emitter, dto -> dto.name(), dto -> dto.emitter(), dto -> dto.parent());
        final var billboards = things(scene.billboards(), OutlineKind.Billboard, dto -> dto.name(), dto -> dto.billboard(), dto -> dto.parent());
        final var sounds = things(scene.soundSources(), OutlineKind.Sound, dto -> dto.name(), dto -> dto.soundSource(), dto -> dto.parent());

        // What is in a group is under it, at any depth; what is in no group is in the category of its kind
        final var kinds = List.of(groups, objects, lights, terrains, waters, emitters, billboards, sounds);

        add(children, category("Environment", settings(scene)));
        add(children, category("Groups", nodes(groups, null, kinds)));
        add(children, category("Objects", nodes(objects, null, kinds)));
        add(children, category("Lights", nodes(lights, null, kinds)));
        add(children, category("Terrain", nodes(terrains, null, kinds)));
        add(children, category("Water", nodes(waters, null, kinds)));
        add(children, category("Emitters", nodes(emitters, null, kinds)));
        add(children, category("Billboards", nodes(billboards, null, kinds)));
        add(children, category("Sounds", nodes(sounds, null, kinds)));

        return new OutlineNode(new OutlineItem(OutlineKind.Scene, sceneName, "", scene), children);
    }

    /**
     * The places of the things of a scene that are worth looking at: the objects, the emitters and the billboards. The ground, the
     * water, the lights and the sounds are big or far, they are looked at only when there is nothing else.
     */
    public List<Vector3f> positions(@NonNull final SceneDTO scene) {
        final var positions = new ArrayList<Vector3f>();

        collect(positions, scene.objects(), dto -> dto.position());
        collect(positions, scene.emitters(), dto -> dto.position());
        collect(positions, scene.billboards(), dto -> dto.position());
        if (!positions.isEmpty())
            return positions;

        collect(positions, scene.terrainSurfaces(), dto -> dto.position());
        collect(positions, scene.waterSurfaces(), dto -> dto.position());
        collect(positions, scene.lights(), dto -> dto.position());
        collect(positions, scene.soundSources(), dto -> dto.position());

        return positions;
    }

    /** The item of the thing of a kind that has a place in the file, null when the scene has no such thing */
    public OutlineItem at(@NonNull final OutlineNode scene, @NonNull final OutlineKind kind, final int index) {
        return items(scene, kind).stream().filter(item -> item.index() == index).findFirst().orElse(null);
    }

    /** The items of a kind in the order of the file */
    public List<OutlineItem> items(@NonNull final OutlineNode scene, @NonNull final OutlineKind kind) {
        final var items = new ArrayList<OutlineItem>();
        gather(scene, kind, items);

        return items;
    }

    private void gather(final OutlineNode node, final OutlineKind kind, final List<OutlineItem> items) {
        if (node.item().kind() == kind)
            items.add(node.item());

        node.children().forEach(child -> gather(child, kind, items));
    }

    private List<OutlineNode> settings(final SceneDTO scene) {
        final var settings = new ArrayList<OutlineNode>();

        setting(settings, "Sun", scene.directionalLight());
        setting(settings, "Ambient light", scene.ambientLight());
        setting(settings, "Skybox", scene.skybox() == null ? null : new SkyboxSettings(scene.skybox()));
        setting(settings, "Fog", scene.fog());
        setting(settings, "Wind", scene.wind());
        setting(settings, "Bloom", scene.bloom());
        setting(settings, "Light shafts", scene.lightShafts());
        setting(settings, "Ambient occlusion", scene.ambientOcclusion());
        setting(settings, "Antialiasing", scene.antialiasing());
        setting(settings, "View", scene.view());
        setting(settings, "Output", scene.exposure() == null && scene.toneMapping() == null ? null : new OutputSettings(scene.exposure(), scene.toneMapping()));

        return settings;
    }

    private void setting(final List<OutlineNode> settings, final String name, final Object source) {
        if (source != null)
            settings.add(new OutlineNode(new OutlineItem(OutlineKind.Setting, name, "", source)));
    }

    /** An item of the hierarchy of a thing, with the name of the group it is in */
    private record Entry(OutlineItem item, String parent) {
    }

    private <T> List<Entry> things(final List<T> dtos, final OutlineKind kind, final Function<T, String> name, final Function<T, String> detail, final Function<T, String> parent) {
        if (dtos == null)
            return List.of();

        return IntStream.range(0, dtos.size())
                .mapToObj(index -> new Entry(new OutlineItem(kind, name.apply(dtos.get(index)), detail.apply(dtos.get(index)), dtos.get(index), index), parent.apply(dtos.get(index))))
                .toList();
    }

    /**
     * The nodes of the things that are in a group (or in the scene itself, for null): a group has under it the groups and the things that
     * are in it.
     */
    private List<OutlineNode> nodes(final List<Entry> entries, final String group, final List<List<Entry>> all) {
        return entries.stream()
                .filter(entry -> java.util.Objects.equals(entry.parent(), group))
                .map(entry -> new OutlineNode(entry.item(), entry.item().kind() == OutlineKind.Group ? contents(entry.item().name(), all) : List.of()))
                .toList();
    }

    private List<OutlineNode> contents(final String group, final List<List<Entry>> all) {
        final var contents = new ArrayList<OutlineNode>();
        all.forEach(entries -> contents.addAll(nodes(entries, group, all)));

        return contents;
    }

    private <T> void collect(final List<Vector3f> positions, final List<T> dtos, final Function<T, Vector3f> position) {
        if (dtos != null)
            dtos.stream().map(position).forEach(positions::add);
    }

    private OutlineNode category(final String name, final List<OutlineNode> children) {
        return children.isEmpty() ? null : new OutlineNode(new OutlineItem(OutlineKind.Category, name, "", null), children);
    }

    private void add(final List<OutlineNode> nodes, final OutlineNode node) {
        if (node != null)
            nodes.add(node);
    }

    /**
     * The skybox of a scene: the file of the cube map.
     */
    public record SkyboxSettings(String cubemap) {
    }
}
