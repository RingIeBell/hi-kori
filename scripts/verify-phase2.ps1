$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
$workflowPath = Join-Path $repoRoot '.github/workflows/android.yml'
if (-not (Test-Path -LiteralPath $workflowPath -PathType Leaf)) {
    throw 'Phase 2 contract failed: Android CI workflow is missing.'
}

$workflow = Get-Content -Raw $workflowPath
$wrapperIndexEntry = git -C $repoRoot ls-files --stage -- gradlew
if ($wrapperIndexEntry -notmatch '^100755\s') {
    throw 'Phase 2 contract failed: gradlew must be executable for Linux CI runners.'
}

$requiredJobs = @('build-test-lint', 'instrumented-tests')
foreach ($job in $requiredJobs) {
    if ($workflow -notmatch "(?m)^  ${job}:") {
        throw "Phase 2 contract failed: CI job '$job' is missing."
    }
}

$requiredPatterns = @(
    'pull_request:',
    'testDebugUnitTest',
    'lintDebug',
    'assembleDebug',
    'connectedDebugAndroidTest',
    'reactivecircus/android-emulator-runner@v2',
    'actions/upload-artifact@v7',
    'if: always()',
    'test-results',
    'lint-results'
)
foreach ($pattern in $requiredPatterns) {
    if ($workflow -notmatch [regex]::Escape($pattern)) {
        throw "Phase 2 contract failed: CI workflow is missing '$pattern'."
    }
}

if ($workflow -match '--continue|continue-on-error:\s*true') {
    throw 'Phase 2 contract failed: failed Gradle verification must fail the CI job.'
}

Write-Output 'Phase 2 CI contract passed.'
