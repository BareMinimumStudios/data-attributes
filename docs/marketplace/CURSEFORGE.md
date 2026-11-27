![Data Attributes Banner](https://raw.githubusercontent.com/BareMinimumStudios/data-attributes/HEAD/docs/assets/data-attributes-banner.png)

# Data Attributes: DC

Data Attributes lets pack makers, server admins, and mod developers customize Minecraft's entity attributes through datapacks and server configuration. These features are available in the **3.0.1 release for Minecraft 1.21.1** on Fabric and NeoForge.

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
- **NeoForge:** Kotlin for Forge (NeoForge) and Fzzy Config.

Both builds target **Minecraft 1.21.1** and use **Java 21**. AttributeFix can conflict because it also changes attribute bounds.

## Links

- [Source](https://github.com/BareMinimumStudios/data-attributes)
- [Issues](https://github.com/BareMinimumStudios/data-attributes/issues)
- [Configuration reference](https://github.com/BareMinimumStudios/data-attributes/blob/HEAD/CONFIGURATION.md)
- [Documentation](https://bareminimumstudios.github.io/Bare-Minimum-Docs/data-attributes/home/)
- [Modrinth](https://modrinth.com/mod/dataattributes)
- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/dataattributes)
- [Original Data Attributes by CleverNucleus](https://modrinth.com/mod/data-attributes)

## Sponsor

[![Sponsor Banner](https://www.bisecthosting.com/partners/custom-banners/db76a74a-a111-4660-98b7-5a75c15a5951.png)](https://bisecthosting.com/bareminimum)

Use code **`bareminimum`** to get **25% off your first month**!

## License

Current Bare Minimum Studios releases use the **Bare Minimum License (BML) v1.0**. See the [license](https://github.com/BareMinimumStudios/data-attributes/blob/HEAD/LICENSE) for the full terms.
