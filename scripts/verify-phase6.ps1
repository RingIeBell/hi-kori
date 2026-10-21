$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
$domainRoot = Join-Path $repoRoot 'app/src/main/java/com/ringlebell/signkorean/domain'
$testPath = Join-Path $repoRoot 'app/src/test/java/com/ringlebell/signkorean/domain/DomainModelTest.kt'
if (-not (Test-Path -LiteralPath $testPath -PathType Leaf)) { throw 'Phase 6 contract failed: domain model tests are missing.' }
$modelFiles = @(
    'SignCard.kt', 'SignCardId.kt', 'LocaleTag.kt', 'LocalizedMeaning.kt',
    'LearningSession.kt', 'LearningResponse.kt', 'Favorite.kt', 'ContentPack.kt'
)
foreach ($name in $modelFiles) {
    if (-not (Test-Path -LiteralPath (Join-Path $domainRoot $name) -PathType Leaf)) {
        throw "Phase 6 contract failed: domain model '$name' is missing."
    }
}
Get-ChildItem -LiteralPath $domainRoot -Filter '*.kt' -File -Recurse | ForEach-Object {
    if ((Get-Content -Raw $_.FullName) -match 'import\s+android\.') {
        throw "Phase 6 contract failed: Android dependency found in domain model '$($_.Name)'."
    }
}
$tests = Get-Content -Raw $testPath
foreach ($pattern in @('emptyCardId', 'blankMeaning', 'duplicateSessionCards', 'invalidSessionIndex', 'negativeFavoriteTimestamp', 'duplicatePackCards')) {
    if ($tests -notmatch ("(?i)" + [regex]::Escape($pattern))) { throw "Phase 6 contract failed: invalid-model test '$pattern' is missing." }
}
Write-Output 'Phase 6 domain model contract passed.'
