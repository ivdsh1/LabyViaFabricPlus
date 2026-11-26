# Changelog

## 3.1.0-experimental.1

- Target Minecraft 26.3 and ViaFabricPlus 5.1.4 using the current LabyMod addon template.
- Add protocol choices for 26.1, 26.2 and 26.3.
- Adapt the optional runtime bridge to the ViaFabricPlus 5.x API while retaining the original 4.x global API path.
- Apply saved global settings during connection preparation.
- Add explicit per-server overrides, local command and atomic persistence.
- Attach overrides to the actual 26.3 connection's server data, including direct connection; restore original server metadata after connection preparation.
- Add persistence smoke test and update the build workflow to Java 25.

Experimental: graphical client and multiplayer integration are unverified.
