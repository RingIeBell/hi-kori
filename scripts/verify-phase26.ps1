$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
$contentPath = Join-Path $repoRoot 'app/src/main/assets/catalog/localization/en/phase26.json'
if (-not (Test-Path -LiteralPath $contentPath -PathType Leaf)) { throw 'Phase 26 English localization file is missing.' }
$content = Get-Content -LiteralPath $contentPath -Raw -Encoding UTF8 | ConvertFrom-Json
if ($content.phase -ne 26 -or $content.locale -ne 'en' -or $content.cards.Count -ne 20) { throw 'Expected Phase 26 English localization with exactly 20 cards.' }
$expected = @('extra-24','extra-25','extra-26','extra-27','extra-28','extra-29','extra-30','extra-31','extra-32','extra-33','extra-34','extra-35','extra-36','extra-37','extra-38','extra-39','extra-40','extra-41','extra-42','extra-43')
$ids = @($content.cards | ForEach-Object { $_.id })
if (@($ids | Sort-Object -Unique).Count -ne 20) { throw 'Card IDs must be unique.' }
if (($ids -join '|') -ne ($expected -join '|')) { throw 'Phase 26 card IDs or order do not match the planned deck positions 41–60.' }
$imageCatalog = Join-Path $repoRoot 'app/src/main/assets/catalog'
$expectedTargets = @(
    (Get-Content (Join-Path $imageCatalog 'phase20-images.json') -Raw -Encoding UTF8 | ConvertFrom-Json).images | Select-Object -Skip 1 | ForEach-Object { $_.koreanTarget }
    (Get-Content (Join-Path $imageCatalog 'phase21-images.json') -Raw -Encoding UTF8 | ConvertFrom-Json).images | Select-Object -First 10 | ForEach-Object { $_.koreanTarget }
)
$contexts = @()
for ($index = 0; $index -lt $content.cards.Count; $index++) {
    $card = $content.cards[$index]
    if ([string]::IsNullOrWhiteSpace($card.koreanText) -or [string]::IsNullOrWhiteSpace($card.label) -or [string]::IsNullOrWhiteSpace($card.context)) { throw "Required English content is blank for $($card.id)." }
    if ($card.koreanText -ne $expectedTargets[$index]) { throw "Korean learning target does not match the sign image metadata for $($card.id)." }
    if ($card.label -notmatch 'Station$') { throw "Station label is missing for $($card.id)." }
    if ($card.label.Length -gt 80 -or $card.context.Length -gt 220) { throw "English content exceeds the length limits for $($card.id)." }
    if ($card.label -match '^\s|\s$' -or $card.context -match '^\s|\s$') { throw "English content has surrounding whitespace for $($card.id)." }
    $contexts += $card.context.Trim().ToLowerInvariant()
}
if (@($contexts | Sort-Object -Unique).Count -ne 20) { throw 'Contexts must be distinct across the batch.' }
Write-Output 'Phase 26 English localization validation passed: cards 41–60 are ordered, distinct, concise station-sign explanations.'
