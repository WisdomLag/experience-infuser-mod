package dev.wisdomlag.experienceinfuser.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/**
 * Custom render types. Extends RenderType only to reach its protected state shards;
 * never instantiated.
 */
public final class CustomRenderTypes extends RenderType {

    private CustomRenderTypes(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize,
                              boolean affectsCrumbling, boolean sortOnUpload, Runnable setup, Runnable clear) {
        super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setup, clear);
        throw new UnsupportedOperationException();
    }

    /**
     * Same as RenderType.itemEntityTranslucentCull, but with affectsCrumbling = false,
     * so the block-breaking crack texture isn't drawn over it.
     */
    public static RenderType floatingOrb(ResourceLocation texture) {
        return create(
                "experience_infuser_floating_orb",
                DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS,
                256,
                false, // affectsCrumbling
                true,  // sortOnUpload (translucent)
                CompositeState.builder()
                        .setShaderState(RENDERTYPE_ITEM_ENTITY_TRANSLUCENT_CULL_SHADER)
                        .setTextureState(new TextureStateShard(texture, false, false))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setOutputState(ITEM_ENTITY_TARGET)
                        .setLightmapState(LIGHTMAP)
                        .setOverlayState(OVERLAY)
                        .setWriteMaskState(COLOR_DEPTH_WRITE)
                        .createCompositeState(true));
    }
}