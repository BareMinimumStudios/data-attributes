plugins {
    `maven-publish`
    kotlin("jvm") version libs.versions.kotlin
    kotlin("plugin.serialization") version libs.versions.kotlin
    id("earth.terrarium.cloche") version "0.19.13"

}
val minecraftTarget = "1.20.1"
val targetSuffix = "1201"
val javaVersion = 17
val fabricLoaderVersion = libs.versions.fabric.loader.get()
val fabricApiVersion = "0.92.12+1.20.1"
val fabricKotlinVersion = "1.13.7+kotlin.2.2.21"
val forgeVersion = "47.4.20"
val kotlinForForgeVersion = "4.13.0"
group = "net.bms.data_attributes"
version = file("build.gradle.kts").readLines().single { it.startsWith("version = ") }.substringAfter('"').substringBefore('"')
val fixture = providers.gradleProperty("testFzzyEdit").orNull
require(fixture == null || fixture in setOf("client", "observer"))
val output = if (fixture == null) "out/1.20.1" else "out/fzzy-edit/1.20.1/$fixture"
layout.buildDirectory.set(layout.projectDirectory.dir(output))
repositories {
    cloche.librariesMinecraft()
    mavenCentral()
    cloche { main(); mavenFabric(); mavenForge() }
    maven("https://thedarkcolour.github.io/KotlinForForge/") { content { includeGroup("thedarkcolour") } }
    maven("https://maven.fzzyhmstrs.me/")
    maven("https://api.modrinth.com/maven") { content { includeGroup("maven.modrinth") } }
}
cloche {
    metadata {
        modId = "data_attributes"
        name = "Data Attributes"
        description = "A data-driven entity attribute framework with datapack and server configuration support."
        license = "BML-1.1"
        icon = "assets/data_attributes/icon.png"

        author {
            name = "karuzumi"
            contact = "https://github.com/karuzumi"
        }

        url = "https://github.com/BareMinimumStudios/data-attributes"
        sources = "https://github.com/BareMinimumStudios/data-attributes"
        issues = "https://github.com/BareMinimumStudios/data-attributes/issues"

        dependencies {
            dependency {
                modId = "minecraft"
                version {
                    start = minecraftTarget
                    end = "1.20.2"
                    endExclusive = true
                }
            }
        }

    }

    common {
        mappings { official() }
        mixins.from("src/1.20.1/main/resources/data_attributes.mixins.json")
        if (fixture != null) mixins.from("tests/server/client/1.20.1/data_attributes.fzzy-edit.mixins.json")
        sourceSet.resources.exclude("data_attributes.mixins.json")
    }
    fabric("fabric:$minecraftTarget") {
        minecraftVersion = minecraftTarget
        loaderVersion = fabricLoaderVersion
        includedClient()
        runs { server(); client() }
        dependencies {
            // Modrinth artifacts bundle these libraries, but dev remapping strips nested jars.
            runtimeOnly("blue.endless:jankson:1.2.3")
            runtimeOnly("net.peanuuutz.tomlkt:tomlkt-jvm:0.3.7")
            modRuntimeOnly("me.lucko:fabric-permissions-api:0.3.1") { isTransitive = false }
            fabricApi(fabricApiVersion.substringBefore('+'))
            modImplementation("net.fabricmc:fabric-language-kotlin:$fabricKotlinVersion")
            modImplementation("maven.modrinth:fzzy-config:JHYH0fYB")
            compileOnly(libs.mixinextras)
            implementation(libs.kotlinx.serialization.json)
        }
        metadata {
            dependencies {
                dependency { modId = "java"; version(javaVersion.toString()) }
                dependency { modId = "fabric-api"; version(fabricApiVersion) }
                dependency { modId = "fabric-language-kotlin"; version(fabricKotlinVersion) }
                dependency { modId = "fzzy_config"; version("0.7.7") }
            }
            entrypoint("client") {
                value.set("net.bms.data_attributes.DataAttributesFabricClientEntrypoint")
                adapter.set("kotlin")
            }
            entrypoint("main") {
                value.set("net.bms.data_attributes.DataAttributesFabricEntrypoint")
                adapter.set("kotlin")
            }
        }
    }
    forge("forge:$minecraftTarget") {
        sourceSet.resources.srcDir("src/1.20.1/forge/resources")
        minecraftVersion = minecraftTarget
        loaderVersion = forgeVersion
        runs { server(); client() }
        dependencies {
            modImplementation("thedarkcolour:kotlinforforge:$kotlinForForgeVersion")
            modImplementation("maven.modrinth:fzzy-config:53kg5uoF")
            include("io.github.llamalad7:mixinextras-forge:0.5.3")
            modRuntimeOnly("io.github.llamalad7:mixinextras-forge:0.5.3")
            compileOnly(libs.mixinextras)
            implementation(libs.kotlinx.serialization.json)
        }
        metadata {
            modLoader = "kotlinforforge"
            loaderVersion { start = kotlinForForgeVersion }
            blurLogo = false
            dependencies {
                dependency { modId = "forge"; version(forgeVersion) }
                dependency { modId = "kotlinforforge"; version(kotlinForForgeVersion) }
                dependency { modId = "fzzy_config"; version("0.7.7") }
            }
        }
    }
}
tasks.matching { it.name.startsWith("accessWidenFabric1201") }.configureEach {
    dependsOn("generateFabric1201MappingsArtifact")
}

