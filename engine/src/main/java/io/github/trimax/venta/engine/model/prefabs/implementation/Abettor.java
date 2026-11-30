package io.github.trimax.venta.engine.model.prefabs.implementation;

import io.github.trimax.venta.engine.enums.ToneMapping;

import io.github.trimax.venta.container.annotations.Component;
import io.github.trimax.venta.container.tree.Node;
import io.github.trimax.venta.engine.enums.LightType;
import io.github.trimax.venta.engine.enums.TextureType;
import io.github.trimax.venta.engine.model.common.geo.Geometry;
import io.github.trimax.venta.engine.model.common.hierarchy.LodLevel;
import io.github.trimax.venta.engine.model.common.hierarchy.MeshReference;
import io.github.trimax.venta.engine.model.common.scene.*;
import io.github.trimax.venta.engine.model.common.shared.*;
import io.github.trimax.venta.engine.model.common.water.WaterFoam;
import io.github.trimax.venta.engine.model.common.water.WaterMaterial;
import io.github.trimax.venta.engine.model.entity.implementation.*;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.joml.Vector2f;
import org.joml.Vector3f;

import io.github.trimax.venta.engine.model.common.terrain.TerrainSlope;
import io.github.trimax.venta.engine.model.common.terrain.TerrainChunkLayout;
import io.github.trimax.venta.engine.model.common.terrain.TerrainWetness;
import java.util.List;
import java.util.Map;

@Component
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Abettor {
    public LightPrefabImplementation createLight(@NonNull final Vector3f color,
                                                 @NonNull final Attenuation attenuation,
                                                 final boolean castShadows,
                                                 final float intensity,
                                                 final float range,
                                                 @NonNull final LightType type,
                                                 final Cone cone) {
        return new LightPrefabImplementation(color, attenuation, castShadows, intensity, range, type, cone);
    }

    public WaterSurfacePrefabImplementation createWaterSurface(@NonNull final GridMeshEntityImplementation gridMesh,
                                                               @NonNull final ProgramEntityImplementation program,
                                                               @NonNull final WaterMaterial waterMaterial,
                                                               @NonNull final WaterFoam foam,
                                                               final List<Noise> noises,
                                                               final List<Wave> waves) {
        return new WaterSurfacePrefabImplementation(gridMesh, program, waterMaterial, foam, noises, waves);
    }

    public TerrainSurfacePrefabImplementation createTerrainSurface(@NonNull final GridMeshEntityImplementation gridMesh,
                                                                   @NonNull final ProgramEntityImplementation program,
                                                                   @NonNull final TextureEntityImplementation heightmap,
                                                                   @NonNull final List<MaterialEntityImplementation> materials,
                                                                   @NonNull final Map<TextureType, TextureArrayEntityImplementation> textureArrays,
                                                                   final float[] elevations,
                                                                   @NonNull final List<TerrainSlope> slopes,
                                                                   final float factor,
                                                                   @NonNull final TerrainChunkLayout chunkLayout,
                                                                   @NonNull final Geometry chunkGeometry,
                                                                   final float lodDistance,
                                                                   final TerrainWetness wetness) {
        return new TerrainSurfacePrefabImplementation(gridMesh, program, heightmap, materials, textureArrays, elevations, slopes, factor,
                chunkLayout, chunkGeometry, lodDistance, wetness);
    }

    public ObjectPrefabImplementation createObject(final ProgramEntityImplementation program,
                                                   final MaterialEntityImplementation material,
                                                   final Node<MeshReference> root,
                                                   @NonNull final List<LodLevel> lods) {
        return new ObjectPrefabImplementation(program, material, root, lods);
    }

    public EmitterPrefabImplementation createEmitter(@NonNull final TextureEntityImplementation texture,
                                                     @NonNull final Range<Float> particleSize,
                                                     @NonNull final Variable<Float> particleLifetime,
                                                     @NonNull final Variable<Vector3f> particleVelocity,
                                                     @NonNull final Variable<Float> particleAngularVelocity,
                                                     final int particlesCount,
                                                     final float emissionRate,
                                                     final boolean lit) {
        return new EmitterPrefabImplementation(texture,
                particleSize, particleLifetime, particleVelocity, particleAngularVelocity, particlesCount, emissionRate, lit);
    }

    public ScenePrefabImplementation createScene(@NonNull final List<SceneLight> lights,
                                                 @NonNull final List<SceneObject> objects,
                                                 @NonNull final List<SceneEmitter> emitters,
                                                 @NonNull final List<SceneBillboard> billboards,
                                                 @NonNull final List<SceneSoundSource> soundSources,
                                                 @NonNull final List<SceneTerrainSurface> terrainSurfaces,
                                                 @NonNull final List<SceneWaterSurface> waterSurfaces,
                                                 @NonNull final List<SceneGroup> groups,
                                                 final CubemapEntityImplementation skybox,
                                                 final DirectionalLight directionalLight,
                                                 final Vector3f ambientLight,
                                                 final Fog fog,
                                                 final Wind wind,
                                                 final Bloom bloom,
                                                 final LightShafts lightShafts,
                                                 final AmbientOcclusion ambientOcclusion,
                                                 final Antialiasing antialiasing,
                                                 final View view,
                                                 final Float exposure,
                                                 final ToneMapping toneMapping) {
        return new ScenePrefabImplementation(lights, objects, emitters, billboards, soundSources, terrainSurfaces, waterSurfaces, groups, skybox,
                directionalLight, ambientLight, fog, wind, bloom, lightShafts, ambientOcclusion, antialiasing, view, exposure, toneMapping);
    }

    public SoundSourcePrefabImplementation createSound(@NonNull final SoundEntityImplementation sound,
                                                       final float volume,
                                                       final float pitch,
                                                       final boolean looping,
                                                       final float referenceDistance,
                                                       final float maximalDistance,
                                                       final float rolloff) {
        return new SoundSourcePrefabImplementation(sound, volume, pitch, looping, referenceDistance, maximalDistance, rolloff);
    }

    public BillboardPrefabImplementation createBillboard(@NonNull final ProgramEntityImplementation program,
                                                         @NonNull final SpriteEntityImplementation sprite,
                                                         @NonNull final Geometry geometry,
                                                         @NonNull final Vector2f size) {
        return new BillboardPrefabImplementation(program, sprite, geometry, size);
    }
}
