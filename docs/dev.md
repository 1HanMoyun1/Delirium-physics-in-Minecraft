# Developing

## Setup

Forge 0.4.1 targets Minecraft 1.20.1. Its public JAR includes the Windows x64 physics engine. Fabric 0.3.1 is an older published build. Both source sets compile the same Minecraft-independent physics code.

Copy `tools/local.example.ps1` to the ignored `tools/local.ps1`. Set `JAVA_HOME` to a JDK (21 works) and `ACTIVERAGDOLL_JDK17` to a full JDK 17 for ForgeGradle. An ASCII `ACTIVERAGDOLL_GRADLE_HOME` helps on Windows. Run the public build from the project root in PowerShell.

```powershell
. .\tools\local.ps1
if ($env:ACTIVERAGDOLL_GRADLE_HOME) { $env:GRADLE_USER_HOME = $env:ACTIVERAGDOLL_GRADLE_HOME }
$jdk = "-Porg.gradle.java.installations.paths=$env:ACTIVERAGDOLL_JDK17"
.\gradlew.bat -p forge assemble verifyPublicJar --console=plain $jdk
```

[Gradle](../forge/standalone-sdk.gradle) downloads and caches the [0.4.0 Windows x64 ZIP](https://github.com/SpringBridgee/Delirium-physics-in-Minecraft/releases/download/v0.4.0/active-ragdoll-forge-0.4.0-windows-x64.zip) as a build dependency. To reuse an existing copy, provide its absolute path to the same task. Both paths check the pinned SHA-256 values of the original ZIP and its DLL. The SDK source archive is for rebuilding the native code.

```powershell
$sdkZip = 'C:\downloads\active-ragdoll-forge-0.4.0-windows-x64.zip'
.\gradlew.bat -p forge assemble verifyPublicJar --console=plain $jdk "-PstandaloneSdkZip=$sdkZip"
```

The output is `forge/build/libs/active-ragdoll-forge-0.4.1.jar`. The `verifyPublicJar` task checks the reobfuscated JAR for the pinned library and required notices and rejects private files, additional native libraries and GameTest fixtures. The public build runs this check as part of both `assemble` and `check`.

The PowerShell shortcut is `./tools/build-forge.ps1 -AssembleOnly`. Pass `-StandaloneSdkZip $sdkZip` to use the local ZIP. Omit `-AssembleOnly` to run the full Gradle build including tests.

### Tests

- **Forge JUnit** tests live in `forge/src/test`. Public builds also include `forge/src/bundledTest` for SDK extraction and cache checks. Use `-p forge test` in an ASCII checkout, or `compileTestJava` and the argument-file runner with the Forge test runtime classpath when the Gradle worker cannot resolve non-ASCII paths.
- **Core tests** use the Fabric source set and its external SDK loader. Set `ACTIVERAGDOLL_CONFIG` in `tools/local.ps1` to a dedicated test directory containing only the [matching SDK](../native-patches/README.md) as `delirium_physics.dll` for a clean standalone run. Run `.\tools\run-tests.ps1` or select a class and method with `.\tools\run-tests.ps1 dev.ragdoll.nm.NmBodyTest stands`. The runner uses a Java argument file to handle non-ASCII paths on Chinese Windows. To test the [optional local profile](data-setup.md), use a separate directory and start a second JVM.
- **Forge GameTests** use the bundled SDK by default. See the [Forge build](#forge-build-forge) section below. On a fresh run, check for `Delirium Physics 100 ready (standalone`, `Rig check: 0 problem(s)` and `Get-up: built-in keyframes`.

## Delirium SDK

- [Delirium Physics](https://github.com/PVCPC/delirium-physics) provides the C API in `crates/delirium-sdk/include/delirium_physics.h`. See [the patched SDK build](../native-patches/README.md) for the native additions. `NmLib.java` declares the functions used by the physics core.
- Forge 0.4.1 reuses the 0.4.0 DLL built with the optimized dev profile. The [public loader](../forge/src/bundled/java/dev/ragdoll/nm/SdkLibrary.java) extracts it offline to `config/activeragdoll/natives/<SHA-256>/delirium_physics.dll`. It verifies the cache before loading, repairs a missing or damaged copy from the JAR and ignores `library=`. The optional exporter uses the same verified SDK in a separate library instance.
- The open profile initializes through `nm_build_standalone`. A complete local export uses the original loader. The SDK stores global state, so switching profiles requires a restart. Each profile has its own balance cache.
- Fabric source builds (`.\gradlew.bat build -x test`) and private Forge builds compile the [external SDK loader](../src/local/java/dev/ragdoll/nm/SdkLibrary.java). It resolves `library=` relative to the configuration directory and defaults to `delirium_physics.dll`. The published Fabric 0.3.1 release still needs its matching SDK and local export. Keep the two loaders in separate game directories.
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

Keep all player exports, local DLLs, properties, caches and private builds out of the repository and public releases. The public Forge build takes its sole DLL and SDK notices from the verified release archive. The DLL includes three pinned [community replacements](../native-patches/standalone/README.md). See the [SDK source and licences](../THIRD_PARTY.md) for redistribution details.

## Forge build (`forge/`)

The Forge build targets 1.20.1 (47.2.18). The physics core (`nm/`, `physics/`, `pose/`, `entity/PoseSource`)
is the Fabric build's own source, compiled into both: keep it free of Minecraft types (`pose/V3`, `pose/Bounds`
stand in for `Vec3d` / `Box`). Everything Minecraft-facing for Forge is in `forge/src/main/java/dev/ragdoll/forge`,
in Mojang's names.

- **Build:** `.\tools\build-forge.ps1` (`-Install` copies the jar to `ACTIVERAGDOLL_FORGE_MODS`). Needs
  `ACTIVERAGDOLL_JDK17` (a full JDK 17: ForgeGradle recompiles Minecraft with it) and, with a non-ASCII user folder,
  `ACTIVERAGDOLL_GRADLE_HOME` (an ASCII path, e.g. a junction to `.gradle`): Java 17's launcher reads the worker
  classpath in the system code page.
- **GameTests** run in a dedicated throwaway game directory, `forge/run-test` by default. Use `.\gradlew.bat -p forge runGameTestServer --console=plain -PgameTestNamespaces=activeragdoll $jdk`. The same `-PstandaloneSdkZip` option works here. Override the directory with `-PgameTestDirectory=<absolute-path>`. For a fresh test directory Gradle copies [the flat world settings](../forge/gametest-server.properties) before startup. The roof keeps undead out of direct sunlight. Existing worlds and server settings are left alone. Pick a fresh test directory when upgrading from random underground test worlds. Never point it at a play instance.
- Test `activeragdoll_swimming,activeragdoll_cleanup,activeragdoll_equipment` and `activeragdoll_animation,activeragdoll_ascent,activeragdoll_bloodflow,activeragdoll_leads,activeragdoll_recovery` as additional comma-separated namespace groups. The gun cases need a compatible TACZ JAR in `forge/libs`. For soldier coverage, load a development-mapped Hundred Years War build. Some optional compatibility cases skip without it and the ascent suite requires it.
- **TACZ** (Timeless and Classics Zero, optional, reached by reflection in `compat/Tacz`): a bullet's damage goes
  through the usual damage hook, then `body/GunHits` gathers the tick's bullets per body and applies GTA IV's weapon
  reaction before the bodies step: the gun type picks the taskparams set, push and bullet force
  (`NmBody.gunShot`); a shotgun's pellets become one `nm_agent_task_shotgun` blast (`NmBody.gunShotgun`, force
  40-90: at GTA's 400 the pellets throw this body tens of metres). TACZ's headshot verdict aims the reaction at the
  physical head. Bullets crossing a lying body (or a corpse) that miss the upright vanilla hitbox are caught by
  `BodyManager.catchBullets`. The killing shot lands on the corpse.
- **Private builds** use `.\tools\build-forge.ps1 -Private` or `-PprivateConfig=<folder>`. The directory must contain `activeragdoll.properties`. The script uses `ACTIVERAGDOLL_CONFIG` and optionally copies the result to `ACTIVERAGDOLL_PRIVATE_OUT`. Gradle packages the local files under `private-config/` in `*-private.jar`. At startup `BundledConfig` restores missing files before the external loader resolves the SDK. Keep this build on your own computer.
- **Hit what you see (TACZ).** A ragdolled host's vanilla hitbox stays upright at the hips. The gun hurt event
  checks ordinary rounds against the drawn body. `catchBullets` also checks each round's previous and upcoming
  segments for hits outside the vanilla box. Explosive ammunition checks the drawn body during TACZ's own swept
  collision, so TACZ can detonate it at the impact point. Corpses respond to gunfire and explosions through impulses
  on the ragdoll.
- **Neck grab:** GTA IV's shot reaction reaches for the wound. A head hit sends the hand to the head joint at the
  jaw, which on Minecraft's big head reads as clutching the neck; GTA never shows it because its head hits kill.
  `NmBody.keepHandsOffHeadWound` turns that reach off for living hosts hit in the head (test
  `headShotDoesNotClutchTheNeck`). Forge leaves both arms free during the melee flinch and keeps the hit impulse and balance reaction.
