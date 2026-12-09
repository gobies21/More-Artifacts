package net.gobies.moreartifacts.entity.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.gobies.moreartifacts.MoreArtifacts;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class DemonicSlashRenderer extends EntityRenderer<DemonicSlashProjectile> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(MoreArtifacts.MOD_ID, "textures/entity/demonic_slash.png");

    public DemonicSlashRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(DemonicSlashProjectile entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();

        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTick, entity.yRotO, entity.getYRot()) + 180.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp(partialTick, entity.xRotO, entity.getXRot())));
        poseStack.scale(2.5F, 1.0F, 2.5F);

        float alpha = entity.tickCount > 30 ? Math.max(0.0F, 1.0F - (entity.tickCount - 30 + partialTick) / 5.0F) : 0.95F;
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE));
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();

        addVertex(consumer, pose, normal, -0.8F,  0.001F, -0.6F, 0.0F, 0.0F,  1.0F, alpha);
        addVertex(consumer, pose, normal, -0.8F,  0.001F,  0.6F, 0.0F, 1.0F,  1.0F, alpha);
        addVertex(consumer, pose, normal,  0.8F,  0.001F,  0.6F, 1.0F, 1.0F,  1.0F, alpha);
        addVertex(consumer, pose, normal,  0.8F,  0.001F, -0.6F, 1.0F, 0.0F,  1.0F, alpha);

        addVertex(consumer, pose, normal, -0.8F, -0.001F, -0.6F, 0.0F, 0.0F, -1.0F, alpha);
        addVertex(consumer, pose, normal,  0.8F, -0.001F, -0.6F, 1.0F, 0.0F, -1.0F, alpha);
        addVertex(consumer, pose, normal,  0.8F, -0.001F,  0.6F, 1.0F, 1.0F, -1.0F, alpha);
        addVertex(consumer, pose, normal, -0.8F, -0.001F,  0.6F, 0.0F, 1.0F, -1.0F, alpha);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    private static void addVertex(VertexConsumer consumer, Matrix4f pose, Matrix3f normal, float x, float y, float z, float u, float v, float ny, float alpha) {
        consumer.vertex(pose, x, y, z).color(1.0F, 1.0F, 1.0F, alpha).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(normal, 0.0F, ny, 0.0F).endVertex();
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull DemonicSlashProjectile entity) {
        return TEXTURE;
    }
}