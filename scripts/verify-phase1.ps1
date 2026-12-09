$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
$requiredFiles = @(
    'settings.gradle.kts',
    'build.gradle.kts',
    'gradle/libs.versions.toml',
    'app/build.gradle.kts',
    'app/src/main/AndroidManifest.xml',
    'app/src/main/java/com/ringlebell/signkorean/MainActivity.kt',
    'app/src/main/res/values/strings.xml',
    'app/src/main/res/values-ja/strings.xml'
)

foreach ($relativePath in $requiredFiles) {
    $path = Join-Path $repoRoot $relativePath
    if (-not (Test-Path -LiteralPath $path -PathType Leaf)) {
        throw "Phase 1 contract failed: required file is missing: $relativePath"
    }
}

$settings = Get-Content -Raw (Join-Path $repoRoot 'settings.gradle.kts')
$appBuild = Get-Content -Raw (Join-Path $repoRoot 'app/build.gradle.kts')
$catalog = Get-Content -Raw (Join-Path $repoRoot 'gradle/libs.versions.toml')
$manifest = Get-Content -Raw (Join-Path $repoRoot 'app/src/main/AndroidManifest.xml')

$includedProjects = [regex]::Matches($settings, '(?m)^\s*include\((.*?)\)\s*$')
if ($includedProjects.Count -ne 1 -or $includedProjects[0].Groups[1].Value -ne '":app"') {
    throw 'Phase 1 contract failed: settings must include exactly the :app module.'
}
if ($appBuild -notmatch 'minSdk\s*=\s*23' -or $appBuild -notmatch 'compileSdk\s*=\s*36') {
    throw 'Phase 1 contract failed: app must declare the reviewed API levels (minSdk 23, compileSdk 36).'
}
if ($appBuild -notmatch 'buildTypes\s*\{' -or $appBuild -notmatch 'getByName\("release"\)') {
    throw 'Phase 1 contract failed: debug and release build types must be explicit.'
}
if ($appBuild -notmatch 'compilerOptions\s*\{' -or $appBuild -notmatch 'JvmTarget\.JVM_17') {
    throw 'Phase 1 contract failed: Kotlin JVM target must use the typed compilerOptions DSL.'
}
if ($catalog -notmatch '\[versions\]' -or $catalog -notmatch '\[plugins\]' -or $catalog -notmatch 'compose-bom') {
    throw 'Phase 1 contract failed: plugin and Compose dependency versions must be centralized in the version catalog.'
}
if ($manifest -match '<uses-permission') {
    throw 'Phase 1 contract failed: the initial app must not request permissions.'
}

Write-Output 'Phase 1 project contract passed.'
