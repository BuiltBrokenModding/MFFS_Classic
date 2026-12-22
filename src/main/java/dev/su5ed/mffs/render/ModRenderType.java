package dev.su5ed.mffs.render;

import dev.su5ed.mffs.MFFSMod;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import java.util.function.Function;

import static net.minecraft.client.renderer.rendertype.LayeringTransform.VIEW_OFFSET_Z_LAYERING;

public abstract class ModRenderType {
    /**
     * Source: Mekanism
     * <a href="https://github.com/mekanism/Mekanism/blob/6093851f05dfb5ff2da52ace87f06ea03a7571a4/src/main/java/mekanism/client/render/MekanismRenderType.java#L47">MekanismRenderType</a>
     */
    public static final Function<Identifier, RenderType> HOLO_ENTITY = Util.memoize(location -> RenderType.create(
            MFFSMod.location("holo_entity").toString(),
            RenderSetup.nonOitBuilder(ModRenderPipeline.HOLO_ENTITY)
                .withTexture("Sampler0", location)
                .affectsCrumbling()
                .sortOnUpload()
                .createRenderSetup()
        )
    );

    public static final RenderType HOLO_TRIANGLE = RenderType.create(
        MFFSMod.location("holo_triangle").toString(),
        RenderSetup.nonOitBuilder(ModRenderPipeline.HOLO_TRIANGLE)
            .affectsCrumbling()
            .sortOnUpload()
            .createRenderSetup()
    );

    public static final Function<Identifier, RenderType> HOLO_TEXTURED_TRIANGLE = Util.memoize(location -> RenderType.create(
            MFFSMod.location("holo_textured_triangle").toString(),
            RenderSetup.nonOitBuilder(ModRenderPipeline.HOLO_TEXTURED_TRIANGLE)
                .withTexture("Sampler0", location)
                .affectsCrumbling()
                .sortOnUpload()
                .createRenderSetup()
        )
    );

    public static final Function<Identifier, RenderType> HOLO_QUAD = Util.memoize(location -> RenderType.create(
            MFFSMod.location("holo_quad").toString(),
            RenderSetup.nonOitBuilder(ModRenderPipeline.HOLO_QUAD)
                .withTexture("Sampler0", location)
                .affectsCrumbling()
                .sortOnUpload()
                .createRenderSetup()
        )
    );

    public static final RenderType BEAM_PARTICLE = RenderType.create(
        MFFSMod.location("beam_particle").toString(),
        RenderSetup.nonOitBuilder(ModRenderPipeline.BEAM_PARTICLE)
            .withTexture("Sampler0", MFFSMod.location("textures/particle/fortron.png"))
            .useLightmap()
            .affectsCrumbling()
            .sortOnUpload()
            .createRenderSetup()
    );

    public static final RenderType BLOCK_FILL = RenderType.create(
        MFFSMod.location("block_fill").toString(),
        RenderSetup.nonOitBuilder(ModRenderPipeline.BLOCK_FILL)
            .affectsCrumbling()
            .sortOnUpload()
            .setLayeringTransform(VIEW_OFFSET_Z_LAYERING)
            .createRenderSetup()
    );

    public static final RenderType BLOCK_OUTLINE = RenderType.create(
        MFFSMod.location("block_outline").toString(),
        RenderSetup.nonOitBuilder(ModRenderPipeline.BLOCK_OUTLINE)
            .affectsCrumbling()
            .sortOnUpload()
            .setLayeringTransform(VIEW_OFFSET_Z_LAYERING)
            .createRenderSetup()
    );
}
