package io.github.trimax.venta.engine.model.instance.implementation;

import io.github.trimax.venta.engine.enums.TextureType;
import io.github.trimax.venta.engine.model.common.math.Transform;
import io.github.trimax.venta.engine.model.common.terrain.Heightmap;
import io.github.trimax.venta.engine.model.common.terrain.TerrainChunks;
import io.github.trimax.venta.engine.model.common.terrain.TerrainSlope;
import io.github.trimax.venta.engine.model.common.terrain.TerrainWetness;
import io.github.trimax.venta.engine.model.entity.GridMeshEntity;
import io.github.trimax.venta.engine.model.entity.ProgramEntity;
import io.github.trimax.venta.engine.model.entity.TextureEntity;
import io.github.trimax.venta.engine.model.entity.implementation.*;
import io.github.trimax.venta.engine.model.instance.TerrainSurfaceInstance;
import io.github.trimax.venta.engine.utils.HeightmapUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.List;
import java.util.Map;

@Getter
public final class TerrainSurfaceInstanceImplementation extends AbstractInstanceImplementation implements TerrainSurfaceInstance {
    private final Transform transform = new Transform();

    private GridMeshEntityImplementation gridMesh;
    private ProgramEntityImplementation program;

    private TextureEntityImplementation heightmap;

    @Getter(AccessLevel.NONE)
    private Heightmap heights;

    @NonNull
    private final List<MaterialEntityImplementation> materials;

    @NonNull
    private final Map<TextureType, TextureArrayEntityImplementation> textureArrays;

    private final float[] elevations;

    /** The chunks of the terrain with the level of detail each has in this frame */
    private final TerrainChunks chunks;

    /** The distance (in the world) the first level of detail changes at, 0 for a bit more than the size of a chunk */
    private final float lodDistance;

    /** The wet ground of a shore, null for a terrain with none */
    private final TerrainWetness wetness;

    /** The materials by the steepness: the last ones of the materials, after those of the heights */
    private final List<TerrainSlope> slopes;

    private boolean isVisible = true;
    private boolean isLit = true;

    @Setter
    private float factor;

    TerrainSurfaceInstanceImplementation(@NonNull final String name,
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
        super(null, name);

        this.textureArrays = textureArrays;
        this.elevations = elevations;
        this.slopes = slopes;
        this.chunks = chunks;
        this.lodDistance = lodDistance;
        this.wetness = wetness;
        this.materials = materials;
        this.heights = HeightmapUtil.decode(heightmap.getID(), heightmap.getBuffer());
        this.heightmap = heightmap;
        this.gridMesh = gridMesh;
        this.program = program;
        this.factor = factor;
    }

    @Override
    public boolean hasProgram() {
        return program != null;
    }

    @Override
    public float getHeight(final float x, final float z) {
        final var matrix = transform.getMatrix();
        final var point = matrix.invertAffine(new Matrix4f()).transformPosition(new Vector3f(x, 0.f, z));
        final var height = (heights.sample(gridMesh.getSize(), gridMesh.getSegments(), point.x, point.z) - 0.5f) * factor;

        return matrix.transformPosition(point.set(point.x, height, point.z)).y;
    }

    @Override
    public Vector3fc getPosition() {
        return transform.getPosition();
    }

    @Override
    public Vector3fc getRotation() {
        return transform.getRotation();
    }

    public Vector3fc getScale() {
        return transform.getScale();
    }

    @Override
    public void setPosition(@NonNull final Vector3fc position) {
        this.transform.setPosition(position);
    }

    @Override
    public void setRotation(@NonNull final Vector3fc angles) {
        this.transform.setRotation(angles);
    }

    public void setScale(@NonNull final Vector3fc scale) {
        this.transform.setScale(scale);
    }

    @Override
    public void move(@NonNull final Vector3fc offset) {
        this.transform.move(offset);
    }

    @Override
    public void rotate(@NonNull final Vector3fc angles) {
        this.transform.rotate(angles);
    }

    @Override
    public void scale(@NonNull final Vector3fc factor) {
        this.transform.scale(factor);
    }

    @Override
    public void scale(final float factor) {
        this.transform.scale(factor);
    }

    @Override
    public void setLit(final boolean lit) {
        this.isLit = lit;
    }

    @Override
    public void setVisible(final boolean visible) {
        this.isVisible = visible;
    }

    @Override
    public void setProgram(@NonNull final ProgramEntity program) {
        if (program instanceof ProgramEntityImplementation entity)
            this.program = entity;
    }

    @Override
    public void setGridMesh(@NonNull final GridMeshEntity gridMesh) {
        if (gridMesh instanceof GridMeshEntityImplementation entity)
            this.gridMesh = entity;
    }

    @Override
    public void setHeightmap(@NonNull final TextureEntity heightmap) {
        if (heightmap instanceof TextureEntityImplementation entity) {
            this.heights = HeightmapUtil.decode(entity.getID(), entity.getBuffer());
            this.heightmap = entity;
        }
    }

    @Override
    public Vector3f getWorldPosition() {
        return transform.getMatrix().getTranslation(new Vector3f());
    }

    @Override
    protected void relink() {
        transform.setParent(groupTransform());
    }
}
