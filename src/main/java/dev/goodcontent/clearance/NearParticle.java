package dev.goodcontent.clearance;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;

public interface NearParticle {
    void clearance$draw(VertexConsumer buffer, Camera camera, float partialTick, BufferBuilder fading);
}
