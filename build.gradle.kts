plugins {
    id("dev.architectury.loom-no-remap") version "1.17.495" apply false
    id("architectury-plugin") version "3.5.170"
}

val minecraftVersion = property("minecraft_version") as String
val javaVersion = (property("java_version") as String).toInt()

architectury {
    minecraft = minecraftVersion
}

allprojects {
    group = property("maven_group") as String
    version = property("mod_version") as String
}

subprojects {
    apply(plugin = "dev.architectury.loom-no-remap")
    apply(plugin = "architectury-plugin")
    apply(plugin = "maven-publish")

    extensions.configure<BasePluginExtension> {
        archivesName = "${rootProject.property("archives_name")}-${project.name}"
    }

    repositories {
        // Loom adds the Minecraft/Fabric repositories itself; only add repos for other mod dependencies here.
    }

    dependencies {
        "minecraft"("net.minecraft:minecraft:$minecraftVersion")
    }

    extensions.configure<JavaPluginExtension> {
        sourceCompatibility = JavaVersion.toVersion(javaVersion)
        targetCompatibility = JavaVersion.toVersion(javaVersion)
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release = javaVersion
    }

    // Libraries shaded into every published jar (unrelocated, since cloud types are part of
    // common's public API), along with all of their transitive dependencies.
    val shade = configurations.create("shade") {
        isCanBeResolved = true
        isCanBeConsumed = false
    }
    dependencies {
        "shade"("org.incendo:cloud-brigadier:${property("cloud_version")}")
    }

    // Every module is published as org.geysermc.minicloudmodded:<module>:<version>: each platform
    // jar (with common and cloud merged in) and common on its own (with cloud merged in).
    extensions.configure<PublishingExtension> {
        publications {
            create<MavenPublication>("mavenJava") {
                artifactId = project.name
            }
        }
        repositories {
            maven {
                name = "geysermc"
                url = uri(
                    if (version.toString().endsWith("-SNAPSHOT")) "https://repo.opencollab.dev/maven-snapshots"
                    else "https://repo.opencollab.dev/maven-releases"
                )
                credentials(PasswordCredentials::class)
            }
        }
    }
}

configure(listOf(project(":fabric"), project(":neoforge"))) {
    extensions.configure<PublishingExtension> {
        publications.named<MavenPublication>("mavenJava") { from(components["java"]) }
    }

    // Cloud is on the classpath for compiling and running, but kept out of the published
    // dependencies, since its classes are shaded straight into the platform jar.
    val shade = configurations.getByName("shade")
    configurations.named("compileClasspath") { extendsFrom(shade) }
    configurations.named("runtimeClasspath") { extendsFrom(shade) }

    tasks.named<Jar>("jar") {
        inputs.files(shade)
        from({ shade.map { zipTree(it) } }) {
            exclude("META-INF/MANIFEST.MF", "module-info.class", "META-INF/versions/*/module-info.class")
        }
    }
}
