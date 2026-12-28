<p align="center">
  <img src="docs/assets/data-attributes-banner.webp" alt="Data Attributes banner" />
</p>

<p align="center">
  <a href="https://github.com/BareMinimumStudios/data-attributes/blob/HEAD/LICENSE"><img alt="BML 1.1 License" src="https://img.shields.io/badge/LICENSE-BML%201.1-FFFFFF?style=for-the-badge&labelColor=1A1A1A" /></a>
  <a href="https://github.com/BareMinimumStudios/data-attributes/stargazers"><img alt="GitHub stars" src="https://img.shields.io/github/stars/BareMinimumStudios/data-attributes?style=for-the-badge&logo=github&labelColor=1A1A1A&color=FFFFFF" /></a>
  <a href="https://github.com/BareMinimumStudios/data-attributes/forks"><img alt="GitHub forks" src="https://img.shields.io/github/forks/BareMinimumStudios/data-attributes?style=for-the-badge&logo=github&labelColor=1A1A1A&color=FFFFFF" /></a>
  <a href="https://github.com/BareMinimumStudios/data-attributes/issues"><img alt="GitHub issues" src="https://img.shields.io/github/issues/BareMinimumStudios/data-attributes?style=for-the-badge&logo=github&label=ISSUES&labelColor=1A1A1A&color=FFFFFF" /></a>
</p>

<p align="center">
  <a href="https://bareminimumstudios.github.io/Bare-Minimum-Docs/data-attributes/home/"><img alt="Documentation" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/documentation/generic_vector.svg" /></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/dataattributes"><img alt="Available on CurseForge" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/available/curseforge_vector.svg" /></a>
  <a href="https://modrinth.com/mod/dataattributes"><img alt="Available on Modrinth" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/available/modrinth_vector.svg" /></a>
</p>

<p align="center">
  <strong>1.20.1 · Fabric + Forge &nbsp;|&nbsp; 1.21.1 and 26.3 · Fabric + NeoForge</strong>
</p>

# Data Attributes

Data Attributes lets pack makers, server admins, and mod developers customize Minecraft's entity attributes through datapacks and server configuration. Choose Fabric or Forge for Minecraft 1.20.1 and Fabric or NeoForge for 1.21.1 and 26.3.

Bare Minimum Studios maintains this continuation of the original [Data Attributes](https://modrinth.com/mod/data-attributes) by CleverNucleus.

## What you can customize

- **Attribute rules** set minimums and maximums, choose flat or diminishing stacking, and control value formatting. Raising the maximum for `minecraft:generic.max_health` gives other changes room to take effect. To change how much health an entity starts with, set its base value.
- **Attribute functions** let a source attribute add to or multiply a derived attribute using a coefficient. Use them to connect stats without writing a separate mod.
- **Entity base values** apply to specific entity IDs or groups such as mobs and animals. More specific groups override broader ones, and an explicit entity entry takes precedence. An entry changes only the attributes it lists.

## Configure and reload

Vanilla supplies the starting values. Datapacks layer on top in normal pack priority, and server configuration takes precedence over the datapack baseline. The in-game Fzzy Config screen offers entity ID suggestions and a read-only **Datapack Baseline Preview**. A disabled server override can suppress a matching datapack definition override.

Accepted in-game changes apply live. Loaded entities pick up configured base changes on their next tick when those values still come from their supplier. Deliberate changes, such as `/attribute … base set`, are preserved. Use `/reload` for datapack JSON changes. Direct edits to the server's JSON5 config file are outside that reload.

## Install

Choose the file for your loader and install its dependencies:

- **Fabric:** Fabric API, Fabric Language Kotlin, and Fzzy Config.
- **Forge (1.20.1):** Kotlin for Forge 4.13.0 and Fzzy Config.
- **NeoForge:** Kotlin for Forge (NeoForge) and Fzzy Config.

Use **Java 17** for Minecraft **1.20.1**, **Java 21** for Minecraft **1.21.1**, or **Java 25** for Minecraft **26.3**. AttributeFix can conflict because it also changes attribute bounds.

See the [configuration reference](CONFIGURATION.md) for datapack paths, examples, and field definitions.

## For developers

Data Attributes is available through Modrinth's Maven endpoint. Using the project ID keeps the coordinate stable even if the public project slug changes:

```kotlin
repositories {
    maven("https://api.modrinth.com/maven")
}

dependencies {
    modImplementation("maven.modrinth:KCGxOJsE:<version>")
}
```

CurseMaven users can reference CurseForge project `955929`:

```kotlin
repositories {
    maven("https://cursemaven.com")
}

dependencies {
    modImplementation("curse.maven:dataattributes-955929:<file-id>")
}
```

Build both loaders from the repository root. Select the Minecraft version with the Gradle property and use the matching JDK.

```bash
# Java 21 with a Java 17 toolchain installed
./gradlew -PminecraftTarget=1.20.1 build

# Java 21
./gradlew -PminecraftTarget=1.21.1 build

# Java 25
./gradlew -PminecraftTarget=26.3 build
```

The JARs go to `out/1.20.1/libs` for 1.20.1, `build/libs` for 1.21.1 and `out/26.3/libs` for 26.3.

## Preparing a release

In GitHub Actions, choose **Prepare or publish** and select a Minecraft version.
The default **prepare** option builds and tests both loaders, then saves the JARs,
release notes and checksums as a workflow artifact. For a local preview, run
`python .github/scripts/prepare_release.py 1.20.1` after building that version.

Choose **github**, **modrinth**, **curseforge** or **all** to publish. The loader
filter applies to Modrinth and CurseForge. GitHub releases always include both
JARs for the selected Minecraft version. For a partial retry, select only the
missing store and loader. Marketplace versions look like `3.2.0+1.20.1-forge`.
GitHub tags look like `v3.2.0+1.20.1`.

## Links

- [Shared Modrinth and CurseForge description](docs/marketplace/DESCRIPTION.md)
- [Source](https://github.com/BareMinimumStudios/data-attributes)
- [Issues](https://github.com/BareMinimumStudios/data-attributes/issues)
- [Configuration reference](CONFIGURATION.md)
- [Documentation](https://bareminimumstudios.github.io/Bare-Minimum-Docs/data-attributes/home/)
- [Modrinth](https://modrinth.com/mod/dataattributes)
- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/dataattributes)
- [Original Data Attributes](https://modrinth.com/mod/data-attributes)

## Sponsor

[![Sponsor Banner](https://www.bisecthosting.com/partners/custom-banners/db76a74a-a111-4660-98b7-5a75c15a5951.png)](https://bisecthosting.com/bareminimum)

Use code **`bareminimum`** to get **25% off your first month**!

## License

The current Bare Minimum Studios source is licensed under the **Bare Minimum License (BML) v1.1**. See [LICENSE](LICENSE) for the full terms.
