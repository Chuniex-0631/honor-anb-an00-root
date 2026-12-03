param(
    [Parameter(Mandatory = $true)][string]$SdkRoot,
    [string]$BuildToolsVersion = '35.0.0',
    [string]$Keystore,
    [string]$StorePass,
    [string]$KeyAlias
)
$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot
$bt = Join-Path $SdkRoot "build-tools/$BuildToolsVersion"
$androidJar = Join-Path $SdkRoot 'platforms/android-35/android.jar'
$out = Join-Path $root 'build'
if (Test-Path $out) { Remove-Item $out -Recurse -Force }
New-Item -ItemType Directory -Force (Join-Path $out 'gen'), (Join-Path $out 'classes'), (Join-Path $out 'dex') | Out-Null

& (Join-Path $bt 'aapt2.exe') compile --dir (Join-Path $root 'app/res') -o (Join-Path $out 'res.zip')
if ($LASTEXITCODE -ne 0) { throw 'Resource compile failed.' }
& (Join-Path $bt 'aapt2.exe') link -o (Join-Path $out 'base.apk') -I $androidJar `
    --manifest (Join-Path $root 'app/AndroidManifest.xml') -R (Join-Path $out 'res.zip') `
    --java (Join-Path $out 'gen') --min-sdk-version 26 --target-sdk-version 30 --auto-add-overlay
if ($LASTEXITCODE -ne 0) { throw 'Resource link failed.' }

$sources = @(Get-ChildItem -Recurse (Join-Path $root 'app/java'), (Join-Path $out 'gen') -Filter *.java | ForEach-Object FullName)
& javac --release 8 -classpath $androidJar -encoding UTF-8 -d (Join-Path $out 'classes') $sources
if ($LASTEXITCODE -ne 0) { throw 'Java compile failed.' }

$classes = @(Get-ChildItem -Recurse (Join-Path $out 'classes') -Filter *.class | ForEach-Object FullName)
& (Join-Path $bt 'd8.bat') --lib $androidJar --min-api 26 --output (Join-Path $out 'dex') $classes
if ($LASTEXITCODE -ne 0) { throw 'DEX compile failed.' }

Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [IO.Compression.ZipFile]::Open((Join-Path $out 'base.apk'), 'Update')
try {
    $entry = $zip.CreateEntry('classes.dex', [IO.Compression.CompressionLevel]::Optimal)
    $stream = $entry.Open()
    try { $data = [IO.File]::ReadAllBytes((Join-Path $out 'dex/classes.dex')); $stream.Write($data, 0, $data.Length) } finally { $stream.Dispose() }
} finally { $zip.Dispose() }

& (Join-Path $bt 'zipalign.exe') -f 4 (Join-Path $out 'base.apk') (Join-Path $out 'aligned.apk')
if ($LASTEXITCODE -ne 0) { throw 'Alignment failed.' }

if ($Keystore) {
    & (Join-Path $bt 'apksigner.bat') sign --ks $Keystore --ks-key-alias $KeyAlias --ks-pass "pass:$StorePass" --key-pass "pass:$StorePass" `
        --v1-signing-enabled true --v2-signing-enabled true --v3-signing-enabled true `
        --out (Join-Path $out 'ANB-Issue6-BuildCheck-0.2.apk') (Join-Path $out 'aligned.apk')
    if ($LASTEXITCODE -ne 0) { throw 'Signing failed.' }
    & (Join-Path $bt 'apksigner.bat') verify --verbose --print-certs (Join-Path $out 'ANB-Issue6-BuildCheck-0.2.apk')
    if ($LASTEXITCODE -ne 0) { throw 'Signature verification failed.' }
} else {
    Write-Host 'Built build/aligned.apk. Sign it with your own test keystore before installing.'
}
