$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
$base = Join-Path $repoRoot 'app/src/main/assets/catalog/localization/en'
$all = @()
foreach ($phase in 24..27) {
    $path = Join-Path $base "phase$phase.json"
    if (-not (Test-Path -LiteralPath $path -PathType Leaf)) { throw "English localization Phase $phase is missing." }
    $batch = Get-Content -LiteralPath $path -Raw -Encoding UTF8 | ConvertFrom-Json
    if ($batch.locale -ne 'en' -or $batch.cards.Count -ne 20) { throw "English Phase $phase must contain exactly 20 cards." }
    $all += @($batch.cards)
}
if ($all.Count -ne 80 -or @($all | ForEach-Object id | Sort-Object -Unique).Count -ne 80) { throw 'English editorial review requires 80 unique cards.' }
$contexts = @()
foreach ($card in $all) {
    if ([string]::IsNullOrWhiteSpace($card.koreanText) -or [string]::IsNullOrWhiteSpace($card.label) -or [string]::IsNullOrWhiteSpace($card.context)) { throw "Required English content is blank for $($card.id)." }
    if ($card.label.Length -gt 80 -or $card.context.Length -gt 220) { throw "English copy exceeds the length limit for $($card.id)." }
    if ($card.label -match 'Univ\.' -or $card.context -match '^(This is |This word is |Means )') { throw "Non-standard abbreviation or glossary-style literal phrasing remains for $($card.id)." }
    if ($card.context -match '\b(always|never|must)\b' -and $card.id -notin @('vocab-10')) { throw "Potentially overconfident instruction needs editorial review for $($card.id)." }
    $contexts += $card.context.Trim().ToLowerInvariant()
}
if (@($contexts | Sort-Object -Unique).Count -ne 80) { throw 'English contexts must be unique across all four batches.' }
$glossary = Get-Content (Join-Path $base 'glossary.json') -Raw -Encoding UTF8 | ConvertFrom-Json
if ($glossary.locale -ne 'en' -or $glossary.terms.Count -lt 9) { throw 'English editorial glossary is incomplete.' }
Write-Output 'Phase 34 English editorial validation passed: 80 complete, distinct, concise records and glossary.'
