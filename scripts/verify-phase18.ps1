$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
$manifestPath = Join-Path $repoRoot 'app/src/main/assets/catalog/phase18-images.json'
$imageRoot = Join-Path $repoRoot 'app/src/main/assets/catalog/images'

if (-not (Test-Path -LiteralPath $manifestPath)) {
    throw 'Phase 18 image manifest is missing.'
}

$manifest = Get-Content -LiteralPath $manifestPath -Raw -Encoding UTF8 | ConvertFrom-Json
if ($manifest.phase -ne 18 -or $manifest.images.Count -ne 11) {
    throw "Expected exactly 11 Phase 18 images, found $($manifest.images.Count)."
}

$ids = @($manifest.images | ForEach-Object id)
if (($ids | Sort-Object -Unique).Count -ne 11) {
    throw 'Phase 18 image IDs must be unique.'
}

foreach ($image in $manifest.images) {
    if ([string]::IsNullOrWhiteSpace($image.koreanTarget) -or
        [string]::IsNullOrWhiteSpace($image.altText.en) -or
        [string]::IsNullOrWhiteSpace($image.altText.ja) -or
        [string]::IsNullOrWhiteSpace($image.creator) -or
        [string]::IsNullOrWhiteSpace($image.sourceUrl) -or
        [string]::IsNullOrWhiteSpace($image.licenseId) -or
        [string]::IsNullOrWhiteSpace($image.licenseUrl) -or
        [string]::IsNullOrWhiteSpace($image.changes)) {
        throw "Required image metadata is missing for $($image.id)."
    }
    if ($image.sourceUrl -notmatch '^https://commons\.wikimedia\.org/wiki/File:' -or
        $image.licenseUrl -notmatch '^https://creativecommons\.org/') {
        throw "Invalid source or license URL for $($image.id)."
    }
    if ($image.licenseId -notin @('CC BY-SA 4.0', 'CC BY-SA 3.0', 'CC0 1.0', 'CC BY 2.5')) {
        throw "Unreviewed license type for $($image.id): $($image.licenseId)"
    }
    if ($image.rightsStatus -ne 'VERIFIED') {
        throw "Image rights are not verified for $($image.id)."
    }
    if ($image.reference -notmatch '^images/[A-Za-z0-9._/-]+\.jpg$') {
        throw "Invalid image reference for $($image.id): $($image.reference)"
    }
    $path = Join-Path $imageRoot ($image.reference.Substring('images/'.Length))
    if (-not (Test-Path -LiteralPath $path)) {
        throw "Image file is missing for $($image.id): $path"
    }
    if ($image.focalPoint.Count -ne 2 -or $image.focalPoint[0] -lt 0 -or $image.focalPoint[0] -gt 1 -or $image.focalPoint[1] -lt 0 -or $image.focalPoint[1] -gt 1) {
        throw "Invalid focal point for $($image.id)."
    }
}

$python = Join-Path $env:LOCALAPPDATA 'Programs\Python\Python313\python.exe'
if (-not (Test-Path -LiteralPath $python)) {
    $python = 'C:\Users\kimbk\.cache\codex-runtimes\codex-primary-runtime\dependencies\python\python.exe'
}
if (-not (Test-Path -LiteralPath $python)) {
    throw 'Python runtime with Pillow is required to decode Phase 18 images.'
}
$paths = @($manifest.images | ForEach-Object { Join-Path $imageRoot ($_.reference.Substring('images/'.Length)) })
& $python -c "from PIL import Image; import sys; exec('for p in sys.argv[1:]:\n im=Image.open(p)\n assert min(im.size) >= 600, (p, im.size)\n im.verify()')" @paths
if ($LASTEXITCODE -ne 0) {
    throw 'One or more Phase 18 images cannot be decoded.'
}

Write-Output 'Phase 18 image batch validation passed: 11 image files, bilingual alt text, and complete attribution metadata.'
