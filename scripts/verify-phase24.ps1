$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
$contentPath = Join-Path $repoRoot 'app/src/main/assets/catalog/localization/en/phase24.json'
if (-not (Test-Path -LiteralPath $contentPath -PathType Leaf)) { throw 'Phase 24 English localization file is missing.' }
$content = Get-Content -LiteralPath $contentPath -Raw -Encoding UTF8 | ConvertFrom-Json
if ($content.phase -ne 24 -or $content.locale -ne 'en' -or $content.cards.Count -ne 20) { throw 'Expected Phase 24 English localization with exactly 20 cards.' }
$expected = @('vocab-01','life-1','vocab-03','vocab-04','vocab-05','vocab-06','vocab-07','vocab-08','vocab-09','vocab-10','shop-2','vocab-12','vocab-13','vocab-14','vocab-15','vocab-16','vocab-17','extra-01','extra-02','extra-03')
$ids = @($content.cards | ForEach-Object { $_.id })
if (@($ids | Sort-Object -Unique).Count -ne 20) { throw 'Card IDs must be unique.' }
if (($ids -join '|') -ne ($expected -join '|')) { throw 'Phase 24 card IDs or order do not match the planned first 20 deck cards.' }
$contexts = @()
foreach ($card in $content.cards) {
    if ([string]::IsNullOrWhiteSpace($card.koreanText) -or [string]::IsNullOrWhiteSpace($card.label) -or [string]::IsNullOrWhiteSpace($card.context)) { throw "Required English content is blank for $($card.id)." }
    if ($card.label.Length -gt 80 -or $card.context.Length -gt 220) { throw "English content exceeds the length limits for $($card.id)." }
    if ($card.label -match '^\s|\s$' -or $card.context -match '^\s|\s$') { throw "English content has surrounding whitespace for $($card.id)." }
    $contexts += $card.context.Trim().ToLowerInvariant()
}
if (@($contexts | Sort-Object -Unique).Count -ne 20) { throw 'Contexts must be distinct across the batch.' }
Write-Output 'Phase 24 English localization validation passed: 20 ordered cards with concise, distinct labels and contexts.'
