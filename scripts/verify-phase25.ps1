$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
$contentPath = Join-Path $repoRoot 'app/src/main/assets/catalog/localization/en/phase25.json'
if (-not (Test-Path -LiteralPath $contentPath -PathType Leaf)) { throw 'Phase 25 English localization file is missing.' }
$content = Get-Content -LiteralPath $contentPath -Raw -Encoding UTF8 | ConvertFrom-Json
if ($content.phase -ne 25 -or $content.locale -ne 'en' -or $content.cards.Count -ne 20) { throw 'Expected Phase 25 English localization with exactly 20 cards.' }
$expected = @('extra-04','extra-05','extra-06','extra-07','extra-08','extra-09','extra-10','extra-11','extra-12','extra-13','extra-14','extra-15','extra-16','extra-17','extra-18','extra-19','extra-20','extra-21','extra-22','extra-23')
$ids = @($content.cards | ForEach-Object { $_.id })
if (@($ids | Sort-Object -Unique).Count -ne 20) { throw 'Card IDs must be unique.' }
if (($ids -join '|') -ne ($expected -join '|')) { throw 'Phase 25 card IDs or order do not match the planned deck positions 21–40.' }
$imageCatalog = Join-Path $repoRoot 'app/src/main/assets/catalog'
$expectedTargets = @(
    (Get-Content (Join-Path $imageCatalog 'phase18-images.json') -Raw -Encoding UTF8 | ConvertFrom-Json).images | Select-Object -Skip 3 | ForEach-Object { $_.koreanTarget }
    (Get-Content (Join-Path $imageCatalog 'phase19-images.json') -Raw -Encoding UTF8 | ConvertFrom-Json).images | ForEach-Object { $_.koreanTarget }
    (Get-Content (Join-Path $imageCatalog 'phase20-images.json') -Raw -Encoding UTF8 | ConvertFrom-Json).images | Select-Object -First 1 | ForEach-Object { $_.koreanTarget }
)
$contexts = @()
for ($index = 0; $index -lt $content.cards.Count; $index++) {
    $card = $content.cards[$index]
    if ([string]::IsNullOrWhiteSpace($card.koreanText) -or [string]::IsNullOrWhiteSpace($card.label) -or [string]::IsNullOrWhiteSpace($card.context)) { throw "Required English content is blank for $($card.id)." }
    if ($card.koreanText -ne $expectedTargets[$index]) { throw "Korean learning target does not match the sign image metadata for $($card.id)." }
    if ($card.label.Length -gt 80 -or $card.context.Length -gt 220) { throw "English content exceeds the length limits for $($card.id)." }
    if ($card.label -match '^\s|\s$' -or $card.context -match '^\s|\s$') { throw "English content has surrounding whitespace for $($card.id)." }
    $contexts += $card.context.Trim().ToLowerInvariant()
}
if (@($contexts | Sort-Object -Unique).Count -ne 20) { throw 'Contexts must be distinct across the batch.' }
if (@($content.cards | Where-Object { $_.label -notmatch 'Station$' }).Count -ne 0) { throw 'All Phase 25 English labels must identify the pictured station name as a station.' }
Write-Output 'Phase 25 English localization validation passed: cards 21–40 are ordered, distinct, concise station-sign explanations.'
