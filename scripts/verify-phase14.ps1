$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
$useCases = Join-Path $repoRoot 'app/src/main/java/com/ringlebell/signkorean/domain/usecase'
$module = Join-Path $repoRoot 'app/src/main/java/com/ringlebell/signkorean/di/UseCaseModule.kt'
$test = Join-Path $repoRoot 'app/src/test/java/com/ringlebell/signkorean/domain/usecase/CoreUseCasesTest.kt'
foreach ($path in @($useCases, $module, $test)) {
    if (-not (Test-Path -LiteralPath $path)) { throw "Phase 14 contract failed: required artifact '$path' is missing." }
}
$testText = Get-Content -Raw $test
foreach ($case in @('loadCatalogUsesCatalogPort', 'favoriteUseCasesWriteListAndRemoveThroughStorePort')) {
    if ($testText -notmatch [regex]::Escape($case)) { throw "Phase 14 contract failed: use-case test '$case' is missing." }
}
Write-Output 'Phase 14 use-case boundary contract passed.'
