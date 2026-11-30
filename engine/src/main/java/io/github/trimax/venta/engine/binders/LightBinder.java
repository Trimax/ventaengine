package io.github.trimax.venta.engine.binders;

import java.util.Collection;

import org.joml.Vector3fc;

import io.github.trimax.venta.container.annotations.Component;
import io.github.trimax.venta.engine.enums.ShaderLightUniform;
import io.github.trimax.venta.engine.enums.ShaderUniform;
import io.github.trimax.venta.engine.model.common.shared.DirectionalLight;
import io.github.trimax.venta.engine.model.entity.implementation.ProgramEntityImplementation;
import io.github.trimax.venta.engine.model.instance.LightInstance;
import io.github.trimax.venta.engine.renderers.common.PointShadowRenderer;
import io.github.trimax.venta.engine.model.instance.implementation.LightInstanceImplementation;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public final class LightBinder extends AbstractBinder {
    private final PointShadowRenderer pointShadowRenderer;

    public void bind(final ProgramEntityImplementation program, final Vector3fc ambientLight) {
        bindColor(program.getUniformID(ShaderUniform.AmbientLight), ambientLight);
    }

    public void bind(final ProgramEntityImplementation program, final DirectionalLight light) {
        bind(program.getUniformID(ShaderUniform.UseLightDirectionalFlag), light != null);
        if (light == null)
            return;

        bindColor(program.getUniformID(ShaderUniform.LightDirectionalColor), light.getColor());
        bind(program.getUniformID(ShaderUniform.LightDirectionalIntensity), light.getIntensity());
        bind(program.getUniformID(ShaderUniform.LightDirectionalDirection), light.getDirection());
    }

    public void bind(final ProgramEntityImplementation program, final Collection<? extends LightInstance> lights) {
        bind(program.getUniformID(ShaderUniform.LightCount), lights.size());

        int lightID = 0;
        for (final var light : lights)
            bind(program, light, lightID++);
    }

    private void bind(final ProgramEntityImplementation program, final LightInstance light, final int lightIndex) {
        if (light instanceof LightInstanceImplementation instance)
            bind(program, instance, lightIndex);
    }

    private void bind(final ProgramEntityImplementation program, final LightInstanceImplementation light, final int lightIndex) {
        bind(program.getUniformID(ShaderLightUniform.Enabled.getUniformName(lightIndex)), light.isEnabled());
        bind(program.getUniformID(ShaderLightUniform.Range.getUniformName(lightIndex)), light.getRange());
        bind(program.getUniformID(ShaderLightUniform.ShadowSlot.getUniformName(lightIndex)), pointShadowRenderer.getFrame().getSlot(light));

        /* Cone */
        final var cone = light.getCone();
        bind(program.getUniformID(ShaderLightUniform.Spot.getUniformName(lightIndex)), cone != null);
        if (cone != null) {
            bind(program.getUniformID(ShaderLightUniform.Direction.getUniformName(lightIndex)), light.getWorldDirection());
            bind(program.getUniformID(ShaderLightUniform.ConeInner.getUniformName(lightIndex)), cone.getCosInner());
            bind(program.getUniformID(ShaderLightUniform.ConeOuter.getUniformName(lightIndex)), cone.getCosOuter());
        }

        /* Position */
        bind(program.getUniformID(ShaderLightUniform.Position.getUniformName(lightIndex)), light.getWorldPosition());

        /* Color and intensity */
        bindColor(program.getUniformID(ShaderLightUniform.Color.getUniformName(lightIndex)), light.getColor());
        bind(program.getUniformID(ShaderLightUniform.Intensity.getUniformName(lightIndex)), light.getIntensity());

        /* Attenuation */
        bind(program.getUniformID(ShaderLightUniform.AttenuationLinear.getUniformName(lightIndex)), light.getAttenuation().getLinear());
        bind(program.getUniformID(ShaderLightUniform.AttenuationConstant.getUniformName(lightIndex)), light.getAttenuation().getConstant());
        bind(program.getUniformID(ShaderLightUniform.AttenuationQuadratic.getUniformName(lightIndex)), light.getAttenuation().getQuadratic());
    }
}
