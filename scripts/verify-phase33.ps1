$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
$catalog = Join-Path $repoRoot 'app/src/main/assets/catalog'
$contentPath = Join-Path $catalog 'audio/pronunciation-phase33.json'
if (-not (Test-Path -LiteralPath $contentPath -PathType Leaf)) { throw 'Phase 33 offline pronunciation manifest is missing.' }
$content = Get-Content -LiteralPath $contentPath -Raw -Encoding UTF8 | ConvertFrom-Json
if ($content.phase -ne 33 -or $content.locale -ne 'ko-KR' -or $content.provider -ne 'android-offline-tts' -or $content.networkRequired -ne $false -or $content.cards.Count -ne 40) { throw 'Phase 33 must define 40 Korean phrases for offline Android TTS.' }
if ($content.fallback.networkRequired -ne $false -or $content.fallback.behavior -ne 'graceful-unavailable' -or [string]::IsNullOrWhiteSpace($content.fallback.message.en) -or [string]::IsNullOrWhiteSpace($content.fallback.message.ja)) { throw 'Offline voice fallback must be network-free and have English/Japanese guidance.' }
$expectedCards = @()
foreach ($phase in 26..27) { $batch = Get-Content (Join-Path $catalog "localization/en/phase$phase.json") -Raw -Encoding UTF8 | ConvertFrom-Json; $expectedCards += @($batch.cards) }
if ($expectedCards.Count -ne 40) { throw 'English source cards for pronunciation batch B are incomplete.' }
for ($index = 0; $index -lt 40; $index++) {
    $entry = $content.cards[$index]
    if ($entry.id -ne $expectedCards[$index].id -or $entry.koreanText -ne $expectedCards[$index].koreanText) { throw "Pronunciation text/order does not match the learning catalog at item $($index + 41)." }
    if ($entry.order -ne ($index + 41) -or $entry.speechLocale -ne 'ko-KR' -or $entry.provider -ne 'android-offline-tts' -or $entry.networkRequired -ne $false) { throw "Offline speech settings are invalid for $($entry.id)." }
}
$first = Get-Content (Join-Path $catalog 'audio/pronunciation-phase32.json') -Raw -Encoding UTF8 | ConvertFrom-Json
$all = @($first.cards) + @($content.cards)
if ($all.Count -ne 80 -or @($all | ForEach-Object id | Sort-Object -Unique).Count -ne 80) { throw 'The pronunciation catalog must define all 80 cards exactly once.' }
Write-Output 'Phase 33 offline pronunciation validation passed: 80 ordered Korean phrases and localized no-voice fallback are complete.'
