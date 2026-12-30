# No Candle Collision

Fabric client and server mods and a Paper plugin that let players walk through standalone candles. Plain and dyed candles, lit and unlit clusters, and waterlogged states are included. You can still select the candles. Candle cakes are unchanged.

## Installation

Download the matching jars from [GitHub Releases](https://github.com/buape/nocc/releases/latest). This project is open source under the [MIT License](LICENSE).

- **Client or singleplayer:** Put `no-candle-collision-fabric-mc…jar` in `mods/` on each client.
- **Dedicated Fabric server:** Put `no-candle-collision-fabric-server-mc…jar` in the server's `mods/`.
- **Paper server:** Put `no-candle-collision-paper-mc…jar` in `plugins/` instead.

Use Fabric Loader 0.20.1 or newer for Fabric. Don't put both Fabric jars in the same instance. Restart after installing. Both sides need matching collision behavior in multiplayer: vanilla clients still predict solid candles.

| Minecraft version | Directory under `build/dist/` |
| --- | --- |
| 1.21.1 and 1.21.2 | `1.21.1/` — one shared build. Paper did not publish a 1.21.2 server. |
| 1.21.3 through 1.21.11 | Exact version, one build per release. |
| 26.1, 26.1.1, 26.1.2 | `26.1/` — one shared build. Paper publishes 26.1.1 and 26.1.2, not base 26.1. |
| 26.2 | `26.2/` — separate build, not compatible with 26.1.x. |

## Build

Use JDK 25 and the included Gradle wrapper. The default target is 26.2.

```sh
./gradlew distribution -PmcVersion=1.21.1
./gradlew distribution -PmcVersion=26.1
./gradlew distribution -PmcVersion=26.2
```

The 1.21.x builds use intermediary remapping and Java 21 bytecode. The 26.x builds use unobfuscated Minecraft and Java 25. `-PmcVersion=1.21.2` is an alias for 1.21.1. `26.1.1` and `26.1.2` are aliases for the shared 26.1 distribution. The plugin compiles against the first available 26.1.1 Paper API, and checks the running Minecraft version at startup.

## Automated release matrix

With Python 3, curl and JDK 25 on PATH, run from the project root:

```sh
python3 tests/matrix.py                          # full matrix
python3 tests/matrix.py 26.1 26.1.1 26.1.2 26.2  # subset
```

The runner builds distributions via Gradle, verifies Paper downloads against their published SHA-256 checksums and uses Paperclip's patch-only mode. Cached downloads and extracted servers are in `build/matrix/`. Delete a version's cache to fetch a newer Paper build. Patch tests use the jars from `build/dist/1.21.1/` or `build/dist/26.1/`, not new jars compiled for each patch.

For a single runtime with an existing extracted Paper installation:

```sh
./gradlew distribution -PmcVersion=26.1
./gradlew fabricSmoke fabricServerSmoke paperSmoke -PmcVersion=26.1 -PsmokeVersion=26.1.2 -PpaperDir=/absolute/path/to/paper-26.1.2
```

`fabricSmoke` and `fabricServerSmoke` load the client and server jars separately using Fabric's KnotClient and KnotServer launchers. `paperSmoke` checks the packaged plugin descriptor and calls the plugin's collision implementation against bootstrapped Paper classes. It checks vanilla, patched and restored states, including Paper's Moonrise collision cache. All three tests sweep a player-sized bounding box through 272 candle states and check selection outlines, stone and candle cake. They do not log in a player, run the server plugin lifecycle or test network movement corrections.
