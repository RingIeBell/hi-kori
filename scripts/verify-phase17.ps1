$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
$manifestPath = Join-Path $repoRoot 'app/src/main/assets/catalog/manifest.v1.json'
$auditPath = Join-Path $repoRoot 'docs/phase-17-image-audit.md'
$manifest = Get-Content -Raw -LiteralPath $manifestPath | ConvertFrom-Json
$audit = Get-Content -Raw -LiteralPath $auditPath
$catalogRoot = Join-Path $repoRoot 'app/src/main/assets/catalog'
$expectedIds = @('vocab-01','life-1','vocab-03','vocab-04','vocab-05','vocab-06','vocab-07','vocab-08','vocab-09','vocab-10','shop-2','vocab-12','vocab-13','vocab-14','vocab-15','vocab-16','vocab-17')
if ($manifest.cards.Count -ne 17) { throw "Phase 17 contract failed: expected 17 existing cards, found $($manifest.cards.Count)." }
if (($manifest.cards.id | Sort-Object -Unique).Count -ne $expectedIds.Count) { throw 'Phase 17 contract failed: catalog card IDs are missing or duplicated.' }
Add-Type -AssemblyName System.Drawing
foreach ($card in $manifest.cards) {
    if ($card.id -notin $expectedIds) { throw "Phase 17 contract failed: unexpected migrated card '$($card.id)'." }
    $imagePath = Join-Path $catalogRoot $card.image.reference
    if (-not (Test-Path -LiteralPath $imagePath -PathType Leaf)) { throw "Phase 17 contract failed: image '$($card.image.reference)' is missing." }
    $image = [Drawing.Image]::FromFile($imagePath)
    try {
        if ($image.Width -lt 300 -or $image.Height -lt 200) { throw "Phase 17 contract failed: image '$($card.image.reference)' is too small ($($image.Width)x$($image.Height))." }
    } finally { $image.Dispose() }
    $focal = $card.image.focalPoint
    if ($focal.Count -ne 2 -or $focal[0] -lt 0 -or $focal[0] -gt 1 -or $focal[1] -lt 0 -or $focal[1] -gt 1) { throw "Phase 17 contract failed: invalid focal point for '$($card.id)'." }
    if ([string]::IsNullOrWhiteSpace($card.image.altText)) { throw "Phase 17 contract failed: alt text for '$($card.id)' is blank." }
    if ($audit -notmatch [regex]::Escape($card.id)) { throw "Phase 17 contract failed: audit entry for '$($card.id)' is missing." }
}
if (($manifest.cards | Where-Object { $_.source.rightsStatus -eq 'REVIEW_REQUIRED' }).Count -ne 11) { throw 'Phase 17 contract failed: rights review count changed; update the audit.' }
Write-Output 'Phase 17 existing image audit contract passed (17/17 images present and cataloged).'
