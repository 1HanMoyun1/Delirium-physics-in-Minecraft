# Developing

## Setup

Forge 1.20.1 is the main build. Fabric 0.3.1 is an older published build. Both source sets compile the same Minecraft-independent physics code.

1. Copy `tools/local.example.ps1` to the ignored `tools/local.ps1`. Set `JAVA_HOME` to a JDK (21 works), `ACTIVERAGDOLL_JDK17` to a full JDK 17 for ForgeGradle and `ACTIVERAGDOLL_CONFIG` to a dedicated test directory. An ASCII `ACTIVERAGDOLL_GRADLE_HOME` helps on Windows.
2. Put only the matching [Delirium SDK](../native-patches/README.md) in the test config directory for a clean standalone run. No GTA IV data or path is needed. To check compatibility, start a second JVM with a separate directory containing your own [optional local profile](data-setup.md).
3. In PowerShell, run the following from the project root.

```powershell
. .\tools\local.ps1
if ($env:ACTIVERAGDOLL_GRADLE_HOME) { $env:GRADLE_USER_HOME = $env:ACTIVERAGDOLL_GRADLE_HOME }
$jdk = "-Porg.gradle.java.installations.paths=$env:ACTIVERAGDOLL_JDK17"
.\tools\run-tests.ps1
.\gradlew.bat -p forge assemble verifyPublicJar --console=plain $jdk
```

The core runner accepts a class and optional method, e.g. `dev.ragdoll.nm.NmBodyTest stands`. It uses a Java argument file to handle non-ASCII paths on Chinese Windows. The real SDK is exercised without a game client. Forge JUnit classes live in `forge/src/test`. Use `-p forge test` in an ASCII checkout, or `compileTestJava` and the same argument-file runner with the Forge test runtime classpath when the Gradle worker cannot resolve paths.

The release JAR is under `forge/build/libs`. Check the startup log for `Delirium Physics 100 ready (standalone`, `Rig check: 0 problem(s)` and `Get-up: built-in keyframes`. For legacy Fabric source builds use `.\gradlew.bat build -x test`. Keep the two loaders in separate game directories.

## Delirium SDK

- [Delirium Physics](https://github.com/PVCPC/delirium-physics) provides the C API in `crates/delirium-sdk/include/delirium_physics.h`. See [the patched SDK build](../native-patches/README.md) for the native additions. `NmLib.java` declares the functions used by the physics core.
- The 0.4.0 DLL uses the optimized dev profile. The open profile initializes through `nm_build_standalone`. A complete local export uses the original loader. The libraries store global state, so switching profiles requires a restart. Each profile has its own balance cache.
- Pass native paths as UTF-8 byte arrays via `NmSystem.utf8`. JNA's default conversion can break non-ASCII paths.

### Get-up clips

`tools/getup-export` (Rust) reads GTA IV's `get_up_fast` clips from `anim.img` (`get_up.wad`, `get_up_back.wad`) with
the skeleton from `playerped.rpf` (`player.wft`) and writes `nm\getup.txt`. It needs Delirium's repository checked out
next to this one (`../delirium-physics`). Run `.\tools\getup-export\build-and-run.ps1 -Gta <GTAIV folder> -Config <config folder>`.

## Code layout (`src/main/java/dev/ragdoll`)

| File | What it does |
|---|---|
| `nm/NmLib.java` | the JNA interface; declare a new SDK function here, signature as in the header |
| `nm/NmSystem.java` | process-wide setup, profile selection, fitting, tuning, bone mapping and optional get-up clips |
| `nm/McRig.java` | the Minecraft biped as a rig: 18 Mixamo-named bones, parents, bind pose, FK, render boxes |
| `nm/NmBody.java` | one NM agent in its own small NM world: take-over, tick, terrain, hits, death, get-up, movers |
| `nm/GetUpClips.java` | GTA IV's get-up clips retargeted to the Minecraft rig |
| `nm/BlockMesh.java` | blocks to an outward-facing triangle mesh |
| `body/BodyManager.java` | the server side: when to take a mob over, ticking, hand-back to vanilla, hits, deaths, players' boxes |
| `body/BodyIO.java`, `body/Wounds.java` | terrain sampling and sync; arrows stuck in the body, bleeding |
| `entity/RagdollEntity.java` | a corpse, or the `/ragdoll` test dummy |
| `client/*`, `mixin/client/*` | drawing: head and body parts, bending limb meshes, stuck arrows; replacing the vanilla model while posed |
| `RagdollMod.java` | mod id, start-up check, the `/ragdoll` commands |

## Conventions (learned the hard way)

- **Axes:** NM is Z up. Minecraft → NM position `(x, -z, y)`; rotations `q_nm = r q r⁻¹` with `r` 90° about X. The
  bind pose faces -Y (Minecraft yaw 0, facing +Z), its left side at +X.
- **Size:** the adult fit is about 0.7859 standalone or 0.8012 with the local character. Use the fitted scale. `nm_build_part_frame` is in NM's own metres (times the scale);
  `nm_rig_pose`'s hips aren't scaled.
- **Impulses:** the SDK divides host impulses by s^3.5, so multiply by s^3.5 first (`NmBody.imp`). Then the numbers
  are on a GTA man's scale: 60 is a firm shove, 200 knocks most over.
- **Terrain** must be a triangle mesh with outward normals (`nm_world_set_mesh`): boxes as walls make the balancer fail.
- **Dummies and corpses getting up** (`finishGetUpAndBalance`) destroy and recreate the agent, or its "fallen" flag
  stays and it loops between falling and getting up.
- **Players' velocity** on the server is about 0 (the client moves them): use `BodyManager.velocity(p)`, from the
  position change per tick.
- **Player collisions:** every tick, nearby players go into each body's world as moving boxes (`nm_world_set_boxes`,
  13 floats each: centre, quaternion, half sizes, velocity).

