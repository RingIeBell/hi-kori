$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
$settingsModel = Join-Path $repoRoot 'app/src/main/java/com/ringlebell/signkorean/domain/AppSettings.kt'
$store = Join-Path $repoRoot 'app/src/main/java/com/ringlebell/signkorean/data/settings/DataStoreSettingsStore.kt'
$test = Join-Path $repoRoot 'app/src/test/java/com/ringlebell/signkorean/data/settings/DataStoreSettingsStoreTest.kt'
foreach ($path in @($settingsModel, $store, $test)) {
    if (-not (Test-Path -LiteralPath $path -PathType Leaf)) { throw "Phase 12 contract failed: required artifact '$path' is missing." }
}
$testText = Get-Content -Raw $test
foreach ($case in @('defaultsMatchPrototypeAndSettingsSurviveStoreRecreation', 'invalidStoredLocaleAndTextSizeFallBackToSafeDefaults')) {
    if ($testText -notmatch [regex]::Escape($case)) { throw "Phase 12 contract failed: settings test '$case' is missing." }
}
Write-Output 'Phase 12 settings persistence contract passed.'
