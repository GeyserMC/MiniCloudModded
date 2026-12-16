plugins {
    id("dev.architectury.loom-no-remap")
    id("architectury-plugin")
}

architectury {
    common((property("enabled_platforms") as String).split(","))
}

// Cloud comes from the `shade` configuration set up in the root build script.
val shade: Configuration = configurations.getByName("shade")
configurations.named("implementation") { extendsFrom(shade) }

dependencies {
    // Provides Mixin (for the shared mixins in common) and the @Environment annotations,
    // which Architectury rewrites per platform. Do NOT use other Fabric Loader classes from common code.
    implementation("net.fabricmc:fabric-loader:${property("fabric_loader_version")}")
}

// The published common jar: common's own classes plus everything in `shade`. The plain `jar` is
// left alone: it is what the platform jars merge in, and they shade cloud in themselves.
val shadedJar = tasks.register<Jar>("shadedJar") {
    archiveClassifier = "shaded"
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    manifest.from(tasks.jar.get().manifest)
    from(sourceSets.main.map { it.output })
    inputs.files(shade)
    from({ shade.map { zipTree(it) } }) {
        exclude("META-INF/MANIFEST.MF", "module-info.class", "META-INF/versions/*/module-info.class")
    }
}
tasks.assemble { dependsOn(shadedJar) }

// Published without a dependency list: everything common needs at runtime is either shaded in
// or provided by Minecraft and the mod loader.
extensions.configure<PublishingExtension> {
    publications.named<MavenPublication>("mavenJava") {
        artifact(shadedJar) { classifier = null }
    }
}
