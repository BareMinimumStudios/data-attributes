# Dedicated server regression tests

Use Python 3.10 or newer. Set `JDK21` and `JDK25` to the matching JDK directories.
Run the smoke test from the repository root. Pass `--accept-eula` only if you agree
to the Minecraft EULA for these disposable servers.

```text
python tests/server/smoke.py fabric 1.21.1 --accept-eula
python tests/server/smoke.py neoforge 1.21.1 --accept-eula
python tests/server/smoke.py fabric 26.3 --accept-eula
python tests/server/smoke.py neoforge 26.3 --accept-eula
python tests/server/smoke.py fabric upgrade --accept-eula
python tests/server/smoke.py neoforge upgrade --accept-eula
```

Run one case at a time because Gradle launch tasks share project state.
Each run creates a new temporary world, prints its location, and keeps the world
and server logs for inspection. The harness binds the development server and
RCON to loopback. It checks supplier-owned values, manually set values, permanent
modifiers, derived attributes, datapack priority, and live datapack reload. Upgrade mode saves a
1.21.1 world and opens it on 26.3 using the same loader. The fixture updates the
pack-version declaration and keeps the original attribute IDs.

## Client and multiplayer sync

Append `--client-sync` to either version's server command. For example:

```text
python tests/server/smoke.py fabric 26.3 --accept-eula --client-sync
```

The test starts a real Minecraft client and joins a disposable server on loopback
using a development account. It needs a graphics-capable desktop and can open a
game window. No keyboard or mouse input is needed. The test uses an isolated
client game directory and checks that server configuration and the datapack
baseline arrive separately on join and after a server `/reload`.
