$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
$requiredFiles = @(
    'app/src/main/java/com/ringlebell/signkorean/designsystem/component/ResponsiveScreen.kt',
    'app/src/androidTest/java/com/ringlebell/signkorean/ResponsiveScreenTest.kt'
)
foreach ($path in $requiredFiles) {
    if (-not (Test-Path -LiteralPath (Join-Path $repoRoot $path) -PathType Leaf)) {
        throw "Phase 5 contract failed: required file '$path' is missing."
    }
}
$frame = Get-Content -Raw (Join-Path $repoRoot $requiredFiles[0])
$tests = Get-Content -Raw (Join-Path $repoRoot $requiredFiles[1])
if ($frame -notmatch 'verticalScroll' -or $frame -notmatch 'coerceAtMost\(640\.dp\)') { throw 'Phase 5 contract failed: frame must scroll and cap content width.' }
if ($tests -notmatch 'fontScale\s*=\s*2f' -or $tests -notmatch 'performScrollTo') { throw 'Phase 5 contract failed: compact/large-text reachability test is missing.' }
Write-Output 'Phase 5 responsive frame contract passed.'
