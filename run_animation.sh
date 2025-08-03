#!/bin/bash

# Animated 3D Renderer Demo Script
# Runs the animated demo and creates a video

echo "=== 3D Renderer Animated Demo ==="
echo

# Compile the project
echo "Compiling project..."
find src/main/java -name "*.java" -print | xargs javac -d build -cp .

if [ $? -eq 0 ]; then
    echo "Compilation successful!"
    echo
    
    # Run the animated demo
    echo "Running Animated Raytracer Demo..."
    echo
    java -cp build demo.AnimatedRaytracerDemo
    
    if [ $? -eq 0 ]; then
        echo
        echo "Animation frames generated successfully!"
        echo
        
        # Check if ffmpeg is available
        if command -v ffmpeg &> /dev/null; then
            echo "Creating video from frames..."
            ffmpeg -framerate 30.0 -i output/animation_frames/frame_%04d.png -c:v libx264 -pix_fmt yuv420p output/animated_raytracer.mp4
            
            if [ $? -eq 0 ]; then
                echo
                echo "Video created successfully: output/animated_raytracer.mp4"
                echo "Video details:"
                ls -lh output/animated_raytracer.mp4
            else
                echo "Error creating video with ffmpeg"
            fi
        else
            echo "ffmpeg not found. To create video manually, run:"
            echo "ffmpeg -framerate 30.0 -i output/animation_frames/frame_%04d.png -c:v libx264 -pix_fmt yuv420p output/animated_raytracer.mp4"
        fi
    else
        echo "Animated demo failed to run."
        exit 1
    fi
else
    echo "Compilation failed!"
    exit 1
fi

echo
echo "Animation script completed." 