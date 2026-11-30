package io.github.trimax.venta.engine.model.instance.implementation;

import io.github.trimax.venta.container.annotations.Component;
import io.github.trimax.venta.container.tree.Node;
import io.github.trimax.venta.engine.enums.TextureType;
import io.github.trimax.venta.engine.model.common.geo.Geometry;
import io.github.trimax.venta.engine.model.common.hierarchy.LodLevel;
import io.github.trimax.venta.engine.model.common.hierarchy.MeshReference;
import io.github.trimax.venta.engine.model.common.shared.Noise;
import io.github.trimax.venta.engine.model.common.shared.Wave;
import io.github.trimax.venta.engine.model.common.water.WaterFoam;
import io.github.trimax.venta.engine.model.common.water.WaterMaterial;
import io.github.trimax.venta.engine.model.entity.implementation.*;
import io.github.trimax.venta.engine.model.prefabs.implementation.EmitterPrefabImplementation;
import io.github.trimax.venta.engine.model.prefabs.implementation.LightPrefabImplementation;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.joml.Vector2fc;
import org.joml.Vector3f;

import java.nio.FloatBuffer;
import io.github.trimax.venta.engine.model.common.terrain.TerrainSlope;
import io.github.trimax.venta.engine.model.common.terrain.TerrainChunks;
import io.github.trimax.venta.engine.model.common.terrain.TerrainWetness;
import java.util.List;
import java.util.Map;

@Component
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Abettor {
    public CameraInstanceImplementation createCamera(@NonNull final String name,
                                                     @NonNull final GizmoInstanceImplementation gizmo) {
        return new CameraInstanceImplementation(name, new Vector3f(0, 0, 3), new Vector3f(0), gizmo);
    }

    public GizmoInstanceImplementation createGizmo(@NonNull final String name,
                                                   @NonNull final ProgramEntityImplementation program,
                                                   @NonNull final MeshEntityImplementation mesh) {
        return new GizmoInstanceImplementation(name, program, mesh,
                new Vector3f(0.f, 0.f, 0.f),
                new Vector3f(0.f, 0.f, 0.f),
                new Vector3f(1.f, 1.f, 1.f));
    }

    public GroupInstanceImplementation createGroup(@NonNull final String name) {
        return new GroupInstanceImplementation(name);
    }

    public LightInstanceImplementation createLight(@NonNull final String name,
                                                   @NonNull final LightPrefabImplementation prefab,
                                                   @NonNull final GizmoInstanceImplementation gizmo) {
        return new LightInstanceImplementation(name, prefab, gizmo);
    }

    public WaterSurfaceInstanceImplementation createWaterSurface(@NonNull final String name,
                                                                 @NonNull final GridMeshEntityImplementation gridMesh,
                                                                 @NonNull final ProgramEntityImplementation program,
                                                                 @NonNull final WaterMaterial material,
                                                                 @NonNull final WaterFoam foam,
                                                                 @NonNull final List<Noise> noises,
                                                                 @NonNull final List<Wave> waves) {
        return new WaterSurfaceInstanceImplementation(name, gridMesh, program, material, foam, noises, waves);
    }

    public TerrainSurfaceInstanceImplementation createTerrainSurface(@NonNull final String name,
                                                                     @NonNull final GridMeshEntityImplementation gridMesh,
                                                                     @NonNull final ProgramEntityImplementation program,
                                                                     @NonNull final TextureEntityImplementation heightmap,
                                                                     @NonNull final List<MaterialEntityImplementation> materials,
                                                                     @NonNull final Map<TextureType, TextureArrayEntityImplementation> textureArrays,
                                                                     final float @NonNull [] elevations,
                                                                     @NonNull final List<TerrainSlope> slopes,
                                                                     final float factor,
                                                                     @NonNull final TerrainChunks chunks,
                                                                     final float lodDistance,
                                                                     final TerrainWetness wetness) {
        return new TerrainSurfaceInstanceImplementation(name, gridMesh, program, heightmap, materials, textureArrays, elevations, slopes, factor, chunks, lodDistance, wetness);
    }

    public ObjectInstanceImplementation createObject(@NonNull final String name,
                                                     @NonNull final ProgramEntityImplementation program,
                                                     final MaterialEntityImplementation material,
                                                     @NonNull final Node<MeshReference> mesh,
                                                     @NonNull final List<LodLevel> lods,
                                                     @NonNull final GizmoInstanceImplementation gizmo) {
        return new ObjectInstanceImplementation(name, program, material, mesh, lods, gizmo);
    }

    public EmitterInstanceImplementation createEmitter(@NonNull final String name,
                                                       @NonNull final ProgramEntityImplementation program,
                                                       @NonNull final EmitterPrefabImplementation prefab,
                                                       @NonNull final TextureEntityImplementation texture,
                                                       @NonNull final GizmoInstanceImplementation gizmo,
                                                       @NonNull final FloatBuffer bufferMatrixModel,
                                                       @NonNull final FloatBuffer bufferColor,
                                                       final int particleVertexArrayObjectID,
                                                       final int particleVerticesBufferID,
                                                       final int particleInstanceBufferID,
                                                       final int particleFacesBufferID,
                                                       final int particleColorBufferID) {
        return new EmitterInstanceImplementation(name, prefab, texture, program, gizmo, bufferMatrixModel, bufferColor,
                particleVertexArrayObjectID, particleVerticesBufferID, particleInstanceBufferID, particleFacesBufferID,
                particleColorBufferID);
    }

    public SoundSourceInstanceImplementation createSound(@NonNull final String name,
                                                         @NonNull final SoundEntityImplementation sound,
                                                         final float volume,
                                                         final float pitch,
                                                         final boolean looping,
                                                         final float referenceDistance,
                                                         final float maximalDistance,
                                                         final float rolloff,
                                                         final int sourceID,
                                                         @NonNull final GizmoInstanceImplementation gizmo) {
        return new SoundSourceInstanceImplementation(name, sound, volume, pitch, looping, referenceDistance, maximalDistance, rolloff,
                sourceID, gizmo);
    }


    public SceneInstanceImplementation createScene(@NonNull final String name) {
        return new SceneInstanceImplementation(name);
    }

    public BillboardInstanceImplementation createBillboard(@NonNull final String name,
                                                           @NonNull final ProgramEntityImplementation program,
                                                           @NonNull final SpriteEntityImplementation sprite,
                                                           @NonNull final Geometry geometry,
                                                           @NonNull final Vector2fc size) {
        return new BillboardInstanceImplementation(name, program, sprite, geometry, size);
    }
}
