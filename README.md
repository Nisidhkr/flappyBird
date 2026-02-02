# Flappy Bird FX

A JavaFX implementation of the classic Flappy Bird game.

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

## Building

```bash
mvn clean package
```

## Running

### Option 1: Using Maven JavaFX Plugin (Recommended)

```bash
mvn javafx:run
```

### Option 2: Using the Launcher Script

**Linux/WSL:**
```bash
./run.sh
```

**Windows:**
```cmd
run.bat
```

### Option 3: Running the JAR directly

**Note:** JavaFX requires module-path setup. Use one of the methods above for best results.

If you must run the JAR directly, you'll need to set up the JavaFX module path:

```bash
java --module-path $HOME/.m2/repository/org/openjfx \
     --add-modules javafx.controls,javafx.graphics,javafx.media \
     -jar target/flappybird-1.0.0.jar
```

## Game Controls

- **Click** or **Press any key** to make the bird flap
- Avoid the pipes
- Try to get the highest score!

## Features

- Multiple difficulty levels
- Score tracking
- Leaderboard (requires database setup)
- Smooth gameplay with physics engine
