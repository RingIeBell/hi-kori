$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
$localeRoot = Join-Path $repoRoot 'app/src/main/assets/catalog/localization'
$reviewPath = Join-Path $repoRoot 'docs/phase-35-japanese-editorial-review.md'
$all = @()
foreach ($pair in @(@{ja=28; en=24},@{ja=29; en=25},@{ja=30; en=26},@{ja=31; en=27})) {
    $jaPath = Join-Path $localeRoot "ja/phase$($pair.ja).json"
    $enPath = Join-Path $localeRoot "en/phase$($pair.en).json"
    if (-not (Test-Path $jaPath) -or -not (Test-Path $enPath)) { throw 'A Japanese/English source batch is missing.' }
    $ja = Get-Content $jaPath -Raw -Encoding UTF8 | ConvertFrom-Json
    $en = Get-Content $enPath -Raw -Encoding UTF8 | ConvertFrom-Json
    if ($ja.locale -ne 'ja' -or $ja.cards.Count -ne 20 -or $en.cards.Count -ne 20) { throw 'Each paired locale batch must contain exactly 20 cards.' }
    for ($index=0; $index -lt 20; $index++) {
        $j = $ja.cards[$index]; $e = $en.cards[$index]
        if ($j.id -ne $e.id -or $j.koreanText -ne $e.koreanText) { throw "Japanese card identity/Hangul differs from English for $($j.id)." }
        if ([string]::IsNullOrWhiteSpace($j.label) -or [string]::IsNullOrWhiteSpace($j.context) -or $j.label.Length -gt 80 -or $j.context.Length -gt 220) { throw "Japanese copy is missing or too long for $($j.id)." }
        $all += $j
    }
}
if ($all.Count -ne 80 -or @($all | ForEach-Object id | Sort-Object -Unique).Count -ne 80) { throw 'Japanese editorial review requires all 80 unique cards.' }
if (@($all | ForEach-Object context | Sort-Object -Unique).Count -ne 80) { throw 'Japanese contexts must be unique across all four batches.' }
$glossary = Get-Content (Join-Path $localeRoot 'ja/glossary.json') -Raw -Encoding UTF8 | ConvertFrom-Json
if ($glossary.locale -ne 'ja' -or $glossary.terms.Count -lt 10 -or @($glossary.terms | ForEach-Object term | Sort-Object -Unique).Count -ne $glossary.terms.Count) { throw 'Japanese terminology glossary is incomplete or duplicated.' }
$checks = @(
    @{file='ja/phase28.json';id='extra-03'; field='label'; pattern='クパバル駅'},
    @{file='ja/phase29.json';id='extra-09'; field='label'; pattern='石南.*ソクナム|ソクナム.*石南'},
    @{file='ja/phase28.json';id='vocab-09'; field='context'; pattern='ソーセージ'},
    @{file='ja/phase30.json';id='extra-25'; field='context'; pattern='孔徳.*忠正路'}
)
foreach ($check in $checks) { $batch=Get-Content (Join-Path $localeRoot $check.file) -Raw -Encoding UTF8 | ConvertFrom-Json; $card=$batch.cards | Where-Object id -eq $check.id; if (-not $card -or $card.($check.field) -notmatch $check.pattern) { throw "Editorial correction is missing for $($check.id)." } }
if (-not (Test-Path -LiteralPath $reviewPath -PathType Leaf)) { throw 'Japanese editorial review record is missing.' }
$review = Get-Content -LiteralPath $reviewPath -Raw -Encoding UTF8
if ($review -notmatch '80/80' -or $review -notmatch 'Phase 28' -or $review -notmatch 'Phase 31') { throw 'Japanese editorial review record must document all four batches.' }
Write-Output 'Phase 35 Japanese editorial validation passed: 80 paired records, glossary, and editorial corrections.'
