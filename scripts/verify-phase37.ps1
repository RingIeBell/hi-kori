$ErrorActionPreference = 'Stop'
$catalog = Join-Path $PSScriptRoot '..\app\src\main\assets\catalog'
$expected = @(
    '신림','애오개','연신내','선유도','용답','태릉입구','길음','디지털미디어시티','독바위','강변',
    '서울','구로','세류','매봉','면목','녹천','시청','종로5가','상봉','석계','안암',
    '장한평','동대문역사문화공원','광명사거리','동묘앞','금호','화랑대','상수','미아사거리','마포','거여','광나루',
    '신답','둔촌동','수유','을지로입구','응암','구로디지털단지','혜화','종각'
)
$records = @()
foreach ($phase in @(20, 21, 22, 23)) {
    $batch = Get-Content -LiteralPath (Join-Path $catalog "phase$phase-images.json") -Raw -Encoding UTF8 | ConvertFrom-Json
    $records += @($batch.images)
}
$records = @($records | Select-Object -Skip 1)
if ($records.Count -ne 40) { throw "Expected 40 image records for cards 41–80; found $($records.Count)." }

for ($i = 0; $i -lt 40; $i++) {
    $record = $records[$i]
    if ($record.koreanTarget -ne $expected[$i]) { throw "Card $($i + 41) target mismatch: expected $($expected[$i]), found $($record.koreanTarget)." }
    if (-not (Test-Path -LiteralPath (Join-Path $catalog $record.reference) -PathType Leaf)) { throw "Missing image for card $($i + 41): $($record.reference)" }
    if ($record.rightsStatus -ne 'VERIFIED' -or $record.licenseId -ne 'CC BY-SA 4.0' -or -not $record.licenseUrl -or -not $record.creator -or $record.sourceUrl -notmatch '^https://commons\.wikimedia\.org/wiki/File:') { throw "Incomplete or unverified attribution for card $($i + 41)." }
    if ($record.focalPoint.Count -ne 2 -or $record.focalPoint[0] -lt 0 -or $record.focalPoint[0] -gt 1 -or $record.focalPoint[1] -lt 0 -or $record.focalPoint[1] -gt 1) { throw "Invalid focal point for card $($i + 41)." }
}
$report = Get-Content -LiteralPath (Join-Path $PSScriptRoot '..\docs\phase-37-image-qa-cards-41-80.md') -Raw -Encoding UTF8
if (-not $report.Contains('Phase 41')) { throw 'Phase 37 report must track rendered crop verification.' }
Write-Output 'Phase 37 content QA passed: 40 ordered targets, image files, focal points, and CC BY-SA attribution verified.'
