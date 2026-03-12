#!/bin/bash

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

java -cp "build:libs/asm-9.9.1.jar" dump.Main "$@"
