# Minecraft Class Dumper

A tool for extracting all classes from Minecraft client JAR files with detailed bytecode information.

## Features

- Extracts all classes from any Minecraft client JAR
- Dumps complete class information:
  - Class name, package, and access modifiers
  - Superclass and implemented interfaces
  - All fields with type, descriptor, and modifiers
  - All methods with parameters, return type, and modifiers
- Supports multiple Minecraft versions
- Outputs organized text files for easy analysis

## Usage

```bash
# Show help
./run.sh

# Dump a specific version
./run.sh <version>

# Dump all available versions
./run.sh all
```

## Adding New Versions

1. Create a folder in `versions/` named after the version
2. Place the JAR file inside with the same name (e.g., `versions/1.20.4/1.20.4.jar`)
3. Run `./run.sh <version>` or `./run.sh all`

## Output

Dump files are generated in the `dumps/` directory as `dump_class_<version>.txt`.

Each class entry includes:
- Full class metadata (name, package, modifiers)
- Complete field list with descriptors
- Complete method list with parameter types and return types

## Requirements

- Java 8 or higher
- ASM library (included)
