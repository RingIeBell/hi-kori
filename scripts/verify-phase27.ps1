$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
$base = Join-Path $repoRoot 'app/src/main/assets/catalog/localization/en'
$phasePath = Join-Path $base 'phase27.json'
$glossaryPath = Join-Path $base 'glossary.json'
if (-not (Test-Path -LiteralPath $phasePath -PathType Leaf)) { throw 'Phase 27 English localization file is missing.' }
if (-not (Test-Path -LiteralPath $glossaryPath -PathType Leaf)) { throw 'English localization glossary is missing.' }
$phase = Get-Content -LiteralPath $phasePath -Raw -Encoding UTF8 | ConvertFrom-Json
$glossary = Get-Content -LiteralPath $glossaryPath -Raw -Encoding UTF8 | ConvertFrom-Json
if ($phase.phase -ne 27 -or $phase.locale -ne 'en' -or $phase.cards.Count -ne 20) { throw 'Expected Phase 27 English localization with exactly 20 cards.' }
$expected = @('extra-44','extra-45','extra-46','extra-47','extra-48','extra-49','extra-50','extra-51','extra-52','extra-53','extra-54','extra-55','extra-56','extra-57','extra-58','extra-59','extra-60','extra-61','extra-62','extra-63')
$ids = @($phase.cards | ForEach-Object { $_.id })
if (@($ids | Sort-Object -Unique).Count -ne 20 -or ($ids -join '|') -ne ($expected -join '|')) { throw 'Phase 27 card IDs must uniquely match deck positions 61–80.' }
$imageCatalog = Join-Path $repoRoot 'app/src/main/assets/catalog'
$expectedTargets = @(
    (Get-Content (Join-Path $imageCatalog 'phase21-images.json') -Raw -Encoding UTF8 | ConvertFrom-Json).images | Select-Object -Skip 10 | ForEach-Object { $_.koreanTarget }
    (Get-Content (Join-Path $imageCatalog 'phase22-images.json') -Raw -Encoding UTF8 | ConvertFrom-Json).images | ForEach-Object { $_.koreanTarget }
    (Get-Content (Join-Path $imageCatalog 'phase23-images.json') -Raw -Encoding UTF8 | ConvertFrom-Json).images | ForEach-Object { $_.koreanTarget }
)
$contexts = @()
for ($index = 0; $index -lt $phase.cards.Count; $index++) {
    $card = $phase.cards[$index]
    if ([string]::IsNullOrWhiteSpace($card.koreanText) -or [string]::IsNullOrWhiteSpace($card.label) -or [string]::IsNullOrWhiteSpace($card.context)) { throw "Required English content is blank for $($card.id)." }
    if ($card.koreanText -ne $expectedTargets[$index]) { throw "Korean learning target does not match the sign image metadata for $($card.id)." }
    if ($card.label -notmatch 'Station$') { throw "Station label is missing for $($card.id)." }
    if ($card.label.Length -gt 80 -or $card.context.Length -gt 220) { throw "English content exceeds the length limits for $($card.id)." }
    $contexts += $card.context.Trim().ToLowerInvariant()
}
if (@($contexts | Sort-Object -Unique).Count -ne 20) { throw 'Contexts must be distinct across the batch.' }
if ($glossary.locale -ne 'en' -or $glossary.terms.Count -lt 9) { throw 'The English glossary must define at least nine shared terms.' }
if (@($glossary.terms | ForEach-Object { $_.term } | Sort-Object -Unique).Count -ne $glossary.terms.Count) { throw 'Glossary terms must be unique.' }
foreach ($term in $glossary.terms) { if ([string]::IsNullOrWhiteSpace($term.term) -or [string]::IsNullOrWhiteSpace($term.guidance)) { throw 'Glossary term and guidance are required.' } }
$allCards = @()
foreach ($number in 24..27) {
    $path = Join-Path $base "phase$number.json"
    if (-not (Test-Path -LiteralPath $path -PathType Leaf)) { throw "English localization Phase $number is missing." }
    $batch = Get-Content -LiteralPath $path -Raw -Encoding UTF8 | ConvertFrom-Json
    if ($batch.locale -ne 'en' -or $batch.cards.Count -ne 20) { throw "English Phase $number must contain exactly 20 cards." }
    $allCards += @($batch.cards)
}
if ($allCards.Count -ne 80 -or @($allCards | ForEach-Object id | Sort-Object -Unique).Count -ne 80) { throw 'The completed English localization must contain 80 unique card records.' }
foreach ($card in $allCards) { if ([string]::IsNullOrWhiteSpace($card.label) -or [string]::IsNullOrWhiteSpace($card.context)) { throw "English localization is incomplete for $($card.id)." } }
Write-Output 'Phase 27 English localization validation passed: 80-card batch set, image targets, and glossary are complete.'
