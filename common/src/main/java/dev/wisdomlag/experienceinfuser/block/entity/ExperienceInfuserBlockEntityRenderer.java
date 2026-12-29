package dev.wisdomlag.experienceinfuser.block.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.wisdomlag.experienceinfuser.render.CustomRenderTypes;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import org.joml.Matrix3f;

public class ExperienceInfuserBlockEntityRenderer implements BlockEntityRenderer<ExperienceInfuserBlockEntity> {
    // vanilla orb texture contains 16 different sized grayscaled textures. Can be used as animation
    private static final ResourceLocation ORB_TEXTURE =
            new ResourceLocation("minecraft", "textures/entity/experience_orb.png");
    //    private static final RenderType RENDER_TYPE = RenderType.itemEntityTranslucentCull(ORB_TEXTURE);
    private static final RenderType RENDER_TYPE = CustomRenderTypes.floatingOrb(ORB_TEXTURE);
    private static final int MAX_FRAME = 10; // frame 0-10 are useful, frames 11-15 seems placeholders
    private static final int FRAMES_PER_ROW = 4;
    private static final float FRAME_SIZE = 1.0f / FRAMES_PER_ROW;
    private static final int ANIMATION_PERIOD = MAX_FRAME * 2;

    // Placement
    private static final double BASE_HEIGHT = 1.1;
    private static final float SCALE = 0.65f;
    // Motion (per tick)
    private static final double BOB_SPEED = 0.07;
    private static final float BOB_AMPLITUDE = 0.07f;
    private static final double SPIN_SPEED = 0.025;
    private static final double ANIMATION_SPEED = 0.6; // frames and color
    // Color
    private static final float BLUE_PHASE_OFFSET = 4.1887903f; // it's 4*PI/3
    private static final int ALPHA = 225;

    private final EntityRenderDispatcher entityRenderDispatcher;
    private final Matrix3f normalMatrix = new Matrix3f();

    public ExperienceInfuserBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.entityRenderDispatcher = context.getEntityRenderer();
    }

    @Override
    public void render(
            ExperienceInfuserBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay) {

        Level level = blockEntity.getLevel();
        if (level == null) {
            return;
        }

        double time = level.getGameTime() + (double) partialTick;

        poseStack.pushPose();
        poseStack.translate(
                0.5,
                BASE_HEIGHT + Mth.sin(phase(time, BOB_SPEED)) * BOB_AMPLITUDE, // position above the block and floating
                0.5);
        poseStack.scale(SCALE, SCALE, SCALE); // set size
        poseStack.mulPose(entityRenderDispatcher.cameraOrientation()); // face the camera
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0f)); // turn the front face toward the camera
        normalMatrix.set(poseStack.last().normal()); // save normal before rotation, it impacts shading
        poseStack.mulPose(Axis.ZP.rotation(phase(time, SPIN_SPEED))); // rotate the orb in the camera plane
        renderOrb(poseStack, buffer, time);
        poseStack.popPose();
    }

    private void renderOrb(PoseStack poseStack, MultiBufferSource buffer, double time) {
        // select which orb animation frame to render depending on time
        int step = (int) ((long) (time * ANIMATION_SPEED) % ANIMATION_PERIOD);
        int frame = (step <= MAX_FRAME ? step : ANIMATION_PERIOD - step);
        // UV coordinates of the selected frame
        int column = (frame % FRAMES_PER_ROW);
        int row = (frame / FRAMES_PER_ROW);
        float u0 = column * FRAME_SIZE;
        float v0 = row * FRAME_SIZE;
        float u1 = u0 + FRAME_SIZE;
        float v1 = v0 + FRAME_SIZE;

        // calculate color
        float colorPhase = phase(time, ANIMATION_SPEED);
        int red = (int) ((Mth.sin(colorPhase) + 1.0f) * 127.5f);
        int green = 255;
        int blue = (int) ((Mth.sin(colorPhase + BLUE_PHASE_OFFSET) + 1.0f) * 25.5f);

        //MultiBufferSource buffer = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer vertexConsumer = buffer.getBuffer(RENDER_TYPE);
        PoseStack.Pose pose = poseStack.last();
        // Front-facing quad
        vertex(vertexConsumer, pose, -0.5f, -0.5f, u0, v1, red, green, blue);
        vertex(vertexConsumer, pose, 0.5f, -0.5f, u1, v1, red, green, blue);
        vertex(vertexConsumer, pose, 0.5f, 0.5f, u1, v0, red, green, blue);
        vertex(vertexConsumer, pose, -0.5f, 0.5f, u0, v0, red, green, blue);
    }

    private void vertex(
            VertexConsumer consumer,
            PoseStack.Pose pose,
            float x,
            float y,
            float u,
            float v,
            int red,
            int green,
            int blue) {
        consumer.vertex(pose.pose(), x, y, 0.0f)
                .color(red, green, blue, ALPHA)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(normalMatrix, 0.0f, 1.0f, 0.0f)
                .endVertex();
    }

    /**
     * helper to wrap "time * speed" into [0, 2π) in double, then cast - seamless for sin/rotation.
     */
    private static float phase(double time, double speed) {
        return (float) ((time * speed) % (2.0 * Math.PI));
    }
}
