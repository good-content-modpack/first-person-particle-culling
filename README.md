# First-Person Particle Culling

A client-only rendering mod for Minecraft 1.20.1, tested on Forge 47.4.29 with Java 17. Put `first-person-particle-culling-1.0.0.jar` in the client's `mods/` directory. No server installation, configuration or world migration is needed. Remove the JAR to roll back.

When looking through your own eyes, particles whose interpolated centers are within 0.5 blocks of the camera are not drawn. From 0.5 to 1 block their opacity is multiplied by a smoothstep curve. At and beyond 1 block the normal render call is unchanged. Simulation, particle settings, third-person cameras and other players' views are untouched.

This targets Forge's particle engine. Effects drawn outside that engine, overlays and custom renderers that ignore particle alpha may not fade. Large particles centered outside the radius can still overlap the view. Shader alpha cutoffs can affect the faintest part of the fade. This is not a guarantee against flashing effects.

## Build and review

Use JDK 17 and Python 3 (for Gradle wrapper bootstrap). `./gradlew verifyFull` runs the curve tests and stages the reobfuscated client JAR under `build/libs/`.

`./gradlew -Pfixture stageRuntimeJar` separately builds a **test driver, not for playing**, in `build/fixture/libs/`. Use only disposable 960×540 Forge profiles. The driver creates a fresh flat world, captures frames in the profile root and quits. It fixes the spawn, time of day and third-person idle pose. Do not install it in an existing profile.

1. In `before/` install only the driver. In `after/` install the same driver plus the client JAR. Launch both with the same offline profile name.
2. Optionally repeat in `before-shader/` and `after-shader/` with identical shader settings. The reviewed setup uses Embeddium 0.3.31, Oculus 1.8.0 and Mellow 3.5.1.
3. With Pillow 13, run `python3 review.py PATH_TO_PROFILES OUTPUT_DIRECTORY`. Inspect the matched views and the 15 consecutive center crops. The two central samples move from 0.40 to 1.10 blocks in 0.05-block steps. Yellow is an opaque-sheet particle and cyan is translucent. The outer samples stay at 1.45 blocks. Frame 0 shows a dense near-camera group, and frame 24 is the third-person control. Shader noise can vary between runs.

These are controlled visual tests, not full-pack or multiplayer playtest results.
