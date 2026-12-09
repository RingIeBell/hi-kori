$ErrorActionPreference = 'Stop'
$catalog = Join-Path $PSScriptRoot '..\app\src\main\assets\catalog'
$manifest = Get-Content -LiteralPath (Join-Path $catalog 'manifest.v1.json') -Raw -Encoding UTF8 | ConvertFrom-Json
$cards = @($manifest.cards | Sort-Object order)
$expectedCount = $cards.Count
if (($cards.order | Select-Object -Unique).Count -ne $expectedCount) { throw 'Card order values must be unique.' }
if (($cards.id | Select-Object -Unique).Count -ne $expectedCount) { throw 'Card IDs must be unique.' }
if ($manifest.packs.Count -ne 1 -or $manifest.packs[0].id -ne 'core' -or $manifest.packs[0].cardIds.Count -ne $expectedCount) { throw 'The free core pack must contain every card.' }
if (($manifest.packs[0].cardIds | Select-Object -Unique).Count -ne $expectedCount) { throw 'The core pack contains duplicate card IDs.' }
$orderedIds = @($cards | ForEach-Object id)
if (($manifest.packs[0].cardIds -join '|') -ne ($orderedIds -join '|')) { throw 'The core pack must preserve the full catalog order.' }

$translations = @{ en = @{}; ja = @{} }
foreach ($locale in @('en', 'ja')) {
    $phases = if ($locale -eq 'en') { @(24, 25, 26, 27, 67) } else { @(28, 29, 30, 31, 67) }
    foreach ($phase in $phases) {
        $batch = Get-Content -LiteralPath (Join-Path $catalog "localization\$locale\phase$phase.json") -Raw -Encoding UTF8 | ConvertFrom-Json
        foreach ($record in $batch.cards) {
            if ($translations[$locale].ContainsKey($record.id)) { throw "Duplicate $locale translation: $($record.id)" }
            $translations[$locale][$record.id] = $record
        }
    }
}
$imagesByTarget = @{}
foreach ($phase in @(18, 19, 20, 21, 22, 23)) {
    $batch = Get-Content -LiteralPath (Join-Path $catalog "phase$phase-images.json") -Raw -Encoding UTF8 | ConvertFrom-Json
    foreach ($record in $batch.images) { $imagesByTarget[$record.koreanTarget] = $record }
}
foreach ($card in $cards) {
    if (-not $card.meanings.en.label -or -not $card.meanings.en.context -or -not $card.meanings.ja.label -or -not $card.meanings.ja.context) { throw "Missing English/Japanese content for $($card.id)." }
    if (-not $card.romanizedPronunciation) { throw "Missing pronunciation text for $($card.id)." }
    if (-not (Test-Path -LiteralPath (Join-Path $catalog $card.image.reference) -PathType Leaf)) { throw "Missing offline image for $($card.id)." }
    foreach ($locale in @('en', 'ja')) {
        $translation = $translations[$locale][$card.id]
        if (-not $translation -or $translation.koreanText -ne $card.koreanText) { throw "Catalog/$locale localization target mismatch for $($card.id)." }
    }
    if ($card.id -like 'extra-*') {
        $image = $imagesByTarget[$card.koreanText]
        if (-not $image -or $image.reference -ne $card.image.reference) { throw "Image target mapping mismatch for $($card.id)." }
    }
}
$speechCount = 0
foreach ($phase in @(32, 33)) {
    $speech = Get-Content -LiteralPath (Join-Path $catalog "audio\pronunciation-phase$phase.json") -Raw -Encoding UTF8 | ConvertFrom-Json
    foreach ($record in $speech.cards) {
        $card = $cards | Where-Object { $_.id -eq $record.id } | Select-Object -First 1
        if (-not $card -or $card.koreanText -ne $record.koreanText -or $record.networkRequired -ne $false) { throw "Speech catalog does not align for $($record.id)." }
        $speechCount++
    }
}
if ($speechCount -ne 80) { throw "Expected 80 offline pronunciation records; found $speechCount." }
$generatedTargets = @{
    '호떡' = 'phase63-hotteok.png'; '홍대입구역' = 'phase63-hongdae-station.png'; '시장' = 'phase63-market.png'
    '핫도그' = 'phase63-hotdog.png'; '환전' = 'phase63-exchange.png'; '택시' = 'phase63-taxi.png'
    '카페' = 'phase63-cafe.png'; '삼겹살' = 'phase63-samgyeopsal.png'; '치킨' = 'phase63-chicken.png'; '한복' = 'phase63-hanbok.png'
}
foreach ($card in $cards | Where-Object { $generatedTargets.ContainsKey($_.koreanText) }) {
    $expectedImage = "images/$($generatedTargets[$card.koreanText])"
    if ($card.image.reference -ne $expectedImage) { throw "Phase 63 image mapping mismatch for $($card.koreanText)." }
    if ($card.source.rightsStatus -ne 'VERIFIED' -or $card.source.licenseId -ne 'User-owned generated output') { throw "Generated image rights metadata is incomplete for $($card.koreanText)." }
}
$unresolved = @($cards | Where-Object { $_.source.rightsStatus -eq 'REVIEW_REQUIRED' })
if ($unresolved.Count -ne 0) { throw "Expected no unresolved image rights; found $($unresolved.Count)." }
$referencedImageBytes = [long](($cards | ForEach-Object { (Get-Item -LiteralPath (Join-Path $catalog $_.image.reference)).Length } | Measure-Object -Sum).Sum)
if ($manifest.packs[0].sizeBytes -ne $referencedImageBytes) { throw "Core pack image size is stale: expected $referencedImageBytes bytes." }
Write-Output "Phase 38/63/67 content check passed: $expectedCount offline bilingual cards, regional/shared assignments, verified media, one free core pack, and aligned offline TTS metadata."
