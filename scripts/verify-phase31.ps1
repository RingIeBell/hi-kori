$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
$base = Join-Path $repoRoot 'app/src/main/assets/catalog/localization'
$jaBase = Join-Path $base 'ja'
$phasePath = Join-Path $jaBase 'phase31.json'
$glossaryPath = Join-Path $jaBase 'glossary.json'
if (-not (Test-Path -LiteralPath $phasePath -PathType Leaf)) { throw 'Phase 31 Japanese localization file is missing.' }
if (-not (Test-Path -LiteralPath $glossaryPath -PathType Leaf)) { throw 'Japanese localization glossary is missing.' }
$phase = Get-Content -LiteralPath $phasePath -Raw -Encoding UTF8 | ConvertFrom-Json
$glossary = Get-Content -LiteralPath $glossaryPath -Raw -Encoding UTF8 | ConvertFrom-Json
$englishPath = Join-Path $base 'en/phase27.json'
$english = Get-Content -LiteralPath $englishPath -Raw -Encoding UTF8 | ConvertFrom-Json
if ($phase.phase -ne 31 -or $phase.locale -ne 'ja' -or $phase.cards.Count -ne 20) { throw 'Expected Phase 31 Japanese localization with exactly 20 cards.' }
$ids = @($phase.cards | ForEach-Object { $_.id })
$expected = @($english.cards | ForEach-Object { $_.id })
if (($ids -join '|') -ne ($expected -join '|')) { throw 'Japanese cards must preserve the planned order and IDs for cards 61–80.' }
$contexts = @()
for ($index = 0; $index -lt 20; $index++) {
    $card = $phase.cards[$index]
    if ($card.koreanText -ne $english.cards[$index].koreanText) { throw "Korean learning target differs from the English catalog for $($card.id)." }
    if ([string]::IsNullOrWhiteSpace($card.label) -or [string]::IsNullOrWhiteSpace($card.context)) { throw "Japanese label or context is blank for $($card.id)." }
    if ($card.label -notmatch '駅$') { throw "Japanese station label must end in 駅 for $($card.id)." }
    if ($card.label.Length -gt 80 -or $card.context.Length -gt 220) { throw "Japanese content exceeds the length limits for $($card.id)." }
    $contexts += $card.context.Trim()
}
if (@($contexts | Sort-Object -Unique).Count -ne 20) { throw 'Japanese contexts must be distinct across the batch.' }
if ($glossary.locale -ne 'ja' -or $glossary.terms.Count -lt 9) { throw 'The Japanese glossary must define at least nine shared terms.' }
if (@($glossary.terms | ForEach-Object { $_.term } | Sort-Object -Unique).Count -ne $glossary.terms.Count) { throw 'Glossary terms must be unique.' }
foreach ($term in $glossary.terms) { if ([string]::IsNullOrWhiteSpace($term.term) -or [string]::IsNullOrWhiteSpace($term.guidance)) { throw 'Glossary term and guidance are required.' }
}
$allJa = @(); $allEn = @()
foreach ($pair in @(@{ja=28; en=24},@{ja=29; en=25},@{ja=30; en=26},@{ja=31; en=27})) {
    $jaFile = Join-Path $jaBase "phase$($pair.ja).json"
    $enFile = Join-Path (Join-Path $base 'en') "phase$($pair.en).json"
    if (-not (Test-Path -LiteralPath $jaFile -PathType Leaf)) { throw "Japanese localization Phase $($pair.ja) is missing." }
    $jaBatch = Get-Content -LiteralPath $jaFile -Raw -Encoding UTF8 | ConvertFrom-Json
    $enBatch = Get-Content -LiteralPath $enFile -Raw -Encoding UTF8 | ConvertFrom-Json
    if ($jaBatch.locale -ne 'ja' -or $jaBatch.cards.Count -ne 20 -or $enBatch.cards.Count -ne 20) { throw "Locale phase $($pair.ja) must contain exactly 20 paired records." }
    for ($i=0; $i -lt 20; $i++) { if ($jaBatch.cards[$i].id -ne $enBatch.cards[$i].id -or $jaBatch.cards[$i].koreanText -ne $enBatch.cards[$i].koreanText) { throw "English/Japanese card identity or Hangul target differs in phase $($pair.ja)." } }
    $allJa += @($jaBatch.cards); $allEn += @($enBatch.cards)
}
if ($allJa.Count -ne 80 -or @($allJa | ForEach-Object id | Sort-Object -Unique).Count -ne 80) { throw 'Japanese localization must contain 80 unique card records.' }
Write-Output 'Phase 31 Japanese localization validation passed: 80 paired cards and terminology glossary are complete.'
