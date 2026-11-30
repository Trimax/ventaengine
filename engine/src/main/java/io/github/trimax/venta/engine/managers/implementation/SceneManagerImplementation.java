package io.github.trimax.venta.engine.managers.implementation;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.google.common.eventbus.Subscribe;

import io.github.trimax.venta.container.annotations.Component;
import io.github.trimax.venta.engine.events.InstanceDeletedEvent;
import io.github.trimax.venta.engine.exceptions.UnknownInstanceException;
import io.github.trimax.venta.engine.managers.SceneManager;
import io.github.trimax.venta.engine.model.common.scene.SceneBillboard;
import io.github.trimax.venta.engine.model.common.scene.SceneEmitter;
import io.github.trimax.venta.engine.model.common.scene.SceneGroup;
import io.github.trimax.venta.engine.model.common.scene.SceneLight;
import io.github.trimax.venta.engine.model.common.scene.SceneObject;
import io.github.trimax.venta.engine.model.common.scene.SceneSoundSource;
import io.github.trimax.venta.engine.model.common.scene.SceneTerrainSurface;
import io.github.trimax.venta.engine.model.common.scene.SceneWaterSurface;
import io.github.trimax.venta.engine.model.instance.BillboardInstance;
import io.github.trimax.venta.engine.model.instance.GroupMember;
import io.github.trimax.venta.engine.model.instance.ObjectInstance;
import io.github.trimax.venta.engine.model.instance.SceneInstance;
import io.github.trimax.venta.engine.model.instance.TerrainSurfaceInstance;
import io.github.trimax.venta.engine.model.instance.WaterSurfaceInstance;
import io.github.trimax.venta.engine.model.instance.implementation.Abettor;
import io.github.trimax.venta.engine.model.instance.implementation.AbstractInstanceImplementation;
import io.github.trimax.venta.engine.model.instance.implementation.EmitterInstanceImplementation;
import io.github.trimax.venta.engine.model.instance.implementation.GroupInstanceImplementation;
import io.github.trimax.venta.engine.model.instance.implementation.LightInstanceImplementation;
import io.github.trimax.venta.engine.model.instance.implementation.SceneInstanceImplementation;
import io.github.trimax.venta.engine.model.instance.implementation.SoundSourceInstanceImplementation;
import io.github.trimax.venta.engine.model.prefabs.ScenePrefab;
import io.github.trimax.venta.engine.utils.SceneGroupUtil;
import io.github.trimax.venta.engine.model.prefabs.implementation.ScenePrefabImplementation;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import one.util.streamex.StreamEx;

