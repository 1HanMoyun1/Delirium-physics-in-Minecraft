param(
    [Parameter(Mandatory=$true)][string]$SdkRoot,
    [string]$CargoHome,
    [string]$RustupHome,
    [switch]$Release
)
$ErrorActionPreference = 'Stop'
$source = (Resolve-Path -LiteralPath $SdkRoot).Path
if (!(Test-Path -LiteralPath (Join-Path $source '.cargo/config.toml'))) {
    throw 'Missing SDK .cargo/config.toml; building without its target flags changes physics behavior.'
}
if ($CargoHome) { $env:CARGO_HOME = (Resolve-Path -LiteralPath $CargoHome).Path; $env:PATH = "$env:CARGO_HOME\bin;$env:PATH" }
if ($RustupHome) { $env:RUSTUP_HOME = (Resolve-Path -LiteralPath $RustupHome).Path }
$sdkSources = Join-Path $source 'crates/delirium-sdk/src'
$dataSources = Join-Path $source 'crates/delirium-data/src'
# Only these three GPL stand-ins enter the library. Never stage a local config or an export folder.
$expected = @{
    'homer-own.json' = '0CE9D5E208DAC5BC01F45CDF7AFC2258ECEE41135D00E0F5E2A6E1DE2B31E162'
    'taskparams-own.txt' = '85ED452B5FBEFA56FF6B59701384BA1C75616BF9E1515080DC3A115E66E5657D'
    'kv-own.txt' = '54F2D051CDDAD54AE5749151F3254AE7C12DE3FE18418A8B3492EE3E94AB880D'
}
foreach ($name in $expected.Keys) {
    $file = Join-Path $PSScriptRoot "standalone/$name"
    if ((Get-FileHash -LiteralPath $file -Algorithm SHA256).Hash -ne $expected[$name]) {
        throw "Unexpected standalone data in $name. Check the pinned revision and LF line endings."
    }
}
foreach ($name in 'homer-own.json', 'taskparams-own.txt') {
    Copy-Item -LiteralPath (Join-Path $PSScriptRoot "standalone/$name") -Destination $sdkSources -Force
}
Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'standalone/kv-own.txt') -Destination $dataSources -Force
Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'standalone-values.rs') -Destination (Join-Path $dataSources 'standalone_values.rs') -Force
Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'standalone.rs') -Destination $sdkSources -Force
$kvSource = Join-Path $dataSources 'kv.rs'
if (-not (Select-String -LiteralPath $kvSource -SimpleMatch 'pub mod standalone;' -Quiet)) {
    Add-Content -LiteralPath $kvSource -Value @('', '#[path = "standalone_values.rs"]', 'pub mod standalone;')
}
Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'gta-export.rs') -Destination (Join-Path $sdkSources 'gta_export.rs') -Force
Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'item-world.rs') -Destination (Join-Path $sdkSources 'item_world.rs') -Force
$libSource = Join-Path $sdkSources 'lib.rs'
if (-not (Select-String -LiteralPath $libSource -SimpleMatch 'kv::standalone::active()' -Quiet)) {
    throw 'Apply profile-isolation.patch before building the SDK. See native-patches/README.md.'
}
foreach ($module in 'gta_export', 'item_world', 'standalone') {
    if (-not (Select-String -LiteralPath $libSource -SimpleMatch "mod $module;" -Quiet)) {
        Add-Content -LiteralPath $libSource -Value "`nmod $module;"
    }
}
Push-Location -LiteralPath $source
try {
    # Cargo discovers .cargo/config.toml from the current directory, NOT --manifest-path.
    $cargoArgs = @('build', '--locked', '-p', 'delirium-sdk', '--lib')
    if ($Release) { $cargoArgs += '--release' }
    & cargo @cargoArgs
    if ($LASTEXITCODE -ne 0) { throw "SDK build failed: $LASTEXITCODE" }
} finally { Pop-Location }
