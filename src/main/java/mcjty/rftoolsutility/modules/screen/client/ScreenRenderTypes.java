package mcjty.rftoolsutility.modules.screen.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import mcjty.rftoolsutility.RFToolsUtility;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

public final class ScreenRenderTypes {

    // Reuse vanilla's untextured, lightmapped pipeline, with quads instead of a triangle strip.
    private static final RenderPipeline FRAME_PIPELINE = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withVertexShader("core/rendertype_leash")
            .withFragmentShader("core/rendertype_leash")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER2)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_LIGHTMAP)
            .withCull(false)
            .withLocation(Identifier.fromNamespaceAndPath(RFToolsUtility.MODID, "pipeline/screen_frame"))
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .withColorTargetState(ColorTargetState.DEFAULT)
            .build();
    public static final RenderType FRAME = RenderType.create("rftoolsutility_screen_frame",
            RenderSetup.builder(FRAME_PIPELINE).useLightmap().createRenderSetup());

    // Keep the screen's fill order when batching quads with different centers.
    static final RenderType FILL = RenderType.create("rftoolsutility_screen_fill",
            RenderSetup.builder(RenderPipelines.DEBUG_QUADS).setOitPipelines(RenderPipelines.OIT_DEBUG_QUADS).createRenderSetup());

    private ScreenRenderTypes() {
    }

    public static void registerPipelines() {
        RenderPipelines.register(FRAME_PIPELINE);
    }
}
