package dev.goodcontent.fixture;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** A controlled flat world. Only built with -Pfixture, never in the runtime JAR. */
@Mod("clearance_test_driver")
@Mod.EventBusSubscriber(modid = "clearance_test_driver", value = Dist.CLIENT)
public final class VisualCheck {
    private static final List<Sample> samples = new ArrayList<>();
    private static boolean started;
    private static int ticks, frame;

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (!started && mc.getOverlay() == null && (mc.screen instanceof TitleScreen
                || mc.screen instanceof AccessibilityOnboardingScreen)) {
            started = true;
            mc.options.pauseOnLostFocus = false;
            mc.options.renderDistance().set(3);
            mc.options.simulationDistance().set(5);
            mc.options.hideGui = true;
            mc.getTutorial().setStep(TutorialSteps.NONE);
            GameRules rules = new GameRules();
            rules.getRule(GameRules.RULE_SPAWN_RADIUS).set(0, null);
            rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
            rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
            mc.createWorldOpenFlows().createFreshLevel("clearance-" + System.currentTimeMillis(),
                    new LevelSettings("Clearance", GameType.CREATIVE, false, Difficulty.PEACEFUL,
                            true, rules, WorldDataConfiguration.DEFAULT), new WorldOptions(245, false, false),
                    r -> r.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT)
                            .value().createWorldDimensions());
            return;
        }
        if (mc.player == null || mc.screen != null || mc.getOverlay() != null) return;
        mc.player.setYRot(0);
        mc.player.setXRot(0);
        if (++ticks == 35) {
            for (int i = 0; i < 12; i++) {
                Sample sample = new Sample(mc, i);
                samples.add(sample);
                mc.particleEngine.add(sample);
            }
        }
    }

    @SubscribeEvent
    public static void render(TickEvent.RenderTickEvent event) throws IOException {
        Minecraft mc = Minecraft.getInstance();
        if (ticks < 60 || mc.player == null || mc.screen != null || frame > 24) return;
        if (event.phase == TickEvent.Phase.START) {
            mc.options.setCameraType(frame >= 20 ? CameraType.THIRD_PERSON_BACK : CameraType.FIRST_PERSON);
            // Pin the idle arm animation for the pixel-identical third-person control.
            if (frame >= 20) {
                mc.player.tickCount = 0;
                net.minecraft.client.Timer timer = net.minecraftforge.fml.util.ObfuscationReflectionHelper
                        .getPrivateValue(Minecraft.class, mc, "f_90991_");
                timer.partialTick = 0.5f;
            }
            Vec3 eye = mc.gameRenderer.getMainCamera().getPosition();
            for (Sample s : samples) s.place(eye, frame);
        } else {
            if (frame <= 15 || frame == 24) {
                try (var pixels = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
                    pixels.writeToFile(new java.io.File(mc.gameDirectory, "frame-" + frame + ".png"));
                }
                System.out.println("CLEARANCE_FRAME " + frame + " " + mc.gameRenderer.getMainCamera().getPosition());
            }
            if (++frame == 25) mc.stop();
        }
    }

    private static final class Sample extends TextureSheetParticle {
        private final int index;
        Sample(Minecraft mc, int index) {
            super(mc.level, 0, 0, 0);
            this.index = index;
            TextureAtlas atlas = (TextureAtlas) mc.getTextureManager().getTexture(TextureAtlas.LOCATION_PARTICLES);
            setSprite(atlas.getSprite(ResourceLocation.fromNamespaceAndPath("minecraft", "generic_6")));
            quadSize = index < 2 ? 0.078f : 0.044f;
            if (index % 2 == 0) setColor(1f, 0.8f, 0.18f);
            else setColor(0.12f, 0.91f, 1f);
            alpha = index % 2 == 0 ? 1f : 0.8f;
        }
        void place(Vec3 eye, int frame) {
            double distance = index < 2 ? (frame == 0 || frame >= 20 ? 0.33 : 0.40 + 0.05 * (frame - 1))
                    : (index < 6 ? 0.41 : index < 8 ? 0.75 : 1.45);
            double u = switch (index) {
                case 0, 1 -> 0.28;
                case 2, 3 -> 0.62;
                case 4, 5 -> 0.04;
                case 6, 7 -> 0.70;
                default -> 0.92;
            };
            double v = switch (index) {
                case 0, 1 -> 0;
                case 2, 3, 8, 9 -> 0.27;
                case 4, 5 -> index == 4 ? -0.34 : 0.34;
                default -> -0.27;
            };
            Vec3 p = eye.add(new Vec3(index % 2 == 0 ? u : -u, v, 1).normalize().scale(distance));
            setPos(p.x, p.y, p.z);
            xo = x; yo = y; zo = z;
        }
        @Override public void tick() {}
        @Override protected int getLightColor(float tick) { return 0xf000f0; }
        @Override public ParticleRenderType getRenderType() {
            return index % 2 == 0 ? ParticleRenderType.PARTICLE_SHEET_OPAQUE
                    : ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }
    }
}
