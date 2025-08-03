#!/bin/bash

# 3D Renderer Build Script
# Compiles and runs the 3D renderer project

echo "=== 3D Renderer Build Script ==="
echo

# Create necessary directories
echo "Creating directories..."
mkdir -p build
mkdir -p output

# Clean previous build
echo "Cleaning previous build..."
rm -rf build/*

# Compile all Java files
echo "Compiling Java files..."
find src/main/java -name "*.java" -print | xargs javac -d build -cp .

if [ $? -eq 0 ]; then
    echo "Compilation successful!"
    echo
    
    # Run the basic demo
    echo "Running Basic Raytracer Demo..."
    echo
    java -cp build demo.BasicRaytracerDemo
    
    if [ $? -eq 0 ]; then
        echo
        echo "Demo completed successfully!"
        echo "Check the output directory for rendered images."
    else
        echo
        echo "Demo failed to run."
        exit 1
    fi
else
    echo "Compilation failed!"
    exit 1
fi

echo
echo "Build script completed." 