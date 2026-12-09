$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
$requiredFiles = @(
    'app/src/main/java/com/ringlebell/signkorean/SignKoreanApplication.kt',
    'app/src/main/java/com/ringlebell/signkorean/MainActivity.kt',
    'app/src/main/java/com/ringlebell/signkorean/app/SignKoreanApp.kt',
    'app/src/main/java/com/ringlebell/signkorean/feature/home/HomeViewModel.kt',
    'app/src/androidTest/java/com/ringlebell/signkorean/AppNavigationTest.kt'
)
foreach ($path in $requiredFiles) {
    if (-not (Test-Path -LiteralPath (Join-Path $repoRoot $path) -PathType Leaf)) {
        throw "Phase 3 contract failed: required file '$path' is missing."
    }
}

$manifest = Get-Content -Raw (Join-Path $repoRoot 'app/src/main/AndroidManifest.xml')
$application = Get-Content -Raw (Join-Path $repoRoot $requiredFiles[0])
$activity = Get-Content -Raw (Join-Path $repoRoot $requiredFiles[1])
$navigation = Get-Content -Raw (Join-Path $repoRoot $requiredFiles[2])
$viewModel = Get-Content -Raw (Join-Path $repoRoot $requiredFiles[3])
$smokeTest = Get-Content -Raw (Join-Path $repoRoot $requiredFiles[4])

if ($manifest -notmatch 'android:name="\.SignKoreanApplication"') { throw 'Phase 3 contract failed: manifest does not register the Hilt Application.' }
if ($application -notmatch '@HiltAndroidApp') { throw 'Phase 3 contract failed: application is missing @HiltAndroidApp.' }
if ($activity -notmatch '@AndroidEntryPoint') { throw 'Phase 3 contract failed: MainActivity is missing @AndroidEntryPoint.' }
if ($navigation -notmatch 'NavHost' -or $navigation -notmatch 'composable\("home"') { throw 'Phase 3 contract failed: home destination is missing from Navigation Compose.' }
if ($viewModel -notmatch '@HiltViewModel' -or $viewModel -notmatch '@Inject\s+constructor') { throw 'Phase 3 contract failed: HomeViewModel must use Hilt constructor injection.' }
if ($smokeTest -notmatch 'createAndroidComposeRule<MainActivity>' -or $smokeTest -notmatch 'assertIsDisplayed') { throw 'Phase 3 contract failed: Compose navigation smoke test is missing.' }

Write-Output 'Phase 3 architecture contract passed.'
