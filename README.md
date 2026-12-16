# NearPlayer

Client-side nearby-player HUD for Minecraft Java Edition 1.21.11 (Fabric).

## Current prototype
- Shows up to 8 nearby non-spectator players.
- Displays player names and distances.
- Runs on the client; no server-side mod is required.

## Build
Requires Java 21 and Gradle 9.2.1:

```bash
gradle build
```

The distributable JAR is created in `build/libs/`.

## Planned
- H-key settings screen
- Adjustable detection radius
- Friend ignore list
- Direction indicators
- Equipment and held-item icons
