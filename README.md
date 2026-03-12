# Minecraft Class Dumper

A tool for extracting and dumping all classes from Minecraft client JAR files with detailed information including fields, methods, and modifiers.

## Features

- Extracts all classes from Minecraft client JARs
- Includes detailed information for each class:
  - Full class name and package
  - Access modifiers (public, private, static, final, abstract)
  - Superclass and implemented interfaces
  - All fields with type, descriptor, and modifiers
  - All methods with return type, parameters, descriptor, and modifiers
- Supports multiple Minecraft versions
- Outputs to organized text files in the `dumps/` directory

## Usage

### Run without arguments (shows help)
```bash
./run.sh
```

### Dump a specific version
```bash
./run.sh 1.8.9
./run.sh 1.21.11
```

### Dump all available versions
```bash
./run.sh all
```

## Project Structure

```
dump_client/
├── build/              # Compiled classes (generated)
├── dumps/              # Output dump files
│   ├── dump_class_1.8.9.txt
│   └── dump_class_1.21.11.txt
├── libs/
│   └── asm-9.9.1.jar   # ASM bytecode analysis library
├── versions/
│   ├── 1.8.9/
│   │   ├── 1.8.9.jar
│   │   └── 1.8.9.json
│   └── 1.21.11/
│       ├── 1.21.11.jar
│       └── 1.21.11.json
├── src/
│   ├── ClassDumper.java
│   └── Main.java
├── build.sh
└── run.sh
```

## Adding New Versions

1. Place the Minecraft JAR and JSON files in `versions/{version}/`
2. Name them as `{version}.jar` and `{version}.json`
3. Run `./run.sh {version}` or `./run.sh all`

Example:
```bash
mkdir -p versions/1.20.4
cp /path/to/1.20.4.jar versions/1.20.4/
cp /path/to/1.20.4.json versions/1.20.4/
./run.sh 1.20.4
```

## Output Format

Each dump file contains:
```
################################################################################
# CLASSE 1 / 1612
################################################################################

NOME COMPLETO: net.minecraft.client.Minecraft
NOME SIMPLES: Minecraft
PACOTE: net.minecraft.client
MODIFICADORES: public final
TIPO: CLASS
SUPERCLASSE: java.lang.Object

--------------------------------------------------------------------------------
CAMPOS (30):
--------------------------------------------------------------------------------
  public static final Minecraft minecraft;
    Descriptor: Lnet/minecraft/client/Minecraft;
    [STATIC]
    [FINAL]

--------------------------------------------------------------------------------
MÉTODOS (150):
--------------------------------------------------------------------------------
  public static Minecraft getMinecraft();
    Descriptor: ()Lnet/minecraft/client/Minecraft;
    [STATIC]
    Parâmetros: (nenhum)
```

## Building Manually

```bash
# Compile
./build.sh

# Run
./run.sh 1.8.9
```

## Dependencies

- [ASM 9.9.1](https://asm.ow2.io/) - Bytecode analysis and manipulation library

## License

This tool is for educational purposes only.
