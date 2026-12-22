package dev.goodcontent.clearance.mixin;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.particle.ParticleRenderType;
import dev.goodcontent.clearance.Clearance;
import dev.goodcontent.clearance.NearParticle;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.Particle;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Particle.class)
abstract class ParticleMixin implements NearParticle {
    @Shadow protected double x, y, z, xo, yo, zo;
    @Shadow protected float alpha;
    @Shadow public abstract void render(VertexConsumer buffer, Camera camera, float partialTick);

    @Shadow public abstract ParticleRenderType getRenderType();

    @Override
    public void clearance$draw(VertexConsumer buffer, Camera camera, float partialTick, BufferBuilder fading) {
        double distanceSquared = camera.getPosition().distanceToSqr(
                Mth.lerp(partialTick, xo, x), Mth.lerp(partialTick, yo, y), Mth.lerp(partialTick, zo, z));
        float opacity = Clearance.opacity(distanceSquared);
        if (opacity == 0) return;
        if (opacity == 1) {
            render(buffer, camera, partialTick);
            return;
        }
        ParticleRenderType type = getRenderType();
        if (type == ParticleRenderType.PARTICLE_SHEET_OPAQUE || type == ParticleRenderType.PARTICLE_SHEET_LIT) {
            if (!fading.building()) fading.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
            buffer = fading;
        }
        float original = alpha;
        try {
            alpha *= opacity;
            render(buffer, camera, partialTick);
        } finally {
            alpha = original;
        }
    }
}
