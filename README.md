<h1 align="center">Delirium Physics in Minecraft</h1>

<p align="center">
  <b>Active ragdolls for Minecraft’s humanoid mobs</b><br>
  <sub>Forge 0.4.0 works without GTA IV from the first launch. Delirium Physics drives balance, impact reactions and ledge grabs.</sub>
</p>

<p align="center">
  <a href="https://github.com/SpringBridgee/Delirium-physics-in-Minecraft/releases/latest"><img src="https://img.shields.io/github/v/release/SpringBridgee/Delirium-physics-in-Minecraft?label=release&color=2ea44f" alt="Latest release"></a>
  <img src="https://img.shields.io/badge/Minecraft-1.20.1-62b47a" alt="Minecraft 1.20.1">
  <img src="https://img.shields.io/badge/Forge-47.2%2B-e04e14" alt="Forge 47.2+">
  <img src="https://img.shields.io/badge/Windows-x64-0078d4" alt="Windows x64">
  <a href="LICENSE"><img src="https://img.shields.io/github/license/SpringBridgee/Delirium-physics-in-Minecraft?color=blue" alt="License"></a>
</p>

<p align="center">
  <a href="https://github.com/SpringBridgee/Delirium-physics-in-Minecraft/releases/download/v0.4.0/active-ragdoll-forge-0.4.0-windows-x64.zip"><b>Download Forge 0.4.0 · Windows x64 ZIP</b></a>
  &nbsp;·&nbsp; <a href="docs/install.md"><b>Install guide</b></a>
  &nbsp;·&nbsp; <a href="#status">What works</a>
  &nbsp;·&nbsp; <a href="README.zh-CN.md">中文说明</a>
</p>

<p align="center">
  <img src="docs/media/hero.gif" width="640" alt="A zombie pushed off a wall grabs the edge, hangs on, then drops and lands">
  <br>
  <sub>Pushed off a wall, it reaches for the edge, hangs on, lets go. Not one frame of it is animated.</sub>
</p>

<table>
  <tr>
    <td width="50%" align="center" valign="top">
      <img src="docs/media/arrows.gif" width="100%" alt="A zombie hit by arrows staggers and fights to stay up">
      <br><b>Hit where it hurts</b>
      <br><sub>Each arrow pushes the part it strikes. It staggers, fights to stay up, and the arrows stay in.</sub>
    </td>
    <td width="50%" align="center" valign="top">
      <img src="docs/media/stairs.gif" width="100%" alt="A zombie shot at the top of the stairs tumbles down them">
      <br><b>Down the stairs</b>
      <br><sub>Shot at the top, it loses its footing and tumbles down every step.</sub>
    </td>
  </tr>
</table>

<h3 align="center">Guns</h3>

<p align="center"><sub>With <a href="https://www.curseforge.com/minecraft/mc-mods/timeless-and-classics-zero">TACZ</a> installed, the body reacts to the weapon and the part hit, even on the ground.</sub></p>

<table>
  <tr>
    <td width="33%" align="center" valign="top"><img src="docs/media/shotgun.gif" width="100%" alt="Shotgun"><br><sub><b>Shotgun</b></sub></td>
    <td width="33%" align="center" valign="top"><img src="docs/media/rifle.gif" width="100%" alt="Rifle"><br><sub><b>Rifle</b></sub></td>
    <td width="33%" align="center" valign="top"><img src="docs/media/pistol.gif" width="100%" alt="Pistol"><br><sub><b>Pistol</b></sub></td>
  </tr>
</table>

<p align="center"><sub><b>More</b></sub></p>

<table>
  <tr>
    <td width="25%" align="center" valign="top"><img src="docs/media/shove.gif" width="100%" alt="Shove"><br><sub>Shove</sub></td>
    <td width="25%" align="center" valign="top"><img src="docs/media/fire.gif" width="100%" alt="Fire"><br><sub>Fire</sub></td>
    <td width="25%" align="center" valign="top"><img src="docs/media/tnt.gif" width="100%" alt="TNT"><br><sub>TNT</sub></td>
    <td width="25%" align="center" valign="top"><img src="docs/media/golem.gif" width="100%" alt="Iron golem"><br><sub>Iron golem</sub></td>
  </tr>
</table>

<p align="center"><sub>All clips recorded in game; only cut and scaled down.</sub></p>

---

