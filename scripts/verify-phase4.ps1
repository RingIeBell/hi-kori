$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
$requiredFiles = @(
    'app/src/main/java/com/ringlebell/signkorean/designsystem/SignKoreanTheme.kt',
    'app/src/main/java/com/ringlebell/signkorean/designsystem/SignKoreanTokens.kt',
    'app/src/main/java/com/ringlebell/signkorean/designsystem/component/FavoriteIconButton.kt',
    'app/src/main/java/com/ringlebell/signkorean/designsystem/component/SignKoreanScaffold.kt',
    'app/src/androidTest/java/com/ringlebell/signkorean/DesignSystemTest.kt'
)
foreach ($path in $requiredFiles) {
    if (-not (Test-Path -LiteralPath (Join-Path $repoRoot $path) -PathType Leaf)) {
        throw "Phase 4 contract failed: required file '$path' is missing."
    }
}

$tokens = Get-Content -Raw (Join-Path $repoRoot $requiredFiles[1])
$favoriteButton = Get-Content -Raw (Join-Path $repoRoot $requiredFiles[2])
$scaffold = Get-Content -Raw (Join-Path $repoRoot $requiredFiles[3])
$test = Get-Content -Raw (Join-Path $repoRoot $requiredFiles[4])
foreach ($color in @('16324f', '1e908f', 'cbe886', 'f6f7f8', 'ffffff', '1f2a37', '65727e', 'dde3e7')) {
    if ($tokens -notmatch [regex]::Escape($color)) { throw "Phase 4 contract failed: design color '$color' is missing." }
}
if ($favoriteButton -notmatch 'SignKoreanDimensions\.TouchTarget' -or $tokens -notmatch 'TouchTarget\s*=\s*48\.dp' -or $favoriteButton -notmatch 'contentDescription') { throw 'Phase 4 contract failed: favorite action needs an accessible 48dp touch target.' }
if ($scaffold -notmatch 'SnackbarHost' -or $scaffold -notmatch 'Scaffold') { throw 'Phase 4 contract failed: common scaffold and snackbar host are missing.' }
if ($test -notmatch 'assertWidthIsAtLeast' -or $test -notmatch '48\.dp') { throw 'Phase 4 contract failed: minimum action target size test is missing.' }

Write-Output 'Phase 4 design system contract passed.'
