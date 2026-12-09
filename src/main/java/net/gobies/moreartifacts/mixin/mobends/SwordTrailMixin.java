package net.gobies.moreartifacts.mixin.mobends;

import com.mojang.blaze3d.vertex.PoseStack;
import goblinbob.mobends.core.client.TrailRenderQueue;
import goblinbob.mobends.standard.client.renderer.entity.SwordTrail;
import net.gobies.moreartifacts.init.MAItems;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SwordTrail.class)
public class SwordTrailMixin {

    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lgoblinbob/mobends/core/client/TrailRenderQueue;vertex(FFFI)V",
                    remap = false
            ),
            remap = false
    )
    private void redirectTrailColor(float x, float y, float z, int color, PoseStack poseStack, LivingEntity entity, float modelScale) {
        if (entity.getMainHandItem().is(MAItems.DemonSlayer.get())) {
            color = (color & 0xFF000000) | 0x00A50B25;
        }
        TrailRenderQueue.vertex(x, y, z, color);
    }
}