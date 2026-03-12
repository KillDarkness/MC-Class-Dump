# Minecraft Class Dumper

Extracts all classes from Minecraft client JAR files with detailed information including fields, methods, and modifiers.

## Quick Start

```bash
# Show help
./run.sh

# Dump specific version
./run.sh 1.8.9

# Dump all available versions
./run.sh all
```

## Adding Versions

Place Minecraft JAR files in `versions/{version}/{version}.jar` and run:

```bash
./run.sh {version}
```

## Output

Dump files are saved in `dumps/dump_class_{version}.txt` containing:
- Class name, package, and modifiers
- Superclass and implemented interfaces  
- All fields with type and descriptors
- All methods with parameters and return types

## Requirements

- Java 8 or higher
- ASM library (included in `libs/`)
