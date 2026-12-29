# Standalone profile sources

Active Ragdoll 0.4.0 uses three unchanged GPL-3.0-only replacement files from [lihogloglo/delirium-physics-no-game at 976f7bf](https://github.com/lihogloglo/delirium-physics-no-game/tree/976f7bf0519ec861795424f0d96d71f75d8a9401). This is the 0.9.3 port of the [ronokopl no-game work](https://github.com/ronokopl/delirium-physics-no-game). The [upstream notes](https://github.com/lihogloglo/delirium-physics-no-game/blob/976f7bf0519ec861795424f0d96d71f75d8a9401/docs/no-game.md) describe how the authors derived the stand-ins without reading game files. The additional Unreal Engine permission in the original [license](LICENSE) is preserved.

| File | Upstream path | Git blob |
| --- | --- | --- |
| `kv-own.txt` | `crates/delirium-data/src/kv-own.txt` | `6bc594ad71b8e10f55a94502a0b45194d9ff59a5` |
| `homer-own.json` | `crates/delirium-room/src/homer-own.json` | `6a1bd4482221cdcd0198d7cce767f29f7d2267f8` |
| `taskparams-own.txt` | `crates/delirium-room/src/taskparams-own.txt` | `3d08d51e7d13d38081db76ab613bf3892ab8fda0` |
| `LICENSE` | `LICENSE` | `7ef3ad1e22cee4a3833d8ec63434852827391438` |

The [build script](../build-sdk.ps1) checks the SHA-256 of the three inputs. [standalone-values.rs](../standalone-values.rs) adapts the no-game loader for the 0.9.3 slot map. It validates the 549 authored entries and reconstructs the numeric representations the solver expects. [standalone.rs](../standalone.rs) builds the replacement character, loads task defaults and returns an SDK build. The mod fits it to each biped and uses its own front/back get-up poses.

These are approximations. Body fit, hit reactions, foot placement and timing can differ from a local export. The table targets the default GTA4 solver. Some RDR2-specific slots are unused. The stand-ins do not supply game animations, sounds or textures. To reproduce the release see [the SDK build guide](../README.md).
