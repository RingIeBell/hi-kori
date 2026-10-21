$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
$builderPath = Join-Path $repoRoot 'app/src/main/java/com/ringlebell/signkorean/domain/LearningDeckBuilder.kt'
$testPath = Join-Path $repoRoot 'app/src/test/java/com/ringlebell/signkorean/domain/LearningDeckBuilderTest.kt'
foreach ($path in @($builderPath, $testPath)) {
    if (-not (Test-Path -LiteralPath $path -PathType Leaf)) { throw "Phase 9 contract failed: required artifact '$path' is missing." }
}
$tests = Get-Content -Raw $testPath
foreach ($case in @('combinesInstalledPacksOnceInEditorialOrderAndSkipsEmptyPack', 'emptyInstalledPacksProduceEmptyDeck', 'duplicateEditorialIdsAndUnknownInstalledIdsAreRejected')) {
    if ($tests -notmatch [regex]::Escape($case)) { throw "Phase 9 contract failed: deck regression test '$case' is missing." }
}
Write-Output 'Phase 9 full-deck ordering contract passed.'
