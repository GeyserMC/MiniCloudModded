plugins {
    id("dev.architectury.loom-no-remap")
    id("architectury-plugin")
}

architectury {
    common((property("enabled_platforms") as String).split(","))
}

dependencies {
    // cloud-brigadier is declared as an `api` dependency in the root build script.

    // Provides Mixin (for the shared mixins in common) and the @Environment annotations,
    // which Architectury rewrites per platform. Do NOT use other Fabric Loader classes from common code.
    implementation("net.fabricmc:fabric-loader:${property("fabric_loader_version")}")
}

// Architectury gives the common jar a `dev` classifier; drop it so the published artifact is the
// main jar (common-<version>.jar), which Maven-only consumers expect.
tasks.jar { archiveClassifier = "" }
