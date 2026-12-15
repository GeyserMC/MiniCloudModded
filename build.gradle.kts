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

    // Every module is published: each platform jar (with common merged in) and common on its own.
    extensions.configure<PublishingExtension> {
        publications {
            create<MavenPublication>("mavenJava") {
                artifactId = extensions.getByType<BasePluginExtension>().archivesName.get()
                from(components["java"])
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
    // Libraries the common code needs at runtime, jar-in-jar'd into each platform jar along with
    // all of their transitive dependencies (Loom's `include` only nests what's listed directly).
    val jarInJar = configurations.create("jarInJar") {
        isCanBeResolved = true
        isCanBeConsumed = false
    }
    configurations.named("implementation") { extendsFrom(jarInJar) }
    configurations.named("include") {
        withDependencies {
            jarInJar.incoming.artifacts.artifacts
                .map { it.id.componentIdentifier }
                .filterIsInstance<ModuleComponentIdentifier>()
                .forEach { add(project.dependencies.create("${it.group}:${it.module}:${it.version}")) }
        }
    }
    dependencies {
        "jarInJar"("org.incendo:cloud-brigadier:${property("cloud_version")}")
    }
}
