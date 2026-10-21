$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
$sourceRoot = Join-Path $repoRoot 'app/src/main/java/com/ringlebell/signkorean/data/local'
$testPath = Join-Path $repoRoot 'app/src/androidTest/java/com/ringlebell/signkorean/data/local/LearningDatabaseSchemaTest.kt'
$schemaPath = Join-Path $repoRoot 'app/schemas/com.ringlebell.signkorean.data.local.SignKoreanDatabase/1.json'
foreach ($path in @(
    (Join-Path $sourceRoot 'SignKoreanDatabase.kt'),
    (Join-Path $sourceRoot 'LearningEntities.kt'),
    (Join-Path $sourceRoot 'LearningStorageDao.kt'),
    $testPath,
    $schemaPath
)) {
    if (-not (Test-Path -LiteralPath $path -PathType Leaf)) { throw "Phase 10 contract failed: required artifact '$path' is missing." }
}
$test = Get-Content -Raw $testPath
foreach ($case in @('schemaCreatesAllLearningTablesAndIndexes', 'favoriteAndSessionCardPrimaryKeysRejectDuplicates')) {
    if ($test -notmatch [regex]::Escape($case)) { throw "Phase 10 contract failed: schema test '$case' is missing." }
}
$schema = Get-Content -Raw $schemaPath | ConvertFrom-Json
if ($schema.database.version -ne 1 -or $schema.database.entities.Count -ne 5) {
    throw 'Phase 10 contract failed: exported Room schema version or table count is incorrect.'
}
Write-Output 'Phase 10 Room schema contract passed.'
