$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
$manifestPath = Join-Path $repoRoot 'app/src/main/assets/catalog/manifest.v1.json'
$schemaPath = Join-Path $repoRoot 'app/src/main/assets/catalog/manifest.schema.json'
$testPath = Join-Path $repoRoot 'app/src/test/java/com/ringlebell/signkorean/domain/catalog/CatalogManifestJsonParserTest.kt'
foreach ($path in @($manifestPath, $schemaPath, $testPath)) {
    if (-not (Test-Path -LiteralPath $path -PathType Leaf)) { throw "Phase 8 contract failed: required artifact '$path' is missing." }
}
$manifest = Get-Content -Raw $manifestPath | ConvertFrom-Json
$expectedWords = @('호떡', '화장실', '명동역', '홍대입구역', '시장', '광화문역', '성수역', '여의도역', '핫도그', '출구', '환전', '약국', '택시', '카페', '삼겹살', '치킨', '한복')
if ($manifest.cards.Count -ne 17 -or (@($manifest.cards | Sort-Object order | ForEach-Object koreanText) -join '|') -ne ($expectedWords -join '|')) {
    throw 'Phase 8 contract failed: HTML card migration count or order changed.'
}
if ($manifest.cards.koreanText -contains '포장') { throw 'Phase 8 contract failed: excluded word 포장 returned to the catalog.' }
if ($manifest.cards | Where-Object { -not (Test-Path -LiteralPath (Join-Path (Join-Path $repoRoot 'app/src/main/assets/catalog') $_.image.reference) -PathType Leaf) }) {
    throw 'Phase 8 contract failed: a card references a missing image asset.'
}
if ($manifest.cards | Where-Object { $_.meanings.en -eq $null -or $_.meanings.ja -eq $null -or $_.source.rightsStatus -notin @('VERIFIED', 'REVIEW_REQUIRED') }) {
    throw 'Phase 8 contract failed: a card is missing localization or media rights status.'
}
$schema = Get-Content -Raw $schemaPath | ConvertFrom-Json
if ($schema.'$defs'.source.required -notcontains 'rightsStatus') { throw 'Phase 8 contract failed: rights review status is not required by the schema.' }
$tests = Get-Content -Raw $testPath
foreach ($case in @('htmlCatalogMigration_containsAllSeventeenOrderedWordsAndLocalizations', 'parserMapsManifestFieldsAndRightsStatus')) {
    if ($tests -notmatch [regex]::Escape($case)) { throw "Phase 8 contract failed: migration regression test '$case' is missing." }
}
Write-Output 'Phase 8 HTML catalog migration contract passed.'