// Share unchanged code with 1.21.1. A file at the same path under 1.20.1 overrides it.
val legacySources = tasks.register<Sync>("legacySources") {
    val overrides = project.file("src/1.20.1/main")
    // Translate API spellings only in the generated 1.20.1 compile inputs.
    from(listOf("src/main", "src/shared", "src/fabric")) {
        exclude("**/DataAttributesFabric*Entrypoint.kt", "**/FabricAttributesReloadListener.kt")
        filesMatching("**/*.kt") {
            filter { line: String ->
                line.replace("ResourceLocation.fromNamespaceAndPath(", "ResourceLocation(")
                    .replace("Holder<Attribute>", "Attribute")
                    .replace("attribute.value()", "attribute")
                    .replace("ATTRIBUTE.getHolder(key).getOrNull()", "ATTRIBUTE.get(key)")
            }
        }
        filesMatching(listOf("**/ItemFields.java", "**/IAttributeInstance.java")) {
            filter { line: String ->
                line.replace("net.minecraft.resources.ResourceLocation", "java.util.UUID")
                    .replace("ResourceLocation", "UUID").replace("_ID", "_UUID")
            }
        }
        filesMatching(listOf("**/ItemHelper.java", "**/ItemMixin.java", "**/MutableAttributeMap.java", "**/PlayerMixin.java")) {
            filter { line: String ->
                line.replace("Holder<SoundEvent>", "SoundEvent").replace("Holder<Attribute>", "Attribute")
                    .replace("Lnet/minecraft/core/Holder;", "Lnet/minecraft/world/entity/ai/attributes/Attribute;")
            }
        }
        include("java/**", "kotlin/**")
        exclude { !it.isDirectory && overrides.resolve(it.path).isFile }
    }
    from(overrides) { include("java/**", "kotlin/**") }
    into(layout.buildDirectory.dir("generated/legacy"))
}
sourceSets.main {
    java.setSrcDirs(emptyList<String>())
    resources.setSrcDirs(listOf("src/main/resources"))
    resources.exclude("data_attributes.mixins.json")
}
kotlin {
    jvmToolchain(javaVersion)
    sourceSets.named("main") { kotlin.setSrcDirs(emptyList<String>()) }
    for (loader in listOf("fabric", "forge")) {
        val name = "$loader$targetSuffix"
        sourceSets.named(name) {
            if (loader == "fabric") kotlin.srcDir("src/fabric/kotlin/net/bms/data_attributes/resource")
            kotlin.srcDirs(listOf(legacySources, "src/1.20.1/$loader/kotlin"))
        }
        project.sourceSets.named(name) {
            java.setSrcDirs(listOf(legacySources, "src/1.20.1/$loader/java"))
            if (fixture != null) java.srcDir("tests/server/client/1.20.1")
        }
    }
}
dependencies {
    testImplementation(kotlin("test-junit"))
    testRuntimeOnly("junit:junit:4.13.2")
}
tasks.named<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>("compileTestKotlin") {
    source("src/shared/kotlin/net/bms/data_attributes/util/AttributeMigration.kt")
}
tasks.withType<ProcessResources>().configureEach { from("LICENSE") }

// Cloche remaps fmlloader for the bootstrap layer. Forge's legacy classpath
// must reference that same JAR instead of discovering a second fmlloader module.
tasks.named("writeForge1201LegacyClasspath") {
    val loader = sourceSets["forge1201"].runtimeClasspath.filter { it.name.startsWith("fmlloader-") }
    inputs.files(loader)
    doLast {
        val list = outputs.files.singleFile
        val mapped = loader.singleFile
        // Forge looks up the game by prefix. Both jars match, so put resources last.
        val paths = list.readLines().sortedBy { it.endsWith("-client-extra.jar") }
        list.writeText(paths.joinToString("\n") {
            if (file(it).name.startsWith("fmlloader-")) mapped.absolutePath else it
        })
    }
}