@Slf4j
@Component
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class SceneManagerImplementation
        extends AbstractManagerImplementation<SceneInstanceImplementation, SceneInstance>
        implements SceneManager {
    private final TerrainSurfaceManagerImplementation terrainSurfaceManager;
    private final WaterSurfaceManagerImplementation waterSurfaceManager;
    private final SoundSourceManagerImplementation soundSourceManager;
    private final BillboardManagerImplementation billboardManager;
    private final EmitterManagerImplementation emitterManager;
    private final GroupManagerImplementation groupManager;
    private final ObjectManagerImplementation objectManager;
    private final LightManagerImplementation lightManager;
    private final Abettor abettor;

    @Getter
    private SceneInstanceImplementation current;

    @Override
    public SceneInstanceImplementation create(@NonNull final String name, @NonNull final ScenePrefab prefab) {
        if (prefab instanceof ScenePrefabImplementation scene)
            return create(name, scene);

        throw new UnknownInstanceException(prefab.getClass());
    }

    @Override
    public SceneInstanceImplementation create(@NonNull final String name) {
        log.info("Creating scene {}", name);

        return store(abettor.createScene(name));
    }

    private SceneInstanceImplementation create(@NonNull final String name, @NonNull final ScenePrefabImplementation prefab) {
        final var scene = create(name);

        // The groups are made first: what is in them names them
        final var groups = createGroups(prefab.getGroups());
        groups.values().forEach(scene::add);

        StreamEx.of(prefab.getObjects()).map(entry -> grouped(createObject(entry), entry.getParent(), entry.getName(), groups)).forEach(scene::add);
        StreamEx.of(prefab.getLights()).map(entry -> grouped(createLight(entry), entry.getParent(), entry.getName(), groups)).forEach(scene::add);
        StreamEx.of(prefab.getEmitters()).map(entry -> grouped(createEmitter(entry), entry.getParent(), entry.getName(), groups)).forEach(scene::add);
        StreamEx.of(prefab.getBillboards()).map(entry -> grouped(createBillboard(entry), entry.getParent(), entry.getName(), groups)).forEach(scene::add);
        StreamEx.of(prefab.getSoundSources()).map(entry -> grouped(createSoundSource(entry), entry.getParent(), entry.getName(), groups)).forEach(scene::add);
        StreamEx.of(prefab.getTerrainSurfaces()).map(entry -> grouped(createTerrainSurface(entry), entry.getParent(), entry.getName(), groups)).forEach(scene::add);
        StreamEx.of(prefab.getWaterSurfaces()).map(entry -> grouped(createWaterSurface(entry), entry.getParent(), entry.getName(), groups)).forEach(scene::add);

        Optional.ofNullable(prefab.getDirectionalLight()).ifPresent(scene::setDirectionalLight);
        Optional.ofNullable(prefab.getAmbientLight()).ifPresent(scene::setAmbientLight);
        Optional.ofNullable(prefab.getSkybox()).ifPresent(scene::setSkybox);
        Optional.ofNullable(prefab.getFog()).ifPresent(scene::setFog);
        Optional.ofNullable(prefab.getWind()).ifPresent(scene::setWind);
        Optional.ofNullable(prefab.getBloom()).ifPresent(scene::setBloom);
        Optional.ofNullable(prefab.getLightShafts()).ifPresent(scene::setLightShafts);
        Optional.ofNullable(prefab.getAmbientOcclusion()).ifPresent(scene::setAmbientOcclusion);
        Optional.ofNullable(prefab.getAntialiasing()).ifPresent(scene::setAntialiasing);
        Optional.ofNullable(prefab.getView()).ifPresent(scene::setView);
        Optional.ofNullable(prefab.getExposure()).ifPresent(scene::setExposure);
        Optional.ofNullable(prefab.getToneMapping()).ifPresent(scene::setToneMapping);

        return store(scene);
    }

    /**
     * Makes the groups of a scene and puts them in each other.
     *
     * @return the groups by their names, in the order of the scene
     * @throws IllegalArgumentException when two groups have a name, a group is in one that is not there, or the groups are in each other in a circle (see {@link SceneGroupUtil})
     */
    private Map<String, GroupInstanceImplementation> createGroups(final List<SceneGroup> entries) {
        SceneGroupUtil.validate(entries);

        final var groups = new LinkedHashMap<String, GroupInstanceImplementation>();
        for (final var entry : entries) {
            final var group = (GroupInstanceImplementation) groupManager.create(entry.getName());
            Optional.ofNullable(entry.getPosition()).ifPresent(group::setPosition);
            Optional.ofNullable(entry.getAngles()).ifPresent(group::setRotation);
            Optional.ofNullable(entry.getScale()).ifPresent(group::setScale);
            groups.put(entry.getName(), group);
        }

        for (final var entry : entries)
            if (entry.getParent() != null)
                grouped(groups.get(entry.getName()), entry.getParent(), "group " + entry.getName(), groups);

        return groups;
    }

    /** Puts something in the group that it names (nothing is done for no name) */
    private <T extends GroupMember> T grouped(final T member, final String parent, final String description, final Map<String, GroupInstanceImplementation> groups) {
        if (parent == null)
            return member;

        final var group = groups.get(parent);
        if (group == null)
            throw new IllegalArgumentException(String.format("%s is in the group `%s`, which the scene doesn't have", description, parent));

        try {
            member.setGroup(group);
        } catch (final IllegalArgumentException exception) {
            throw new IllegalArgumentException(String.format("%s can't be in the group `%s`: the groups are in each other", description, parent), exception);
        }

        return member;
    }

    private TerrainSurfaceInstance createTerrainSurface(@NonNull final SceneTerrainSurface sceneSurface) {
        final var surface = terrainSurfaceManager.create(sceneSurface.getName(), sceneSurface.getPrefab());
        Optional.of(sceneSurface).map(SceneTerrainSurface::getPosition).ifPresent(surface::setPosition);
        Optional.of(sceneSurface).map(SceneTerrainSurface::getAngles).ifPresent(surface::setRotation);
        Optional.of(sceneSurface).map(SceneTerrainSurface::getScale).ifPresent(surface::setScale);

        return surface;
    }

    private WaterSurfaceInstance createWaterSurface(@NonNull final SceneWaterSurface sceneSurface) {
        final var surface = waterSurfaceManager.create(sceneSurface.getName(), sceneSurface.getPrefab());
        Optional.of(sceneSurface).map(SceneWaterSurface::getPosition).ifPresent(surface::setPosition);
        Optional.of(sceneSurface).map(SceneWaterSurface::getAngles).ifPresent(surface::setRotation);
        Optional.of(sceneSurface).map(SceneWaterSurface::getScale).ifPresent(surface::setScale);

        return surface;
    }

    private SoundSourceInstanceImplementation createSoundSource(@NonNull final SceneSoundSource sceneSoundSource) {
        final var soundSource = soundSourceManager.create(sceneSoundSource.getName(), sceneSoundSource.getPrefab());
        Optional.of(sceneSoundSource).map(SceneSoundSource::getPosition).ifPresent(soundSource::setPosition);

        return soundSource;
    }

    private BillboardInstance createBillboard(@NonNull final SceneBillboard sceneBillboard) {
        final var billboard = billboardManager.create(sceneBillboard.getName(), sceneBillboard.getPrefab());
        Optional.of(sceneBillboard).map(SceneBillboard::getPosition).ifPresent(billboard::setPosition);
        Optional.of(sceneBillboard).map(SceneBillboard::getSize).ifPresent(billboard::setSize);

        return billboard;
    }

    private EmitterInstanceImplementation createEmitter(@NonNull final SceneEmitter sceneEmitter) {
        final var emitter = emitterManager.create(sceneEmitter.getName(), sceneEmitter.getPrefab());
        Optional.of(sceneEmitter).map(SceneEmitter::getPosition).ifPresent(emitter::setPosition);

        return emitter;
    }

    private ObjectInstance createObject(@NonNull final SceneObject sceneObject) {
        final var object = objectManager.create(sceneObject.getName(), sceneObject.getPrefab());
        Optional.of(sceneObject).map(SceneObject::getPosition).ifPresent(object::setPosition);
        Optional.of(sceneObject).map(SceneObject::getAngles).ifPresent(object::setRotation);
        Optional.of(sceneObject).map(SceneObject::getScale).ifPresent(object::setScale);

        return object;
    }

    private LightInstanceImplementation createLight(@NonNull final SceneLight sceneLight) {
        final var light = lightManager.create(sceneLight.getName(), sceneLight.getPrefab());
        Optional.of(sceneLight).map(SceneLight::getPosition).ifPresent(light::setPosition);
        Optional.of(sceneLight).map(SceneLight::getDirection).ifPresent(light::setDirection);

        return light;
    }

    /** A deleted instance must not stay in any scene, otherwise its released resources are used on the next frame */
    @Subscribe
    public void onInstanceDeleted(@NonNull final InstanceDeletedEvent event) {
        if (event.instance() instanceof AbstractInstanceImplementation object && object.getParent() != null)
            object.getParent().remove(object);

        // What is deleted must not stay in the children of its group
        if (event.instance() instanceof AbstractInstanceImplementation object && object.getGroup() != null)
            object.setGroup(null);
    }

    @Override
    public void setCurrent(@NonNull final SceneInstance scene) {
        if (!(scene instanceof SceneInstanceImplementation entity) || entity == this.current)
            return;

        if (this.current != null)
            this.current.getSoundSources().forEach(SoundSourceInstanceImplementation::stop);

        this.current = entity;
        StreamEx.of(entity.getSoundSources())
                .filter(SoundSourceInstanceImplementation::isLooping)
                .forEach(SoundSourceInstanceImplementation::play);
    }

    @Override
    public void delete(@NonNull final SceneInstance scene) {
        if (scene == getCurrent()) {
            log.error("Scene {} can't be deleted because it is currently selected", scene.getID());
            return;
        }

        if (scene instanceof SceneInstanceImplementation entity)
            delete(entity);
    }

    @Override
    protected void destroy(final SceneInstanceImplementation scene) {
        log.info("Destroying scene {} ({})", scene.getID(), scene.getName());
        scene.detachAll();
    }
}
