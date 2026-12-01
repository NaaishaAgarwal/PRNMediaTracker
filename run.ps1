# Compile and open the JavaFX application on Windows; pass --empty for no samples.
$RunArgs = $args
. "$PSScriptRoot/scripts/java-env.ps1"
& "$ProjectDir/build.ps1"
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& $JavaCmd --module-path $JavaFxLib --add-modules javafx.controls `
    --enable-native-access=javafx.graphics -cp out mediaTracker.Main @RunArgs
exit $LASTEXITCODE
