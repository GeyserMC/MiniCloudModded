plugins {
    id("dev.architectury.loom-no-remap")
    id("architectury-plugin")
}

architectury {
    platformSetupLoomIde()
    neoForge()
}

val common: Configuration = configurations.create("common") {
    isCanBeResolved = true
    isCanBeConsumed = false
}

// The production-transformed common jar, merged into this platform's jar.
val bundle: Configuration = configurations.create("bundle") {
    isCanBeResolved = true
    isCanBeConsumed = false
}

configurations {
    compileClasspath { extendsFrom(common) }
    runtimeClasspath { extendsFrom(common) }
    named("developmentNeoForge") { extendsFrom(common) }
}

repositories {
    maven("https://maven.neoforged.net/releases") { name = "NeoForged" }
}

dependencies {
    "neoForge"("net.neoforged:neoforge:${property("neoforge_version")}")

    common(project(":common")) { isTransitive = false }
    bundle(project(path = ":common", configuration = "transformProductionNeoForge"))
}

tasks.processResources {
    val props = mapOf(
        "version" to project.version.toString(),
        "mod_id" to project.property("mod_id"),
        "mod_name" to project.property("mod_name"),
        "minecraft_version" to project.property("minecraft_version"),
        "neoforge_version" to project.property("neoforge_version"),
    )
    inputs.properties(props)
    filesMatching("META-INF/neoforge.mods.toml") { expand(props) }
}

// No remapJar on unobfuscated versions: `jar` is the shipped artifact. Loom nests the
// `include` jars into it, and the common classes are merged in here.
tasks.jar {
    inputs.files(bundle)
    from({ bundle.map { zipTree(it) } }) {
        exclude("META-INF/MANIFEST.MF")
    }
}
