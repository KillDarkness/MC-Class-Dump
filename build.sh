#!/bin/bash

echo "Compilando ClassDumper..."

mkdir -p build

javac -cp "libs/asm-9.9.1.jar" -d build src/*.java

if [ $? -eq 0 ]; then
    echo "Compilação concluída!"
    echo ""
    echo "Execute o script run.sh para gerar o dump"
else
    echo "Erro na compilação!"
    exit 1
fi
