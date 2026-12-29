# Install Active Ragdoll

[简体中文](#中文安装说明) · [Forge 0.4.0 release](https://github.com/SpringBridgee/Delirium-physics-in-Minecraft/releases/tag/v0.4.0) · [Download the Windows x64 ZIP](https://github.com/SpringBridgee/Delirium-physics-in-Minecraft/releases/download/v0.4.0/active-ragdoll-forge-0.4.0-windows-x64.zip)

## Forge 0.4.0

Use Minecraft Java 1.20.1, Forge 47.x (tested with 47.2.18), Java 17 or a compatible runtime, and Windows x64 on an x86-64-v3 CPU including AVX2 and FMA. **No GTA IV installation, export or download is needed.** The SDK includes the open replacement parameters and character. Active Ragdoll supplies the get-up poses. The separate JAR alone has no native physics engine.

1. Close Minecraft and stop the server. Find the instance directory containing the `mods` and `config` folders. With an instance-isolating launcher, use that version’s own game directory.
2. Remove the old Active Ragdoll JAR from `mods`. Keep any existing configuration and local data. Extract the [Windows x64 ZIP](https://github.com/SpringBridgee/Delirium-physics-in-Minecraft/releases/download/v0.4.0/active-ragdoll-forge-0.4.0-windows-x64.zip) into the instance directory, allowing the SDK to be replaced. For a manual installation, download both files from the same release and place them as shown below.
3. Launch Forge. In `logs/latest.log`, look for `Delirium Physics 100 ready (standalone`, `Rig check: 0 problem(s)` and `Get-up: built-in keyframes`. Use `/ragdoll` with command permissions to spawn a dummy.

```text
<instance>/
  mods/active-ragdoll-forge-0.4.0.jar
  config/activeragdoll/delirium_physics.dll
```

For multiplayer, install the matching Forge JAR on both sides. The server needs the DLL. The Windows ZIP works for singleplayer, clients hosting LAN sessions and Windows dedicated servers. Each machine running physics uses its own local SDK. No launcher, Rust toolchain or build tools are required to use the release.

### Upgrading and profiles

Upgrade **both the JAR and the DLL**, including when upgrading from 0.3.8 or 0.3.9. If `library=` points elsewhere, update that file or remove the override. Keep just one mod JAR. Never redistribute a private JAR, an exported folder or your configuration.

The optional [properties file](activeragdoll.properties.example) goes at `config/activeragdoll/activeragdoll.properties`. Restart the entire game or server after changing profiles. A fresh setup needs no properties file.

| Setting | Physics data |
| --- | --- |
| `profile=auto` (default) | Retains a complete old local export, including its configured `nm=` path. Otherwise uses the built-in standalone profile. A missing game path can fall back to the local numbers file. |
| `profile=standalone` | Always uses the bundled open replacements and built-in get-up poses. Your previous export stays on disk. |
| `profile=gta` | Explicit local mode. Missing required files produce a startup error. |

The two profiles have separate tuning caches. Expect differences in body proportions, hit reactions, movement and recovery. The [source and limitations](../native-patches/standalone/README.md) describe the replacements.

### Optional local export on Forge

To choose the local profile, open a singleplayer world and enter the client command below with the path to your own folder containing `GTAIV.exe`. Steam Complete Edition 1.2.0.59 and 1.0.8.0 are supported export targets.

```text
/ragdoll-export C:\SteamLibrary\steamapps\common\Grand Theft Auto IV\GTAIV
```

A successful export creates a new `nm-export-…` directory and selects it with `profile=auto`. Restart to switch away from an already running standalone SDK. The optional `getup.txt` clips are separate. See [local data](data-setup.md) for file names and the manual setup. Keep all game-derived files on your machine.

### Troubleshooting

- **Missing SDK or missing `nm_build_standalone`** — Check that there is only one copy of the mod, the DLL is from this release and `library=` points to it. The older 0.3.8 SDK has no standalone entry point.
- **Physics unavailable after upgrading** — Check the beginning of `latest.log`. To rule out a stale local export, use `profile=standalone` and restart. Keep the export files for local use.
- **Wrong platform or unsupported CPU** — This release provides only the Windows x64 x86-64-v3 DLL. Check CPU compatibility before loading it. On other platforms the Windows package cannot run the physics.
- **Checksums** — Compare the downloaded ZIP with `SHA256SUMS.txt` on the same release using `Get-FileHash -Algorithm SHA256 <file>` in PowerShell.

## Fabric 0.3.1 and older Forge builds

The published Fabric build still requires its own [matching release](https://github.com/SpringBridgee/Delirium-physics-in-Minecraft/releases/tag/v0.3.1), Fabric Loader 0.15+, Fabric API and your local GTA IV data. Use its corresponding SDK and the [manual export instructions](data-setup.md#manual-export). Older Forge versions also require local data. Keep Forge and Fabric instances separate.

## 中文安装说明

**Forge 0.4.0 首次启动无需 GTA IV。** 适用于 Minecraft Java 1.20.1、Forge 47.x（测试版本 47.2.18）、Java 17 或兼容版本，以及支持 x86-64-v3（含 AVX2 和 FMA）的 Windows x64 电脑。

1. 完全退出游戏或关闭服务端。打开实际的游戏实例根目录，通常能看到 `mods` 和 `config`。开启版本隔离时，请进入对应版本目录。
2. 移走旧版 Active Ragdoll JAR。下载并解压[整合包](https://github.com/SpringBridgee/Delirium-physics-in-Minecraft/releases/download/v0.4.0/active-ragdoll-forge-0.4.0-windows-x64.zip)到实例根目录，允许覆盖旧版 DLL。升级也要同时更换这两个文件。保留已有配置和本机导出。
3. 确认有 `mods/active-ragdoll-forge-0.4.0.jar` 和 `config/activeragdoll/delirium_physics.dll`。单独的公开 JAR 不含原生引擎。若设置过 `library=`，也要更新它指向的 DLL。
4. 启动后检查 `logs/latest.log`，新装应出现 `Delirium Physics 100 ready (standalone` 和 `Rig check: 0 problem(s)`。有命令权限时可用 `/ragdoll` 生成假人。联机双方需要相同版本 JAR，运行物理的服务端需要配套 DLL。

默认 `profile=auto` 会沿用完整的旧导出。想保留旧文件并切换到独立模式，可在 `config/activeragdoll/activeragdoll.properties` 中写入 `profile=standalone`，然后完全重启。显式选择 `profile=gta` 时缺少本机文件会报错。两种模式的受击、动作和起身细节有差别。

想使用自有 GTA IV 的参数时，可在单人世界输入 `/ragdoll-export` 加空格和直接包含 `GTAIV.exe` 的文件夹完整路径。导出成功后重启。导出文件仅限本机使用，切勿分享。Fabric 0.3.1 仍需[旧版手动配置](data-setup.md#manual-export)，不能使用这个 Forge 整合包。