[Delirium Physics](https://github.com/PVCPC/delirium-physics) brings Euphoria-style character physics to Minecraft. A mob can brace after a shove, catch an edge as it falls, or get back up after an explosion. Forge also offers animated locomotion with a handoff to physics on impact.

> [!IMPORTANT]
> **Forge 0.4.0 needs no GTA IV installation or export.** Extract the [Windows x64 ZIP](https://github.com/SpringBridgee/Delirium-physics-in-Minecraft/releases/download/v0.4.0/active-ragdoll-forge-0.4.0-windows-x64.zip) into your Minecraft 1.20.1 instance. It includes both the JAR and SDK. Replace both when upgrading. The standalone profile uses open [no-game 0.9.3 replacements](native-patches/standalone/README.md) and built-in get-up poses. Existing local exports remain optional on Forge. Fabric 0.3.1 still uses the earlier setup.

> [!NOTE]
> **This project is almost 100% written by AI** ([Claude Code](https://claude.com/claude-code) and Codex). The author
> doesn't program: they decide what it should do, test it in the game and report back. Expect rough edges.
> If you can code, help is very welcome: pull requests for fixes, cleanups or new features are gladly accepted.

## Status

[Forge 0.4.0 changelog](CHANGELOG.md#forge-v040) · [Installation and upgrades](docs/install.md) · [All releases](https://github.com/SpringBridgee/Delirium-physics-in-Minecraft/releases)

Minecraft 1.20.1 on Windows x64 with an x86-64-v3 CPU (including AVX2 and FMA). Forge is the main experimental build. Most verification is headless.

- **Physical drops** roll, collide and stack in a Rapier simulation. Choose ragdoll equipment or all drops and collect them by touch or with Use.
- **Swimming** adapts to water depth and body size. Mobs can turn their heads, attack and use crossbows during a stroke. Blood spreads and fades on the water.
- **Corpse equipment** keeps durability, enchantments and stains. Each hand has a 92% chance to release its stack with momentum shortly after death in new worlds. Right-click to loot the remaining gear one stack at a time. Vanishing still applies. Natural expiry clears unclaimed items by default. Set `expiredEquipment = "DROP"` in the world's `serverconfig/activeragdoll-equipment-server.toml` to release them. Manual `/ragdoll clear` releases remaining gear.
- Standing balance and stumbling; pushes, shoves and bumps; players walking into a body push it with theirs
- Hit reactions where you hit (fists, weapons), arrows that stay in the body with bleeding, explosions
- Forge continuous bleeding is enabled by default in new configurations. Disable it from the in-world mod menu or set `continuousBleeding = false` in the world’s `serverconfig/activeragdoll-server.toml`. Ordinary wounds then bleed for about 10–30 seconds and severed wounds for up to 45 seconds. Gravity drives surface trails up to one block long, stains clothing and armor, and feeds bounded ground pools. Wound timers and body/item stains are saved with the entity. Ground stains still use the client’s cleanup rules.
- Skeletons, strays and wither skeletons use black impact scars and bone debris matching their vanilla texture colors. Enable Skeleton Blood in the in-world mod menu or set `skeletonBlood = true` in the same server config to give new wounds the standard blood effects.
- Built-in get-up poses from the front or back, with optional clips for the local profile
- [Corpse leads](docs/corpse-leads.md) attach to individual body segments for dragging or suspension from fences. Fence ties survive chunk reload.
- On Forge, fast physical impacts with walls or the floor can injure living ragdolls and use the updated [Delirium SDK](native-patches/README.md). A single landing is charged once across physics and vanilla fall damage.
- Forge has independent switches for explosion, blade and high-speed impact dismemberment. Collision and blast marks use the damage dealt to determine their size and density.
- The Forge Gravity Gun grabs the limb under the crosshair from up to 24 blocks away while Use is held. The grab point follows the aim with a damped pull. Swing and release to fling the body, or press Attack during the grip for a stronger push. Find it in Tools & Utilities or use `/give @s activeragdoll:gravity_gun`.
- Bracing against blocks while stumbling, grabbing and hanging from ledges while falling
- Bodies (dummies, living zombies, corpses) colliding with each other by body part
- Baby zombies have their own Delirium fit, with smaller limbs and the vanilla head proportions
- Physical walking turns with the path and adjusts foot placement on shallow terrain changes
- Limbs drawn as smooth bending meshes; held items and armour follow the physical body
- [Timeless and Classics Zero](https://www.curseforge.com/minecraft/mc-mods/timeless-and-classics-zero) (TACZ) adds weapon-specific reactions and shotgun volleys. Bullets can strike individual body parts on a prone target.
- Forge only: **skeletons** get the same body (thin limbs on their own skin), and draw their bow physically: both
  arms rise toward the target with the hands meeting in front, while the trunk stays with the balancer (no animation)
- Forge only: grounded mobs can turn toward a target and archers can strafe while aiming

## Known limits

- The standalone and local profiles can differ in proportions, impact reactions and recovery. Large turns may take several steps.
- Forge supports zombies, skeletons and their variants, piglins and illagers. In-game coverage is limited for some mobs and Hundred Years War combinations. Gun tests use TACZ 1.2.0.
- Fabric 0.3.1 predates standalone support, skeletons and TACZ integration.

## Playing

Close Minecraft, then extract the ZIP so the JAR lands in `mods/` and `delirium_physics.dll` in `config/activeragdoll/`. A fresh install logs `Delirium Physics 100 ready (standalone`. Set `profile=standalone` to use it alongside an older local export. See the [install guide](docs/install.md) for server setup and optional local data.

Use `/ragdoll` for a test dummy, `/ragdoll shove [strength]` for a nearby push and `/ragdoll clear` to remove loaded ragdolls and release their equipment.

## Developing

- [docs/dev.md](docs/dev.md): building, tests, the code's layout and the conventions learned the hard way
- [docs/data-setup.md](docs/data-setup.md): what's read from GTA IV and what each file is for

## Licence

GPL-3.0-only, see [LICENSE](LICENSE). Delirium, Fabric, Forge, JNA and the games: [THIRD_PARTY.md](THIRD_PARTY.md).
Not affiliated with or endorsed by Rockstar Games, Take-Two Interactive, NaturalMotion, Mojang or Microsoft.
