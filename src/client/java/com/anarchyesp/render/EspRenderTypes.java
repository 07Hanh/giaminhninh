package com.anarchyesp.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

public final class EspRenderTypes {

    // Ép rõ VertexFormat POSITION_COLOR + QUADS + TRANSLUCENT + NO_DEPTH_TEST để vẽ xuyên tường ổn định trên 1.21.11
    public static final RenderPipeline ESP_FILLED_PIPELINE = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
                    .withLocation(Identifier.fromNamespaceAndPath("anarchyesp", "pipeline/esp_filled"))
                    .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS)
                    .withBlend(BlendFunction.TRANSLUCENT)
                    .withColorWrite(true)
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .withDepthWrite(false)
                    .withCull(false)
                    .build()
    );

    public static final RenderType ESP_FILLED = RenderType.create(
            "anarchyesp:filled_through_walls",
            RenderSetup.builder(ESP_FILLED_PIPELINE)
                    .createRenderSetup()
    );

    private EspRenderTypes() {}
}
