$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
$resolver = Join-Path $repoRoot 'app/src/main/java/com/ringlebell/signkorean/domain/LocaleResolver.kt'
$test = Join-Path $repoRoot 'app/src/test/java/com/ringlebell/signkorean/domain/LocaleResolverTest.kt'
foreach ($path in @($resolver, $test)) {
    if (-not (Test-Path -LiteralPath $path -PathType Leaf)) { throw "Phase 16 contract failed: required artifact '$path' is missing." }
}
$testText = Get-Content -Raw $test
foreach ($case in @('resolvesExactLocaleThenLanguageMatch', 'unsupportedLanguageUsesCatalogDefaultAndNeverReturnsBlank', 'defaultCanFallBackByLanguageAndEmptyCatalogIsRejected')) {
    if ($testText -notmatch [regex]::Escape($case)) { throw "Phase 16 contract failed: locale test '$case' is missing." }
}
Write-Output 'Phase 16 locale fallback contract passed.'
