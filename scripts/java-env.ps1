# Shared SDK and JDK discovery for the Windows scripts. Dot-source this file.
$ErrorActionPreference = 'Stop'
$ProjectDir = Split-Path $PSScriptRoot -Parent
Set-Location $ProjectDir
$JavaCmd = 'java'
$JavacCmd = 'javac'
if ($env:JAVA_HOME) {
    $JavaCmd = Join-Path $env:JAVA_HOME 'bin/java.exe'
    $JavacCmd = Join-Path $env:JAVA_HOME 'bin/javac.exe'
}
if (-not (Get-Command $JavaCmd -ErrorAction SilentlyContinue) -or
    -not (Get-Command $JavacCmd -ErrorAction SilentlyContinue)) {
    throw 'Install a JDK compatible with your JavaFX SDK, then check JAVA_HOME and PATH.'
}
$JavaFxLib = $null
if ($env:JAVAFX_HOME) {
    $JavaFxLib = Join-Path $env:JAVAFX_HOME 'lib'
    if (Test-Path (Join-Path $env:JAVAFX_HOME 'javafx.controls.jar')) {
        $JavaFxLib = $env:JAVAFX_HOME
    }
} else {
    $Locations = @($ProjectDir, (Join-Path $HOME 'JavaLibraries'))
    foreach ($Location in $Locations) {
        foreach ($Sdk in Get-ChildItem $Location -Directory -Filter 'javafx-sdk*' -ErrorAction SilentlyContinue) {
            $Candidate = Join-Path $Sdk.FullName 'lib'
            if (Test-Path (Join-Path $Candidate 'javafx.controls.jar')) {
                $JavaFxLib = $Candidate
            }
        }
    }
}
if (-not $JavaFxLib -or -not (Test-Path (Join-Path $JavaFxLib 'javafx.controls.jar'))) {
    throw 'JavaFX SDK not found. Set $env:JAVAFX_HOME to your extracted SDK folder.'
}
$JavaFxLib = (Resolve-Path $JavaFxLib).Path
$env:JAVAFX_HOME = $JavaFxLib
