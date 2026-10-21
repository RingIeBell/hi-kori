$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
$catalog = Join-Path $repoRoot 'app/src/main/assets/catalog'
$contentPath = Join-Path $catalog 'audio/pronunciation-phase32.json'
if (-not (Test-Path -LiteralPath $contentPath -PathType Leaf)) { throw 'Phase 32 offline pronunciation manifest is missing.' }
$content = Get-Content -LiteralPath $contentPath -Raw -Encoding UTF8 | ConvertFrom-Json
if ($content.phase -ne 32 -or $content.locale -ne 'ko-KR' -or $content.provider -ne 'android-offline-tts' -or $content.networkRequired -ne $false -or $content.cards.Count -ne 40) { throw 'Phase 32 must define 40 Korean phrases for offline Android TTS.' }
$expectedCards = @()
foreach ($phase in 24..25) { $batch = Get-Content (Join-Path $catalog "localization/en/phase$phase.json") -Raw -Encoding UTF8 | ConvertFrom-Json; $expectedCards += @($batch.cards) }
if ($expectedCards.Count -ne 40) { throw 'English source cards for pronunciation batch A are incomplete.' }
$ids = @($content.cards | ForEach-Object id)
if (@($ids | Sort-Object -Unique).Count -ne 40) { throw 'Audio card IDs must be unique.' }
for ($index = 0; $index -lt 40; $index++) {
    $entry = $content.cards[$index]
    if ($entry.id -ne $expectedCards[$index].id -or $entry.koreanText -ne $expectedCards[$index].koreanText) { throw "Pronunciation text/order does not match the learning catalog at item $($index + 1)." }
    if ($entry.order -ne ($index + 1) -or $entry.speechLocale -ne 'ko-KR' -or $entry.provider -ne 'android-offline-tts' -or $entry.networkRequired -ne $false) { throw "Offline speech settings are invalid for $($entry.id)." }
    if ([string]::IsNullOrWhiteSpace($entry.koreanText) -or $entry.koreanText -notmatch '[가-힣]') { throw "Korean Hangul text is missing for $($entry.id)." }
}
Write-Output 'Phase 32 offline pronunciation validation passed: 40 ordered Korean phrases with network-free TTS configuration.'
