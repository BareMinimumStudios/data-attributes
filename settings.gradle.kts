rootProject.name = "Data Attributes"

pluginManagement {
    repositories {
        maven("https://maven.neoforged.net/releases")
        maven("https://libraries.minecraft.net")
        maven("https://maven.fabricmc.net/")
        maven("https://maven.msrandom.net/repository/cloche/")
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    versionCatalogs.create("libs") {
        val target = providers.gradleProperty("minecraftTarget").getOrElse("1.21.1")
        require(target in setOf("1.20.1", "1.21.1", "26.3")) { "Unsupported Minecraft target: $target" }
        from(files(if (target == "26.3") "libraries-26.3.toml" else "libraries.toml"))
    }
}
if (providers.gradleProperty("minecraftTarget").orNull == "1.20.1") {
    rootProject.buildFileName = "legacy.gradle.kts"
}
