package io.github.trimax.venta.engine.model.dto;

import io.github.trimax.venta.engine.enums.ToneMapping;

import java.util.List;

import io.github.trimax.venta.engine.model.dto.common.ColorDTO;
import io.github.trimax.venta.engine.model.dto.scene.SceneAmbientOcclusionDTO;
import io.github.trimax.venta.engine.model.dto.scene.SceneAntialiasingDTO;
import io.github.trimax.venta.engine.model.dto.scene.SceneBillboardDTO;
import io.github.trimax.venta.engine.model.dto.scene.SceneBloomDTO;
import io.github.trimax.venta.engine.model.dto.scene.SceneDirectionalLightDTO;
import io.github.trimax.venta.engine.model.dto.scene.SceneEmitterDTO;
import io.github.trimax.venta.engine.model.dto.scene.SceneFogDTO;
import io.github.trimax.venta.engine.model.dto.scene.SceneGroupDTO;
import io.github.trimax.venta.engine.model.dto.scene.SceneLightDTO;
import io.github.trimax.venta.engine.model.dto.scene.SceneLightShaftsDTO;
import io.github.trimax.venta.engine.model.dto.scene.SceneObjectDTO;
import io.github.trimax.venta.engine.model.dto.scene.SceneSoundSourceDTO;
import io.github.trimax.venta.engine.model.dto.scene.SceneTerrainSurfaceDTO;
import io.github.trimax.venta.engine.model.dto.scene.SceneViewDTO;
import io.github.trimax.venta.engine.model.dto.scene.SceneWaterSurfaceDTO;
import io.github.trimax.venta.engine.model.dto.scene.SceneWindDTO;

public record SceneDTO(List<SceneLightDTO> lights,
                       List<SceneObjectDTO> objects,
                       List<SceneEmitterDTO> emitters,
                       List<SceneBillboardDTO> billboards,
                       List<SceneSoundSourceDTO> soundSources,
                       List<SceneTerrainSurfaceDTO> terrainSurfaces,
                       List<SceneWaterSurfaceDTO> waterSurfaces,
                       List<SceneGroupDTO> groups,
                       SceneDirectionalLightDTO directionalLight,
                       ColorDTO ambientLight,
                       SceneFogDTO fog,
                       SceneWindDTO wind,
                       SceneBloomDTO bloom,
                       SceneLightShaftsDTO lightShafts,
                       SceneAmbientOcclusionDTO ambientOcclusion,
                       SceneAntialiasingDTO antialiasing,
                       SceneViewDTO view,
                       Float exposure,
                       ToneMapping toneMapping,
                       String skybox) {
}