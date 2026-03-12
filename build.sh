#!/bin/bash

# Colors
RED='\033[0;31m'
YELLOW='\033[0;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

log_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

log_info "Compiling ClassDumper..."

mkdir -p build

javac -cp "libs/asm-9.9.1.jar" -d build src/*.java

if [ $? -eq 0 ]; then
    log_info "Compilation successful!"
    log_info "Run ./run.sh to generate dump"
else
    log_error "Compilation failed!"
    exit 1
fi
