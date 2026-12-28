<p align="center" style="text-align: center;">
<img src="https://raw.githubusercontent.com/BareMinimumStudios/data-attributes/HEAD/docs/assets/data-attributes-banner.webp" alt="Data Attributes banner" width="1080">
</p>

<p align="center" style="text-align: center;">
<a href="https://modrinth.com/mod/dataattributes"><img src="https://img.shields.io/badge/Modrinth-191917?logo=modrinth&amp;logoColor=FAF6F0&amp;style=for-the-badge" alt="Modrinth" height="28"></a>
<a href="https://www.curseforge.com/minecraft/mc-mods/dataattributes"><img src="https://img.shields.io/badge/CurseForge-272624?logo=curseforge&amp;logoColor=F1EDE6&amp;style=for-the-badge" alt="CurseForge" height="28"></a>
<a href="https://github.com/BareMinimumStudios/data-attributes"><img src="https://img.shields.io/badge/Source-191917?logo=github&amp;logoColor=FAF6F0&amp;style=for-the-badge" alt="GitHub source" height="28"></a>
<a href="https://github.com/BareMinimumStudios/data-attributes/issues"><img src="https://img.shields.io/github/issues/BareMinimumStudios/data-attributes?style=for-the-badge&amp;labelColor=191917&amp;color=F1EDE6" alt="Report an issue" height="28"></a>
<a href="https://github.com/BareMinimumStudios/data-attributes/forks"><img src="https://img.shields.io/github/forks/BareMinimumStudios/data-attributes?style=for-the-badge&amp;labelColor=191917&amp;color=F1EDE6" alt="Forks" height="28"></a>
<a href="https://github.com/BareMinimumStudios/data-attributes/stargazers"><img src="https://img.shields.io/github/stars/BareMinimumStudios/data-attributes?style=for-the-badge&amp;labelColor=191917&amp;color=F1EDE6" alt="Stars" height="28"></a>
</p>

<p align="center" style="text-align: center;"><strong>1.20.1 · Fabric + Forge &nbsp;|&nbsp; 1.21.1 and 26.3 · Fabric + NeoForge</strong></p>

# Data Attributes

Give zombies more health without changing every mob. Raise the health cap for an entire pack, or make one stat scale with another. Data Attributes lets you set those rules in datapacks and adjust them in the in-game server config.

## What you can customize

- **Attribute rules** set minimums and maximums, choose flat or diminishing stacking, and control value formatting. Raising the maximum health limit gives other changes room to take effect. To change how much health an entity starts with, set its base value.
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

See the [configuration reference](https://github.com/BareMinimumStudios/data-attributes/blob/HEAD/CONFIGURATION.md) for fields and examples, or browse the [documentation](https://bareminimumstudios.github.io/Bare-Minimum-Docs/data-attributes/home/).

Bare Minimum Studios maintains this continuation of the original [Data Attributes](https://modrinth.com/mod/data-attributes) by CleverNucleus. Current releases use the [Bare Minimum License v1.1](https://github.com/BareMinimumStudios/data-attributes/blob/HEAD/LICENSE).

## Sponsor

[![Sponsor Banner](https://www.bisecthosting.com/partners/custom-banners/db76a74a-a111-4660-98b7-5a75c15a5951.png)](https://bisecthosting.com/bareminimum)

Use code **`bareminimum`** to get **25% off your first month**!
