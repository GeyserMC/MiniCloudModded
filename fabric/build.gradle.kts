plugins {
    id("dev.architectury.loom-no-remap")
    id("architectury-plugin")
}

architectury {
    platformSetupLoomIde()
    fabric()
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
    named("developmentFabric") { extendsFrom(common) }
}

dependencies {
    implementation("net.fabricmc:fabric-loader:${property("fabric_loader_version")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")

    common(project(":common")) { isTransitive = false }
    bundle(project(path = ":common", configuration = "transformProductionFabric"))
}

tasks.processResources {
    val props = mapOf(
        "version" to project.version.toString(),
        "mod_id" to project.property("mod_id"),
        "mod_name" to project.property("mod_name"),
        "minecraft_version" to project.property("minecraft_version"),
        "fabric_loader_version" to project.property("fabric_loader_version"),
        "java_version" to project.property("java_version"),
    )
    inputs.properties(props)
    filesMatching("fabric.mod.json") { expand(props) }
}

// No remapJar on unobfuscated versions: `jar` is the shipped artifact. Loom nests the
// `include` jars into it, and the common classes are merged in here.
tasks.jar {
    inputs.files(bundle)
    from({ bundle.map { zipTree(it) } }) {
        exclude("META-INF/MANIFEST.MF")
    }
}
