plugins {
    id("net.minecraftforge.gradle") version "6.0.54"
    id("org.spongepowered.mixin") version "0.7.38"
}
group = "dev.goodcontent"
version = "1.0.0"
java.toolchain.languageVersion.set(JavaLanguageVersion.of(17))
// Build the disposable screenshot driver independently of the shipping mod.
val fixture = hasProperty("fixture")
if (fixture) {
    layout.buildDirectory.set(file("build/fixture"))
    base.archivesName.set("clearance-test-driver")
    sourceSets.test { java.setSrcDirs(listOf("src/visualTest/java")) }
    sourceSets.main {
        java.setSrcDirs(listOf("src/visual/java"))
        resources.setSrcDirs(listOf("src/visual/resources"))
    }
}
repositories { mavenCentral(); maven("https://maven.minecraftforge.net") }
minecraft {
    mappings("official", "1.20.1")
}
dependencies {
    minecraft("net.minecraftforge:forge:1.20.1-47.4.29")
    if (!fixture) annotationProcessor("org.spongepowered:mixin:0.8.5:processor")
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
}
if (!fixture) mixin {
    add(sourceSets.main.get(), "clearance.refmap.json")
    config("clearance.mixins.json")
}
tasks.test { useJUnitPlatform() }
tasks.jar {
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
    finalizedBy("reobfJar")
}
val stageRuntimeJar by tasks.registering(Copy::class) {
    dependsOn("reobfJar")
    from(layout.buildDirectory.file("reobfJar/output.jar"))
    into(layout.buildDirectory.dir("libs"))
    rename { "${base.archivesName.get()}-${project.version}.jar" }
}
tasks.register("verifyFull") { dependsOn("check", stageRuntimeJar) }
