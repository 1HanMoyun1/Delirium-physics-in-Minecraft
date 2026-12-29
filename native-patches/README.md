# Delirium SDK for Active Ragdoll

Forge 0.4.0 uses the Delirium Physics 0.9.3 C SDK with Rapier and an [open standalone profile](standalone/README.md). The [Windows x64 package](https://github.com/SpringBridgee/Delirium-physics-in-Minecraft/releases/download/v0.4.0/active-ragdoll-forge-0.4.0-windows-x64.zip) contains the library in `config/activeragdoll/`. The public JAR contains no native code. GTA IV and local exports are optional. Do not package a player's configuration directory or a DLL from that directory.

## Build the published SDK

Download [active-ragdoll-sdk-0.4.0-source.zip](https://github.com/SpringBridgee/Delirium-physics-in-Minecraft/releases/download/v0.4.0/active-ragdoll-sdk-0.4.0-source.zip), verify it against the release's SHA256SUMS.txt and unpack it. This is the patched three-crate workspace used for the DLL. It includes the replacements, lockfile and C header. The Playroom and its assets are outside the build.

Use a Rust toolchain supporting the 2024 edition and a Windows x64 linker. From the directory containing `Cargo.lock` and `.cargo/config.toml`, run the following in PowerShell.

```powershell
$env:CARGO_PROFILE_DEV_DEBUG = '0'
$env:CARGO_PROFILE_DEV_INCREMENTAL = 'false'
$env:CARGO_PROFILE_DEV_SPLIT_DEBUGINFO = 'off'
$env:RUSTFLAGS = '-C target-cpu=x86-64-v3'
cargo build --locked -p delirium-sdk --lib
```

The output is `target/debug/delirium_physics.dll`. Use the optimized dev profile (`opt-level = 3`) and a CPU supporting x86-64-v3, including AVX2 and FMA. The distribution was built with Rust 1.101.0 for `x86_64-pc-windows-gnu` and LLVM-MinGW UCRT. The source package includes the specific GNU linker flags. With MSVC, Cargo also sets the target CPU in the workspace config. Config discovery starts in the current directory. Switching toolchain, target or profile can change simulation results.

## Reapply the patches to upstream

Start from a fresh checkout of [SpringBridgee/delirium-physics at c110e0e](https://github.com/SpringBridgee/delirium-physics/commit/c110e0ebb47d6abcd203e2e8eb0ba3009a8336b6). From the Active Ragdoll repository, point `$sdk` to that checkout.

```powershell
$sdk = (Resolve-Path ../delirium-physics).Path
$patches = (Resolve-Path ./native-patches).Path
foreach ($name in 'detached-contact-routing', 'static-terrain-impact', 'item-world-dependency', 'profile-isolation') {
    git -C $sdk apply --ignore-space-change "$patches/$name.patch"
    if ($LASTEXITCODE) { throw "Cannot apply $name" }
}
./native-patches/build-sdk.ps1 -SdkRoot $sdk
```

The script checks the three pinned inputs, adds the modules and invokes Cargo with `--locked`. Optional `-CargoHome` and `-RustupHome` select an existing toolchain. For the GNU target, set `RUSTFLAGS` as above. Use the release source ZIP for the exact dependency set of the reduced workspace.

| Change | Effect |
| --- | --- |
| `detached-contact-routing.patch` | Sends state writes and impulses to detached parts. Forge checks `nm_detached_contacts_supported` before allowing new cuts. |
| `static-terrain-impact.patch` | Reports the strongest fast terrain contact. Forge reconciles its damage with vanilla fall damage. |
| `item-world-dependency.patch` and `item-world.rs` | Add Rapier 0.36.1 and the C interface for physical drops. |
| `standalone-values.rs`, `standalone.rs` and `standalone/` | Supply the replacement table, character and task settings. `nm_build_standalone()` returns an owned build to release with `nm_build_destroy`. |
| `profile-isolation.patch` | Keeps the process-wide standalone and local profiles separate. Initialize one profile before creating agents. Restart to change it. |
| `gta-export.rs` | Provides `nm_export_gta_files` for the optional singleplayer command. The exporter uses a separate library instance and keeps the result on the player's computer. |

For a clean smoke test put the newly built library alone in `config/activeragdoll`. Follow [the development guide](../docs/dev.md) to run the core tests and Forge GameTests.
