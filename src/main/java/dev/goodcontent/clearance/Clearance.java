package dev.goodcontent.clearance;

import net.minecraftforge.fml.common.Mod;

@Mod("first_person_particle_culling")
public final class Clearance {
    public static float opacity(double distanceSquared) {
        if (distanceSquared <= 0.25) return 0;
        if (distanceSquared >= 1) return 1;
        double t = Math.sqrt(distanceSquared) * 2 - 1;
        return (float) (t * t * (3 - 2 * t));
    }
}
