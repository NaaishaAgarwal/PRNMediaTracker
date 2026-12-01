# Compile and run JUnit, including JavaFX integration tests, on Windows.
$TestArgs = $args
. "$PSScriptRoot/scripts/java-env.ps1"
& "$ProjectDir/build.ps1"
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
$JunitJar = $env:JUNIT_JAR
if (-not $JunitJar) {
    $Found = Get-ChildItem 'lib/junit-platform-console-standalone-*.jar' -ErrorAction SilentlyContinue |
        Sort-Object Name | Select-Object -Last 1
    if ($Found) { $JunitJar = $Found.FullName }
}
if (-not $JunitJar -or -not (Test-Path $JunitJar)) {
    throw 'Put a JUnit Platform Console Standalone jar in lib/, or set JUNIT_JAR to its path.'
}
New-Item -ItemType Directory -Force -Path 'build/test-classes' | Out-Null
$Tests = Get-ChildItem 'src/test/*.java' | ForEach-Object { $_.FullName }
& $JavacCmd --module-path $JavaFxLib --add-modules javafx.controls `
    -encoding UTF-8 -Xlint:all -cp "out;$JunitJar" -d build/test-classes @Tests
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& $JavaCmd --module-path $JavaFxLib --add-modules javafx.controls `
    --enable-native-access=javafx.graphics -jar $JunitJar execute `
    --class-path 'out;build/test-classes' --scan-class-path --fail-if-no-tests @TestArgs
exit $LASTEXITCODE
