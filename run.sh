#!/bin/bash

# Launcher script for Flappy Bird FX
# This script sets up JavaFX module path and runs the application

JAR_FILE="target/flappybird-1.0.0.jar"

if [ ! -f "$JAR_FILE" ]; then
    echo "Error: JAR file not found. Please run 'mvn clean package' first."
    exit 1
fi

# Get JavaFX modules from Maven local repository
JAVAFX_VERSION="21.0.1"
MAVEN_REPO="$HOME/.m2/repository"
JAVAFX_PATH="$MAVEN_REPO/org/openjfx"

# Check if JavaFX modules exist, if not, try to download them
if [ ! -d "$JAVAFX_PATH" ]; then
    echo "JavaFX modules not found. Downloading dependencies..."
    mvn dependency:resolve > /dev/null 2>&1
    if [ ! -d "$JAVAFX_PATH" ]; then
        echo "Error: Could not find JavaFX modules. Please run 'mvn dependency:resolve' manually."
        exit 1
    fi
fi

# Detect OS and architecture for native JavaFX libraries
OS="linux"
ARCH=$(uname -m)
if [ "$ARCH" = "x86_64" ]; then
    ARCH_SUFFIX=""
elif [ "$ARCH" = "aarch64" ]; then
    ARCH_SUFFIX="-aarch64"
else
    ARCH_SUFFIX=""
fi

# Build module path with platform-specific jars
MODULE_PATH="$JAVAFX_PATH/javafx-base/$JAVAFX_VERSION/javafx-base-$JAVAFX_VERSION.jar"
MODULE_PATH="$MODULE_PATH:$JAVAFX_PATH/javafx-controls/$JAVAFX_VERSION/javafx-controls-$JAVAFX_VERSION.jar"
MODULE_PATH="$MODULE_PATH:$JAVAFX_PATH/javafx-graphics/$JAVAFX_VERSION/javafx-graphics-$JAVAFX_VERSION.jar"
MODULE_PATH="$MODULE_PATH:$JAVAFX_PATH/javafx-media/$JAVAFX_VERSION/javafx-media-$JAVAFX_VERSION.jar"
MODULE_PATH="$MODULE_PATH:$JAVAFX_PATH/javafx-base/$JAVAFX_VERSION/javafx-base-$JAVAFX_VERSION-$OS$ARCH_SUFFIX.jar"
MODULE_PATH="$MODULE_PATH:$JAVAFX_PATH/javafx-controls/$JAVAFX_VERSION/javafx-controls-$JAVAFX_VERSION-$OS$ARCH_SUFFIX.jar"
MODULE_PATH="$MODULE_PATH:$JAVAFX_PATH/javafx-graphics/$JAVAFX_VERSION/javafx-graphics-$JAVAFX_VERSION-$OS$ARCH_SUFFIX.jar"
MODULE_PATH="$MODULE_PATH:$JAVAFX_PATH/javafx-media/$JAVAFX_VERSION/javafx-media-$JAVAFX_VERSION-$OS$ARCH_SUFFIX.jar"

# Run with module path
java --module-path "$JAVAFX_PATH" \
     --add-modules javafx.controls,javafx.graphics,javafx.media \
     -cp "$JAR_FILE" \
     com.flappybird.MainApp "$@"
