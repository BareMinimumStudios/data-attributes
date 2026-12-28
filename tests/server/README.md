# Dedicated server regression tests

Use Python 3.10 or newer. Set `JDK21` and `JDK25` to the matching JDK directories.
Run the smoke test from the repository root. Pass `--accept-eula` only if you agree
to the Minecraft EULA for these disposable servers.

```text
python tests/server/smoke.py fabric 1.20.1 --accept-eula
python tests/server/smoke.py forge 1.20.1 --accept-eula
python tests/server/smoke.py fabric 1.21.1 --accept-eula
python tests/server/smoke.py neoforge 1.21.1 --accept-eula
python tests/server/smoke.py fabric 26.3 --accept-eula
python tests/server/smoke.py neoforge 26.3 --accept-eula
python tests/server/smoke.py fabric upgrade --accept-eula
python tests/server/smoke.py neoforge upgrade --accept-eula
```

For the packaged 1.20.1 tests, set `JDK17` to the Java 17 installation and `DA_FORGE_SERVER` or
`DA_FABRIC_SERVER` to an isolated server installation with the built mod and its
dependencies in `mods`. The harness copies only libraries, mods and, on Fabric,
`server.jar` and `fabric-server-launch.jar` into a fresh temporary directory.
Use a standard Forge installer layout with the argument file under `libraries`.
Leave the server variables unset to exercise the Gradle development launchers
instead. For 1.20.1 multiplayer tests use a packaged server with a development
client so the two processes do not compete for Gradle outputs.

Run one case at a time because Gradle launch tasks share project state.
Each run creates a new temporary world, prints its location, and keeps the world
and server logs for inspection. The harness binds the development server and
RCON to loopback. It checks supplier-owned values, manually set values, permanent
modifiers, derived attributes, datapack priority, and live datapack reload. Upgrade mode saves a
1.21.1 world and opens it on 26.3 using the same loader. The fixture updates the
pack-version declaration and keeps the original attribute IDs.

## Client and multiplayer sync

Append `--client-sync` to the server command for any supported version.

```text
python tests/server/smoke.py fabric 1.20.1 --accept-eula --client-sync
python tests/server/smoke.py forge 1.20.1 --accept-eula --client-sync
python tests/server/smoke.py fabric 26.3 --accept-eula --client-sync
```

The test starts a real Minecraft client and joins a disposable server on loopback
using a development account. It needs a graphics-capable desktop and can open a
game window. No keyboard or mouse input is needed. The test uses an isolated
client game directory and checks that server configuration and the datapack
baseline arrive separately on join and after a server `/reload`.

## Live Fzzy Config edits

Use `--fzzy-edit` instead of `--client-sync` to test the client-to-server edit
path without interacting with the game window:

```text
python tests/server/smoke.py neoforge 26.3 --accept-eula --fzzy-edit
```

This edit fixture supports Fabric and NeoForge on 1.21.1 and 26.3. The fixture grants operator
permissions to its one loopback client. The client submits the Fzzy Config edit
packet normally sent when saving an in-game edit. The test checks the returned
snapshot, the unchanged datapack preview, and the updated base value on an
already-loaded cow. Client and server use separate build outputs to avoid
Windows locking their shared game JAR. The test mixin is compiled only for
the fixture client and is absent from normal release JARs.
