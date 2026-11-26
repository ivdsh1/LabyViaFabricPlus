# LabyViaFabricPlus

Unofficial LabyMod 4 addon originally developed by [Xqedii](https://github.com/Xqedii/LabyViaFabricPlus). It uses the separately installed [ViaFabricPlus](https://modrinth.com/mod/viafabricplus), developed by ViaVersion contributors and Florian Reuth. GPL-3.0; see LICENSE.

## Experimental compatibility

| Component | Target |
|---|---|
| Minecraft Java | 26.3 |
| LabyMod | 4 (50.3 Lunar) |
| ViaFabricPlus | 5.1.4 |
| Fabric Loader | Version required by ViaFabricPlus |
| Java | 25 |

This is an experimental source update. Client startup and multiplayer behavior require in-game verification. The previous global selector remains available on earlier client versions; the new per-server integration targets 26.3 only.

## Installation

Build the addon or download a successful build artifact from [Actions](https://github.com/ivdsh1/LabyViaFabricPlus/actions). Put the release JAR in the LabyMod addons folder. Install ViaFabricPlus 5.1.4 in the Fabric mods directory for the same LabyMod profile. Restart the game. The addon requires local file-system access to store server preferences. Avoid installing two copies of this addon or multiple protocol translators.

## Settings

The addon settings provide an enabled switch and a global protocol selector. Select **Use ViaFabricPlus selection** to leave the mod's global selection in control. Other values are applied on the next connection. Existing saved enum selections are retained.

For 26.3, set an explicit server protocol using the client command:

- `/labyvfp example.org 25565 1.8.9`
- `/labyvfp example.org 25565 26.3`
- `/labyvfp example.org 25565 show`
- `/labyvfp example.org 25565 clear`

The host and port identify a server independently. Overrides are stored in `xqedii/servers.properties` under the LabyMod configuration directory. Use the exact hostname and port entered in the multiplayer screen. Clearing an override allows ViaFabricPlus's native server selection again.

## Build

Use JDK 25 and run `bash gradlew build createReleaseJar -Pnet.labymod.minecraft-versions=26.3 --full-stacktrace` for the experimental 26.3 artifact. Omit the version property to build every registered client version. The workflow uploads `build/libs/*-release.jar`. The wrapper and supported client list follow the official LabyMod addon template. No protocol translation dependency is packaged.

## Diagnosis and test checklist

The original addon called the 4.x API only upon a settings change. ViaFabricPlus 5.1.4 exposes `api()` and applies server-specific data during ConnectScreen's connection thread. Its native selection is written to server NBT, and temporary protocol changes are restored after disconnect. LabyMod replacing server data could lose that metadata; this has not been reproduced in a running client.

In 26.3 the addon attaches its own saved overrides to the actual server data before ViaFabricPlus reads it. The original server metadata is restored when connection preparation returns, so an addon override does not become a permanent ViaFabricPlus preference. The optional bridge reports missing, uninitialized or incompatible ViaFabricPlus once per warning. Explicit overrides are logged once per attempted connection.

Verify in the LabyMod profile:

1. Launch with both mods and inspect logs for addon recognition.
2. Save an override for a 1.8.x test server; connect, disconnect and reconnect.
3. Connect to a 26.3 server with its own explicit override.
4. Repeat from direct connect and the LabyMod server list.
5. Restart and check that both overrides persist.
6. Clear the override and test ViaFabricPlus's own picker.
7. Launch without ViaFabricPlus and verify graceful behavior.

Report the client version, ViaFabricPlus version, addon build commit, selected protocol, connection path and relevant latest.log lines. Remove personal details before sharing.
