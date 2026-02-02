@echo off
REM Launcher script for Flappy Bird FX (Windows)
REM This script sets up JavaFX module path and runs the application

set JAR_FILE=target\flappybird-1.0.0.jar

if not exist "%JAR_FILE%" (
    echo Error: JAR file not found. Please run 'mvn clean package' first.
    exit /b 1
)

REM Get JavaFX modules from Maven local repository
set JAVAFX_VERSION=21.0.1
set MAVEN_REPO=%USERPROFILE%\.m2\repository
set JAVAFX_PATH=%MAVEN_REPO%\org\openjfx

REM Check if JavaFX modules exist
if not exist "%JAVAFX_PATH%" (
    echo Error: JavaFX modules not found. Please run 'mvn dependency:resolve' first.
    exit /b 1
)

REM Run with module path
java --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.graphics,javafx.media -cp "%JAR_FILE%" com.flappybird.MainApp
