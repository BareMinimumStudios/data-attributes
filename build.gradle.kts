import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    `maven-publish`
    kotlin("jvm") version libs.versions.kotlin
    kotlin("plugin.serialization") version libs.versions.kotlin
    alias(libs.plugins.cloche)
}

group = "net.bms.data_attributes"
version = "3.1.2"
val minecraftTarget = providers.gradleProperty("minecraftTarget").getOrElse("1.21.1")
val modern = minecraftTarget == "26.3"
val sourceRoot = if (modern) "src/26.3" else "src"
val fzzyEditFixture = providers.gradleProperty("testFzzyEdit").orNull
require(fzzyEditFixture == null || fzzyEditFixture in setOf("client", "server"))
val testFzzyEdit = fzzyEditFixture == "client"
if (fzzyEditFixture != null) {
    layout.buildDirectory.set(layout.projectDirectory.dir("out/fzzy-edit/$minecraftTarget/$fzzyEditFixture"))
} else if (modern) {
    layout.buildDirectory.set(layout.projectDirectory.dir("out/26.3"))
}

repositories {
    cloche.librariesMinecraft()

    cloche {
        main()
        mavenFabric()
        mavenForge()
        mavenNeoforgedMeta()
        mavenNeoforged()
        mavenParchment()
    }

    maven("https://thedarkcolour.github.io/KotlinForForge/")
    if (modern) maven("https://repo.nyon.dev/releases") { content { includeGroup("dev.nyon") } }
    maven("https://maven.terraformersmc.com/releases/") { content { includeGroup("com.terraformersmc") } }
    maven {
        name = "FzzyMaven"
        url = uri("https://maven.fzzyhmstrs.me/")
    }
    mavenCentral()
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
                    end = if (modern) "26.3.1" else "1.21.2"
                    endExclusive = true
                }
            }
        }

    }

    common {
        mixins.from("$sourceRoot/main/data_attributes.mixins.json")
        if (testFzzyEdit) mixins.from("tests/server/client/data_attributes.fzzy-edit.mixins.json")

        if (!modern) mappings {
            official()
        }

        dependencies {
            implementation(libs.kotlinx.serialization.json)
            compileOnly(libs.mixinextras)
        }
    }

    minecraftVersion = minecraftTarget

    neoforge {
        loaderVersion = libs.versions.neoforge.loader

        runs {
            server()
            client()
        }

        dependencies {
            modImplementation(libs.neoforge.language.kotlin)
            modImplementation(libs.fzzy.config.neoforge)
        }

        metadata {
            if (modern) withToml {
                val toml = asString()
                val field = toml.indexOf("logoFile =")
                check(field >= 0) { "Missing NeoForge icon field" }
                toml.replace(field, field + "logoFile".length, "iconFile")
            }
            modLoader = "kotlinforforge"
            loaderVersion {
                start = libs.versions.neoforge.language.kotlin.get()
            }
            blurLogo = false
            dependencies {
                dependency {
                    modId = "kotlinforforge"
                    version(libs.versions.neoforge.language.kotlin.get())
                }
                dependency {
                    modId = "fzzy_config"
                    version(libs.versions.fzzy.neoforge.get())
                }
            }
        }
    }

    fabric {
        loaderVersion = libs.versions.fabric.loader

        includedClient()

        runs {
            server()
            client()
        }

        dependencies {
            fabricApi(libs.versions.fabric.api)
            modImplementation(libs.fabric.language.kotlin)
            modImplementation(libs.fzzy.config.fabric)
        }

        metadata {
            dependencies {
                dependency {
                    modId = "fabric-api"
                    version(libs.versions.fabric.api.get())
                }
                dependency {
                    modId = "fabric-language-kotlin"
                    version(libs.versions.fabric.language.kotlin.get())
                }
                dependency {
                    modId = "fzzy_config"
                    version(libs.versions.fzzy.fabric.get())
                }
            }

            entrypoint("main") {
                adapter = "kotlin"
                value = "net.bms.data_attributes.DataAttributesFabricEntrypoint"
            }
            entrypoint("client") {
                adapter = "kotlin"
                value = "net.bms.data_attributes.DataAttributesFabricClientEntrypoint"
            }
        }
    }
}

kotlin {
    jvmToolchain(if (modern) 25 else 21)
    if (!modern) sourceSets.named("main") { kotlin.srcDir("src/shared/kotlin") }
    if (modern) {
        sourceSets.named("main") { kotlin.setSrcDirs(emptyList<String>()) }
        for (loader in listOf("fabric", "neoforge")) {
            sourceSets.named(loader) {
                kotlin.setSrcDirs(listOf("$sourceRoot/main/kotlin", "$sourceRoot/$loader/kotlin", "src/shared/kotlin"))
            }
        }
    }
    compilerOptions {
        freeCompilerArgs = listOf("-Xmulti-platform", "-Xexpect-actual-classes") +
            if (modern) emptyList() else listOf("-Xno-check-actual")
    }
}

dependencies {
    testImplementation(kotlin("test-junit"))
    testRuntimeOnly("junit:junit:4.13.2")
}

tasks.withType<ProcessResources>().configureEach {
    from("LICENSE")
}


if (modern) {
    sourceSets.named("main") {
        java.setSrcDirs(emptyList<String>())
        resources.setSrcDirs(listOf("$sourceRoot/main/resources"))
    }
    for (loader in listOf("fabric", "neoforge")) {
        sourceSets.named(loader) {
            java.setSrcDirs(listOf("$sourceRoot/main/java", "$sourceRoot/$loader/java"))
            resources.setSrcDirs(listOf("$sourceRoot/$loader/resources"))
        }
    }
}


if (modern) {
    tasks.withType<KotlinCompile>().matching {
        it.name == "compileFabricKotlin" || it.name == "compileNeoforgeKotlin"
    }.configureEach {
        source(fileTree("$sourceRoot/main/java") { include("**/*.java") })
    }
}


if (testFzzyEdit) {
    for (loader in listOf("Fabric", "Neoforge")) {
        tasks.named<JavaCompile>("compile${loader}Java") {
            source(file("tests/server/client/FzzyEditClientMixin.java"))
        }
    }
}


// The modern common compilation is intentionally empty. Compile the standalone
// migration utility into the modern test source set as well as the loader JARs.
if (modern) {
    tasks.named<KotlinCompile>("compileTestKotlin") {
        source("src/shared/kotlin/net/bms/data_attributes/util/AttributeMigration.kt")
    }
}
