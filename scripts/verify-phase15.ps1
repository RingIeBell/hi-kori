$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
$reducer = Join-Path $repoRoot 'app/src/main/java/com/ringlebell/signkorean/domain/LearningReducer.kt'
$test = Join-Path $repoRoot 'app/src/test/java/com/ringlebell/signkorean/domain/LearningReducerTest.kt'
foreach ($path in @($reducer, $test)) {
    if (-not (Test-Path -LiteralPath $path -PathType Leaf)) { throw "Phase 15 contract failed: required artifact '$path' is missing." }
}
$testText = Get-Content -Raw $test
foreach ($case in @('knownAnswerAdvancesWithoutOpeningGuide', 'notSureRevealsGuideForSameCardAndDoesNotAdvanceUntilNext', 'duplicateAnswerWhileGuideIsOpenIsIgnored', 'lastCardMovesToCompleteAndFurtherActionsAreIgnored')) {
    if ($testText -notmatch [regex]::Escape($case)) { throw "Phase 15 contract failed: reducer test '$case' is missing." }
}
Write-Output 'Phase 15 learning reducer contract passed.'
