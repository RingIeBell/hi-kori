$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
$schemaPath = Join-Path $repoRoot 'app/src/main/assets/catalog/manifest.schema.json'
$validatorPath = Join-Path $repoRoot 'app/src/main/java/com/ringlebell/signkorean/domain/catalog/CatalogManifestValidator.kt'
$testPath = Join-Path $repoRoot 'app/src/test/java/com/ringlebell/signkorean/domain/catalog/CatalogManifestValidatorTest.kt'
foreach ($path in @($schemaPath, $validatorPath, $testPath)) {
    if (-not (Test-Path -LiteralPath $path -PathType Leaf)) { throw "Phase 7 contract failed: required artifact '$path' is missing." }
}
$schema = Get-Content -Raw $schemaPath | ConvertFrom-Json
$tests = Get-Content -Raw $testPath
if ($schema.'$schema' -notmatch '2020-12' -or $schema.properties.schemaVersion.type -ne 'integer') { throw 'Phase 7 contract failed: catalog schema version is missing.' }
foreach ($case in @('duplicateCardIds', 'duplicateOrder', 'missingLocale', 'missingMediaFile', 'unsafeMediaPath', 'missingLicense')) {
    if ($tests -notmatch ("(?i)" + [regex]::Escape($case))) { throw "Phase 7 contract failed: validator test '$case' is missing." }
}
Write-Output 'Phase 7 catalog schema contract passed.'
