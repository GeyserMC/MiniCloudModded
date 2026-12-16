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
    apply(plugin = "java-library")
    apply(plugin = "maven-publish")

    extensions.configure<BasePluginExtension> {
        archivesName = "${rootProject.property("archives_name")}-${project.name}"
    }

    repositories {
        // Loom adds the Minecraft/Fabric repositories itself; only add repos for other mod dependencies here.
    }

    configurations {
        create("transitiveInclude") {
            isCanBeResolved = true
            isCanBeConsumed = false
            extendsFrom(getByName("api"))

            exclude(group = "org.checkerframework")
            exclude(group = "org.apiguardian")
        }
    }

    dependencies {
        "minecraft"("net.minecraft:minecraft:$minecraftVersion")
        "api"("org.incendo:cloud-brigadier:${property("cloud_version")}")
    }

    extensions.configure<JavaPluginExtension> {
        sourceCompatibility = JavaVersion.toVersion(javaVersion)
        targetCompatibility = JavaVersion.toVersion(javaVersion)
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release = javaVersion
    }

    // Every module is published as org.geysermc.minicloudmodded:<module>:<version>: each platform
    // jar (with common merged in and cloud jar-in-jar'd) and common on its own. Cloud is also listed
    // as a dependency in every POM.
    extensions.configure<PublishingExtension> {
        publications {
            create<MavenPublication>("mavenJava") {
                artifactId = project.name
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
    // Jar-in-jar everything in `transitiveInclude` into the platform jar. Loom's `include` only
    // nests the dependencies listed in it directly, so each resolved module is added on its own.
    val transitiveInclude = configurations.getByName("transitiveInclude")
    configurations.named("include") {
        withDependencies {
            transitiveInclude.incoming.artifacts.artifacts
                .map { it.id.componentIdentifier }
                .filterIsInstance<ModuleComponentIdentifier>()
                .forEach { add(project.dependencies.create("${it.group}:${it.module}:${it.version}")) }
        }
    }
}
