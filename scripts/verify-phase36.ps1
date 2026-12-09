$ErrorActionPreference = 'Stop'

$catalog = Join-Path $PSScriptRoot '..\app\src\main\assets\catalog'
$manifestPath = Join-Path $catalog 'manifest.v1.json'
$manifest = Get-Content -LiteralPath $manifestPath -Raw -Encoding UTF8 | ConvertFrom-Json
$cards = @($manifest.cards)
$entries = [System.Collections.Generic.List[object]]::new()
foreach ($card in $manifest.cards) { $entries.Add([pscustomobject]@{ word = $card.koreanText; image = $card.image.reference }) }
foreach ($phase in @(18, 19, 20)) {
    $batch = Get-Content -LiteralPath (Join-Path $catalog "phase$phase-images.json") -Raw -Encoding UTF8 | ConvertFrom-Json
    foreach ($image in $batch.images) { $entries.Add([pscustomobject]@{ word = $image.koreanTarget; image = $image.reference }) }
}

if ($entries.Count -lt 40) { throw "Expected at least 40 image records; found $($entries.Count)." }
foreach ($entry in $entries | Select-Object -First 40) {
    $relative = [string]$entry.image
    $path = Join-Path $catalog $relative
    if (-not (Test-Path -LiteralPath $path -PathType Leaf)) { throw "Missing image for $($entry.word): $relative" }
}

$myeongdong = $cards | Where-Object { $_.koreanText -eq '명동역' } | Select-Object -First 1
if ($myeongdong.image.reference -ne 'images/myeongdong-station-entrance.jpg') { throw 'Myeongdong card does not use the reviewed entrance photo.' }
if ($myeongdong.source.creator -ne 'LERK' -or $myeongdong.source.licenseId -ne 'CC BY-SA 4.0' -or $myeongdong.source.rightsStatus -ne 'VERIFIED') { throw 'Myeongdong replacement attribution or license metadata is incomplete.' }
if ($myeongdong.source.sourceUrl -notmatch 'Seoul-metro-424-Myeongdong-station-entrance-02-20181124-082650') { throw 'Myeongdong source URL does not identify the reviewed Commons image.' }

$report = Get-Content -LiteralPath (Join-Path $PSScriptRoot '..\docs\phase-36-image-qa-cards-01-40.md') -Raw -Encoding UTF8
foreach ($word in @('광화문역', '성수역', '핫도그', '출구', 'Phase 41')) {
    if (-not $report.Contains($word)) { throw "Phase 36 report does not track expected follow-up: $word" }
}

Write-Output 'Phase 36 content QA passed: first 40 image references resolve; Myeongdong attribution is verified; remaining visual issues are tracked.'
