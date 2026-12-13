package de.txmmy01.itemsize.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import de.txmmy01.itemsize.config.ItemSizeConfig;
import de.txmmy01.itemsize.mixin.access.ItemSizeRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public abstract class ItemEntityRendererMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void itemsize$extract(ItemEntity entity, ItemEntityRenderState state,
                                  float partialTick, CallbackInfo ci) {
        ((ItemSizeRenderState) state).itemsize$setScale(
                ItemSizeConfig.getScale(entity.getItem().getItem()));
    }

    @Inject(method = "submit", at = @At("HEAD"))
    private void itemsize$scaleBeforeSubmit(ItemEntityRenderState state, PoseStack poseStack,
                                            SubmitNodeCollector collector, CameraRenderState camera,
                                            CallbackInfo ci) {
        poseStack.pushPose();
        float scale = ((ItemSizeRenderState) state).itemsize$getScale();
        poseStack.scale(scale, scale, scale);
    }

    @Inject(method = "submit", at = @At("RETURN"))
    private void itemsize$restoreAfterSubmit(ItemEntityRenderState state, PoseStack poseStack,
                                             SubmitNodeCollector collector, CameraRenderState camera,
                                             CallbackInfo ci) {
        poseStack.popPose();
    }
}
