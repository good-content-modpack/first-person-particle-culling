package dev.goodcontent.clearance.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.goodcontent.clearance.NearParticle;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
abstract class ParticleEngineMixin {
    @Unique private final BufferBuilder clearance$fading = new BufferBuilder(4096);
    // Forge adds the Frustum overload; only the vanilla calls inside it need remapping.
    @Unique private static final String CLEARANCE_RENDER = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;Lnet/minecraft/client/renderer/LightTexture;Lnet/minecraft/client/Camera;FLnet/minecraft/client/renderer/culling/Frustum;)V";

    @Redirect(method = CLEARANCE_RENDER,
            remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/client/particle/Particle;render(Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/client/Camera;F)V"))
    private void clearance$render(Particle particle, VertexConsumer buffer, Camera camera, float partialTick) {
        Minecraft client = Minecraft.getInstance();
        if (camera.isDetached() || camera.getEntity() != client.player || client.player == null
                || !client.options.getCameraType().isFirstPerson()) {
            particle.render(buffer, camera, partialTick);
        } else {
            ((NearParticle) particle).clearance$draw(buffer, camera, partialTick, clearance$fading);
        }
    }

    // Opaque and lit batches disable blending. Draw only their fading quads in a
    // separate pass while the same shader and texture are still bound.
    @Inject(method = CLEARANCE_RENDER, remap = false, at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/client/particle/ParticleRenderType;end(Lcom/mojang/blaze3d/vertex/Tesselator;)V",
            shift = At.Shift.AFTER))
    private void clearance$flush(CallbackInfo ci) {
        if (!clearance$fading.building()) return;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        try {
            BufferUploader.drawWithShader(clearance$fading.end());
        } finally {
            RenderSystem.disableBlend();
        }
    }
}
