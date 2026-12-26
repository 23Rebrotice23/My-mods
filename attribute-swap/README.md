# Rebrot Attribute Swap

A standalone client-side Fabric mod for Minecraft Java Edition 1.21.11.

When you attack an entity with a spear in hotbar slot 8, the mod switches to
the mace in slot 9 for that attack and then restores slot 8. It works with any
spear included in Minecraft's `spears` item tag. Both items must be in the
specified slots.

## Install

Install Fabric Loader 0.16 or newer and Fabric API for Minecraft 1.21.11, then
copy `Rebrot-Attribute-Swap-1.0.0.jar` into the game's `mods` folder.

## Build

Requires JDK 21 and Gradle 8.14.3:

```sh
gradle build --no-daemon
```

The jar is written to `build/libs/Rebrot-Attribute-Swap-1.0.0.jar`.
