package com.github.alexthe666.citadel.client.shader;

import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import java.util.function.Function;

public class CitadelShaderRenderTypes {
    private static final Function<Identifier, RenderType> RAINBOW_AURA = Util.memoize(texture ->
            RenderType.create("rainbow_aura", RenderSetup.nonOitBuilder(CitadelInternalShaders.getRenderTypeRainbowAura())
                    .withTexture("Sampler0", texture).sortOnUpload().createRenderSetup()));

    public static RenderType getRainbowAura(Identifier locationIn) {
        return RAINBOW_AURA.apply(locationIn);
    }
}
