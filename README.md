# Additional

Client-side quality-of-life features for **Minecraft 1.8.9 on Ornithe**, using **OneConfig V1**.

## Installation

Use an [Ornithe 1.8.9 instance](https://ornithemc.net/). Run it with **Java 25 or newer**, and install the Ornithe versions of [OneConfig](https://modrinth.com/mod/oneconfig) **1.2.18 or newer** and [Ornithe Standard Libraries](https://modrinth.com/mod/osl) **0.21.1 or newer**, including OneConfig's required dependencies (such as Pylon). Copy the built Additional jar into the instance's `mods` folder.

Open OneConfig with Right Shift and select Additional. The default nametag toggle is **C**. Features include no jump delay, sneaking/invisible nametags, extended nametag range, nametags behind walls, and a fireball tracker that shows the distance to fireballs in flight, with arrows around the crosshair for ones out of view. Legit Mode preserves vanilla nametag positioning while the nametag master switch is off.

The `/bw` and `/d` stats commands moved to [StatsOverlay](https://github.com/Waffles3438/StatsOverlay) 0.4.0 in Additional 5.0.0. Install StatsOverlay for them, and update Additional too, because 4.x registers the same commands.

## Building and development

Install JDK 25 and point `JAVA_HOME` to it. Gradle 9.5.0, Fabric Loom, and Ornithe Ploceus use Feather mappings with Calamus generation 2. Dependency versions are pinned in `gradle.properties`.

```powershell
./gradlew.bat build
./gradlew.bat runClient
```

On Linux/macOS use `./gradlew` instead. The distributable is `build/libs/additional-5.0.0+mc1.8.9-ornithe.jar`; the sources jar is for development. Runtime dependencies are installed separately, and Gradle supplies them automatically for `runClient`.

## Port compatibility

See [PERFORMANCE.md](PERFORMANCE.md) for measured render-pass timings, allocation reductions, caching behavior and validation.

This build replaces Forge metadata, events, and LaunchWrapper with Fabric client initialization and Minecraft mixins. The Forge-only RenderLib occlusion fallback and the deferred-render bridge for old Forge PolyNametag were removed. The late nametag pass calls the normal player renderer, allowing inline renderer modifications to apply; compatibility with other Ornithe nametag/culling mods still needs multiplayer testing. Reconfigure options in OneConfig V1 when moving from a Forge instance; automatic conversion of V0 configuration files is not provided.

With PolyNametag 1.2.4, Additional's **Show nametags on shift** overrides its dim sneaking-label style while the nametag master switch is enabled. PolyNametag's colors, scale, background and text shadow still apply. The compatibility hook is optional; PolyNametag is not required.

Implementation references: [OneConfig V1 setup](https://docsv1.polyfrost.org/introduction/getting-started), [OneConfig source](https://github.com/Polyfrost/OneConfig), and [Ornithe's development guide](https://wiki.ornithemc.net/wiki/Setting_up_a_Mod_Development_Environment).
