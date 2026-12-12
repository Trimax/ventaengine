package io.github.trimax.venta.engine.model.common.scene;

import org.joml.Vector3f;

import io.github.trimax.venta.engine.model.dto.scene.SceneGroupDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public final class SceneGroup {
    @NonNull
    String name;

    Vector3f position;
    Vector3f angles;
    Vector3f scale;

    /** The name of the group this one is in, null for none */
    String parent;

    public SceneGroup(@NonNull final SceneGroupDTO dto) {
        this(dto.name(), dto.position(), dto.angles(), dto.scale(), dto.parent());
    }
}
