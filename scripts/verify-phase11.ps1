$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
$domainRoot = Join-Path $repoRoot 'app/src/main/java/com/ringlebell/signkorean/domain/port'
$viewModelPath = Join-Path $repoRoot 'app/src/main/java/com/ringlebell/signkorean/feature/home/HomeViewModel.kt'
$testPath = Join-Path $repoRoot 'app/src/test/java/com/ringlebell/signkorean/data/catalog/AssetWordCatalogTest.kt'
foreach ($name in @('FavoriteStore.kt', 'LearningProgressStore.kt', 'WordCatalog.kt', 'PackStore.kt')) {
    if (-not (Test-Path -LiteralPath (Join-Path $domainRoot $name) -PathType Leaf)) { throw "Phase 11 contract failed: missing port '$name'." }
}
if ((Get-Content -Raw $viewModelPath) -match 'LearningStorageDao|RoomDatabase') {
    throw 'Phase 11 contract failed: a feature ViewModel depends on a database implementation.'
}
if (-not (Test-Path -LiteralPath $testPath -PathType Leaf)) { throw 'Phase 11 contract failed: injected fake catalog reader test is missing.' }
Write-Output 'Phase 11 repository boundary contract passed.'
