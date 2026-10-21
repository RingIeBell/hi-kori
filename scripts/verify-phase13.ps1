$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
$port = Join-Path $repoRoot 'app/src/main/java/com/ringlebell/signkorean/domain/port/PronunciationPlayer.kt'
$adapter = Join-Path $repoRoot 'app/src/main/java/com/ringlebell/signkorean/data/audio/AndroidPronunciationPlayer.kt'
$test = Join-Path $repoRoot 'app/src/androidTest/java/com/ringlebell/signkorean/data/audio/AndroidPronunciationPlayerTest.kt'
foreach ($path in @($port, $adapter, $test)) {
    if (-not (Test-Path -LiteralPath $path -PathType Leaf)) { throw "Phase 13 contract failed: required artifact '$path' is missing." }
}
$adapterText = Get-Content -Raw $adapter
foreach ($case in @('prepareAsync', 'releaseActivePlayer', 'isSafeAudioReference')) {
    if ($adapterText -notmatch [regex]::Escape($case)) { throw "Phase 13 contract failed: adapter behavior '$case' is missing." }
}
Write-Output 'Phase 13 pronunciation playback contract passed.'
