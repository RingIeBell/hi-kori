$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
$base = Join-Path $repoRoot 'app/src/main/assets/catalog/localization'
$contentPath = Join-Path $base 'ja/phase28.json'
if (-not (Test-Path -LiteralPath $contentPath -PathType Leaf)) { throw 'Phase 28 Japanese localization file is missing.' }
$content = Get-Content -LiteralPath $contentPath -Raw -Encoding UTF8 | ConvertFrom-Json
$englishPath = Join-Path $base 'en/phase24.json'
$english = Get-Content -LiteralPath $englishPath -Raw -Encoding UTF8 | ConvertFrom-Json
if ($content.phase -ne 28 -or $content.locale -ne 'ja' -or $content.cards.Count -ne 20) { throw 'Expected Phase 28 Japanese localization with exactly 20 cards.' }
$ids = @($content.cards | ForEach-Object { $_.id })
$expected = @($english.cards | ForEach-Object { $_.id })
if (($ids -join '|') -ne ($expected -join '|')) { throw 'Japanese cards must preserve the planned order and IDs for cards 1–20.' }
$contexts = @()
for ($index = 0; $index -lt 20; $index++) {
    $card = $content.cards[$index]
    if ($card.koreanText -ne $english.cards[$index].koreanText) { throw "Korean learning target differs from the English catalog for $($card.id)." }
    if ([string]::IsNullOrWhiteSpace($card.label) -or [string]::IsNullOrWhiteSpace($card.context)) { throw "Japanese label or context is blank for $($card.id)." }
    if ($card.label.Length -gt 80 -or $card.context.Length -gt 220) { throw "Japanese content exceeds the length limits for $($card.id)." }
    $contexts += $card.context.Trim()
}
if (@($contexts | Sort-Object -Unique).Count -ne 20) { throw 'Japanese contexts must be distinct across the batch.' }
Write-Output 'Phase 28 Japanese localization validation passed: cards 1–20 preserve Hangul targets and have distinct concise explanations.'