## Data rules

Nothing exported from GTA IV goes into the jar, the repository or a release: `.gitignore` keeps out `*.kv`, `*.xrt`,
the `nm` files, the SDK library and `activeragdoll.properties`. Only the three pinned [community replacements](../native-patches/standalone/README.md) enter the standalone loader. Build the distribution DLL from clean sources. Never publish a private build, local configuration, cache or export.

## Forge build (`forge/`)

The Forge build targets 1.20.1 (47.2.18). The physics core (`nm/`, `physics/`, `pose/`, `entity/PoseSource`)
is the Fabric build's own source, compiled into both: keep it free of Minecraft types (`pose/V3`, `pose/Bounds`
stand in for `Vec3d` / `Box`). Everything Minecraft-facing for Forge is in `forge/src/main/java/dev/ragdoll/forge`,
in Mojang's names.

- **Build:** `.\tools\build-forge.ps1` (`-Install` copies the jar to `ACTIVERAGDOLL_FORGE_MODS`). Needs
  `ACTIVERAGDOLL_JDK17` (a full JDK 17: ForgeGradle recompiles Minecraft with it) and, with a non-ASCII user folder,
  `ACTIVERAGDOLL_GRADLE_HOME` (an ASCII path, e.g. a junction to `.gradle`): Java 17's launcher reads the worker
  classpath in the system code page.
- **GameTests** run in a dedicated throwaway game directory. Put the DLL in `forge/run-test/config/activeragdoll` and use `.\gradlew.bat -p forge runGameTestServer --console=plain -PgameTestNamespaces=activeragdoll $jdk`. Override the directory with `-PgameTestDirectory=<absolute-path>`. For a fresh test directory Gradle copies [the flat world settings](../forge/gametest-server.properties) before startup. The roof keeps undead out of direct sunlight. Existing worlds and server settings are left alone. Pick a fresh test directory when upgrading from random underground test worlds. Never point it at a play instance.
- Test `activeragdoll_swimming,activeragdoll_cleanup,activeragdoll_equipment` and `activeragdoll_animation,activeragdoll_ascent,activeragdoll_bloodflow,activeragdoll_leads,activeragdoll_recovery` as additional comma-separated namespace groups. The gun cases need a compatible TACZ JAR in `forge/libs`. For soldier coverage, load a development-mapped Hundred Years War build. Some optional compatibility cases skip without it and the ascent suite requires it.
- **TACZ** (Timeless and Classics Zero, optional, reached by reflection in `compat/Tacz`): a bullet's damage goes
  through the usual damage hook, then `body/GunHits` gathers the tick's bullets per body and applies GTA IV's weapon
  reaction before the bodies step: the gun type picks the taskparams set, push and bullet force
  (`NmBody.gunShot`); a shotgun's pellets become one `nm_agent_task_shotgun` blast (`NmBody.gunShotgun`, force
  40-90: at GTA's 400 the pellets throw this body tens of metres). TACZ's headshot verdict aims the reaction at the
  physical head. Bullets crossing a lying body (or a corpse) that miss the upright vanilla hitbox are caught by
  `BodyManager.catchBullets`. The killing shot lands on the corpse.
- **Your private build:** `.\tools\build-forge.ps1 -Private` puts your `ACTIVERAGDOLL_CONFIG` folder into the jar as
  `private-config/` (`-PprivateConfig=<folder>`, see `nm/BundledConfig`), named `*-private.jar` and copied to
  `ACTIVERAGDOLL_PRIVATE_OUT`. It restores missing files at startup and can contain local game data. Keep it on your computer. The public standalone ZIP works without this extra step.
- **Hit what you see (TACZ).** A ragdolled host's vanilla hitbox stays upright at the hips. The gun hurt event
  checks ordinary rounds against the drawn body. `catchBullets` also checks each round's previous and upcoming
  segments for hits outside the vanilla box. Explosive ammunition checks the drawn body during TACZ's own swept
  collision, so TACZ can detonate it at the impact point. Corpses respond to gunfire and explosions through impulses
  on the ragdoll.
- **Neck grab:** GTA IV's shot reaction reaches for the wound. A head hit sends the hand to the head joint at the
  jaw, which on Minecraft's big head reads as clutching the neck; GTA never shows it because its head hits kill.
  `NmBody.keepHandsOffHeadWound` turns that reach off for living hosts hit in the head (test
  `headShotDoesNotClutchTheNeck`). Forge leaves both arms free during the melee flinch and keeps the hit impulse and balance reaction.
