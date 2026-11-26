# Project guidance

- Preserve GPL-3.0, the original developer credits and the existing addon namespace.
- Keep protocol translation in ViaFabricPlus. Use its published API where possible.
- Per-server overrides must be applied before protocol negotiation, and must not overwrite another server's selection.
- Preserve the global configuration enum names for existing settings.
- Use the installed mod's classes and keep ViaFabricPlus optional.
- Build with JDK 25 and the checked-in Gradle wrapper.
- Distinguish compile results from Minecraft runtime verification.
