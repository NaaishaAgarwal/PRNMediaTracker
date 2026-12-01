# Compile Java and prepare the resources and portable IDE SDK link on Windows.
. "$PSScriptRoot/scripts/java-env.ps1"
New-Item -ItemType Directory -Force -Path 'out/resources', 'build' | Out-Null
$Sources = Get-ChildItem -Path 'src/interfaces/*.java', 'src/model/*.java',
    'src/structures/*.java', 'src/service/*.java', 'src/gui/*.java',
    'src/mediaTracker/*.java' | ForEach-Object { $_.FullName }
& $JavacCmd --module-path $JavaFxLib --add-modules javafx.controls `
    -encoding UTF-8 -Xlint:all -d out @Sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
Copy-Item 'src/resources/styles.css' 'out/resources/styles.css'
$SdkLink = Join-Path $ProjectDir 'build/javafx'
$Existing = Get-Item $SdkLink -Force -ErrorAction SilentlyContinue
if ($Existing) {
    if (-not ($Existing.Attributes -band [IO.FileAttributes]::ReparsePoint)) {
        throw 'build/javafx must be a generated SDK link, not a regular directory.'
    }
    # Directory.Delete removes the junction itself, leaving the SDK intact.
    [IO.Directory]::Delete($SdkLink)
}
New-Item -ItemType Junction -Path $SdkLink -Target $JavaFxLib | Out-Null
Write-Output 'Build complete.'
