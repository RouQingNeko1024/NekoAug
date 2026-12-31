# OpenAugustus offline build script (JDK 8 + JavaFX, no Maven/network required)
# Usage:  powershell -ExecutionPolicy Bypass -File build.ps1
param(
    [string]$ProjectDir = $PSScriptRoot,
    [string]$JdkDir     = 'D:\pcl2\JAVA\zulu8.94.0.17-ca-fx-jdk8.0.492-win_x64',
    [string]$LibDir     = "$PSScriptRoot\libs"
)

$ErrorActionPreference = 'Stop'
$src     = Join-Path $ProjectDir 'src\main\java'
$res     = Join-Path $ProjectDir 'src\main\resources'
$out     = Join-Path $ProjectDir 'target\classes'
$jarPath = Join-Path $ProjectDir 'target\nekoaug-1.30.jar'

$javac = Join-Path $JdkDir 'bin\javac.exe'
$jar   = Join-Path $JdkDir 'bin\jar.exe'
foreach ($t in @($javac, $jar)) { if (-not (Test-Path $t)) { throw "Toolchain not found: $t" } }

# Platform classes: rt.jar (JDK internals used by the vendor crypto), JCE, JSSE, JavaFX 8
$boot = @(
    "$JdkDir\jre\lib\rt.jar"
    "$JdkDir\jre\lib\jce.jar"
    "$JdkDir\jre\lib\jsse.jar"
    "$JdkDir\jre\lib\ext\jfxrt.jar"
) -join ';'

# fat runtime jar holds netty/oshi/gson etc.; guava 21 + commons-lang3 provide APIs
# missing from the stripped copies inside it; lombok is the annotation processor.
$cp = @(
    "$LibDir\air-via-java8.jar"
    "$LibDir\air-seed-java8.jar"
    "$LibDir\guava.jar"
    "$LibDir\commons-lang3.jar"
    "$LibDir\jinput.jar"
    "$LibDir\annotations.jar"
    "$LibDir\jsr305.jar"
    "$ProjectDir\libs\augustus-runtime-deps.jar"
    "$LibDir\lombok.jar"
) -join ';'

if (Test-Path $out) {
    $expected = [IO.Path]::GetFullPath((Join-Path $ProjectDir 'target\classes'))
    if ((Resolve-Path $out).Path -ne $expected -or ((Get-Item $out).Attributes -band [IO.FileAttributes]::ReparsePoint)) { throw 'Unexpected classes directory' }
    Remove-Item -LiteralPath $expected -Recurse -Force
}
New-Item -ItemType Directory -Force -Path $out | Out-Null
Get-ChildItem -Recurse -Filter *.java $src | ForEach-Object { $_.FullName.Replace('\', '/') } |
    Set-Content -Path "$ProjectDir\target\sources.txt" -Encoding ASCII

Write-Host "Compiling $((Get-Content "$ProjectDir\target\sources.txt").Count) sources ..."
& $javac -J-Xmx6g -nowarn -encoding UTF-8 -source 1.8 -target 1.8 `
    -bootclasspath $boot -cp $cp -d $out "@$ProjectDir\target\sources.txt"
if ($LASTEXITCODE -ne 0) { throw "javac failed with exit code $LASTEXITCODE" }

Write-Host 'Copying resources ...'
robocopy $res $out /E /NFL /NDL /NJH /NJS /NP | Out-Null
if ($LASTEXITCODE -ge 8) { throw "robocopy failed with exit code $LASTEXITCODE" }

# The stock 1.8.9 launch profile ships neither fastutil, nor guava >= 18, nor
# commons-lang3, nor Slick - all of which this client links against. Bundle the
# classes the client actually needs so the jar runs on a plain 1.8.9 classpath.
Add-Type -AssemblyName System.IO.Compression.FileSystem
$bundle = @(
    @{ Jar = (Join-Path $LibDir 'air-seed-java8.jar'); Prefixes = @('com/seedfinding/'); Excludes = @() },
    @{ Jar = (Join-Path $LibDir 'air-via-java8.jar'); Prefixes = @(''); Excludes = @('META-INF/MANIFEST.MF') },
    @{ Jar = (Join-Path $LibDir 'fastutil.jar'); Prefixes = @('it/unimi/dsi/fastutil/'); Excludes = @() },
    @{ Jar = (Join-Path $LibDir 'guava.jar'); Prefixes = @('com/google/common/'); Excludes = @() },
    @{ Jar = (Join-Path $LibDir 'commons-lang3.jar'); Prefixes = @('org/apache/commons/lang3/'); Excludes = @() },
    # The client was written against the vendor's own dependency bundle, which the
    # stock 1.8.9 profile does not provide (snakeyaml, slf4j, viaversion, onnxruntime,
    # slick, jfoenix, jsonwebtoken ...). Bundle it, but keep the packages that the
    # vanilla profile supplies with native or version-locked implementations.
    @{ Jar = (Join-Path $LibDir 'augustus-runtime-deps.jar'); Prefixes = @('');
       Excludes = @('com/viaversion/', 'ViaBackwards/', 'ViaLegacy/', 'ViaVersion/', 'ViaAprilFools/', 'org/lwjgl/', 'io/netty/', 'com/mojang/', 'org/apache/', 'com/google/', 'META-INF/') }
)
foreach ($b in $bundle) {
    if (-not (Test-Path $b.Jar)) {
        throw ('Missing runtime dependency: ' + $b.Jar)
    }
    Write-Host ('Bundling ' + (Split-Path $b.Jar -Leaf) + ' ...')
    $zip = [System.IO.Compression.ZipFile]::OpenRead($b.Jar)
    try {
        foreach ($entry in $zip.Entries) {
            if ($entry.FullName.EndsWith('/')) { continue }
            $skip = $false
            foreach ($x in $b.Excludes) { if ($entry.FullName.StartsWith($x)) { $skip = $true; break } }
            if ($skip) { continue }
            $match = $false
            foreach ($w in $b.Prefixes) { if ($w -eq '' -or $entry.FullName.StartsWith($w)) { $match = $true; break } }
            if (-not $match) { continue }
            $dest = Join-Path $out ($entry.FullName -replace '/', '\')
            $dir = Split-Path $dest -Parent
            New-Item -ItemType Directory -Force -Path $dir | Out-Null
            [System.IO.Compression.ZipFileExtensions]::ExtractToFile($entry, $dest, $true)
        }
    } finally { $zip.Dispose() }
}

Write-Host 'Packaging jar ...'
Push-Location $out
try { & $jar cf $jarPath . } finally { Pop-Location }
if ($LASTEXITCODE -ne 0) { throw "jar failed with exit code $LASTEXITCODE" }

"Build OK: $((Get-ChildItem -Recurse -Filter *.class $out).Count) classes -> $jarPath"


