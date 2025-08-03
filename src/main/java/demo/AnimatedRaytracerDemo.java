package demo;

import renderer.camera.Camera;
import renderer.core.Intersection;
import renderer.core.Ray;
import renderer.geometry.Shape;
import renderer.geometry.Sphere;
import renderer.lighting.Light;
import renderer.lighting.PointLight;
import renderer.materials.DiffuseMaterial;
import renderer.materials.GlassMaterial;
import renderer.materials.MirrorMaterial;
import renderer.utils.Color;
import renderer.utils.Vector3D;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Animated raytracer demo with camera movement and object animation.
 * Generates multiple frames and saves them for video creation.
 * 
 * @author 3D Renderer Team
 * @version 1.0
 */
public class AnimatedRaytracerDemo {
    private static final int WIDTH = 400;
    private static final int HEIGHT = 300;
    private static final int SAMPLES_PER_PIXEL = 8;
    private static final int MAX_DEPTH = 4;
    private static final int TOTAL_FRAMES = 60;
    private static final double FPS = 30.0;
    
    private List<Shape> shapes;
    private List<Light> lights;
    private Camera camera;
    
    public AnimatedRaytracerDemo() {
        setupScene();
    }
    
    /**
     * Sets up the scene with objects, materials, and lighting.
     */
    private void setupScene() {
        shapes = new ArrayList<>();
        lights = new ArrayList<>();
        
        // Create materials
        DiffuseMaterial redMaterial = new DiffuseMaterial(renderer.utils.Color.RED);
        DiffuseMaterial greenMaterial = new DiffuseMaterial(renderer.utils.Color.GREEN);
        DiffuseMaterial blueMaterial = new DiffuseMaterial(renderer.utils.Color.BLUE);
        MirrorMaterial mirrorMaterial = new MirrorMaterial(renderer.utils.Color.WHITE);
        GlassMaterial glassMaterial = new GlassMaterial(renderer.utils.Color.CYAN);
        DiffuseMaterial purpleMaterial = new DiffuseMaterial(new renderer.utils.Color(0.5, 0.0, 0.5));
        
        // Create spheres
        shapes.add(new Sphere(new Vector3D(-2, 0, -5), 1.0, redMaterial));
        shapes.add(new Sphere(new Vector3D(0, 0, -5), 1.0, greenMaterial));
        shapes.add(new Sphere(new Vector3D(2, 0, -5), 1.0, blueMaterial));
        shapes.add(new Sphere(new Vector3D(-1, 2, -3), 0.5, mirrorMaterial));
        shapes.add(new Sphere(new Vector3D(1, 2, -3), 0.5, glassMaterial));
        shapes.add(new Sphere(new Vector3D(0, -1, -4), 0.8, purpleMaterial));
        
        // Create lights
        lights.add(new PointLight(new Vector3D(5, 5, 5), renderer.utils.Color.WHITE, 1.0));
        lights.add(new PointLight(new Vector3D(-5, 3, 0), renderer.utils.Color.YELLOW, 0.5));
        
        // Create camera
        camera = new Camera(new Vector3D(0, 0, 5), new Vector3D(0, 0, -5), 60);
    }
    
    /**
     * Updates the animation for a given frame.
     * 
     * @param frame The current frame number
     */
    private void updateAnimation(int frame) {
        double time = (double) frame / TOTAL_FRAMES;
        double angle = time * 2 * Math.PI;
        
        // Animate camera position (circular motion)
        double cameraRadius = 8.0;
        double cameraHeight = 2.0;
        Vector3D cameraPos = new Vector3D(
            cameraRadius * Math.cos(angle),
            cameraHeight * Math.sin(angle * 2),
            cameraRadius * Math.sin(angle) + 5
        );
        
        // Update camera
        camera.setPosition(cameraPos);
        camera.setTarget(new Vector3D(0, 0, -5));
        
        // Animate objects
        if (shapes.size() >= 6) {
            // Animate purple sphere (bouncing motion)
            Sphere purpleSphere = (Sphere) shapes.get(5);
            double bounceHeight = 0.5 * Math.abs(Math.sin(angle * 4));
            Vector3D newPos = new Vector3D(0, -1 + bounceHeight, -4);
            purpleSphere.setPosition(newPos);
            
            // Animate mirror sphere (rotation)
            Sphere mirrorSphere = (Sphere) shapes.get(3);
            double mirrorRadius = 2.0;
            Vector3D mirrorPos = new Vector3D(
                mirrorRadius * Math.cos(angle * 1.5),
                2 + 0.5 * Math.sin(angle * 3),
                -3 + mirrorRadius * Math.sin(angle * 1.5)
            );
            mirrorSphere.setPosition(mirrorPos);
            
            // Animate glass sphere (spiral motion)
            Sphere glassSphere = (Sphere) shapes.get(4);
            double spiralRadius = 1.5;
            double spiralHeight = 2.0;
            Vector3D glassPos = new Vector3D(
                spiralRadius * Math.cos(angle * 2),
                spiralHeight + 0.3 * Math.sin(angle * 6),
                -3 + spiralRadius * Math.sin(angle * 2)
            );
            glassSphere.setPosition(glassPos);
        }
        
        // Animate lights
        if (lights.size() >= 2) {
            PointLight light1 = (PointLight) lights.get(0);
            PointLight light2 = (PointLight) lights.get(1);
            
            // Animate first light (circular motion)
            double light1Radius = 6.0;
            Vector3D light1Pos = new Vector3D(
                light1Radius * Math.cos(angle * 0.8),
                5 + 2 * Math.sin(angle * 1.2),
                light1Radius * Math.sin(angle * 0.8)
            );
            light1.setPosition(light1Pos);
            
            // Animate second light (figure-8 motion)
            double light2Radius = 4.0;
            Vector3D light2Pos = new Vector3D(
                light2Radius * Math.cos(angle * 1.5),
                3 + 1.5 * Math.sin(angle * 2),
                -2 + light2Radius * Math.sin(angle * 3)
            );
            light2.setPosition(light2Pos);
        }
    }
    
    /**
     * Renders a single frame.
     * 
     * @param frame The frame number
     * @return The rendered image
     */
    public BufferedImage renderFrame(int frame) {
        updateAnimation(frame);
        
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        
        // Render each pixel
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                renderer.utils.Color pixelColor = renderer.utils.Color.BLACK;
                
                // Multi-sample anti-aliasing
                for (int sample = 0; sample < SAMPLES_PER_PIXEL; sample++) {
                    double jitterX = (Math.random() - 0.5) * 0.5;
                    double jitterY = (Math.random() - 0.5) * 0.5;
                    
                    Ray ray = camera.getRayForPixelWithJitter(x, y, WIDTH, HEIGHT, jitterX, jitterY);
                    renderer.utils.Color sampleColor = traceRay(ray, 0);
                    pixelColor = pixelColor.add(sampleColor);
                }
                
                // Average the samples
                pixelColor = pixelColor.divide(SAMPLES_PER_PIXEL);
                
                // Apply gamma correction
                pixelColor = pixelColor.gammaCorrect(2.2);
                
                // Convert to RGB and set pixel
                int rgb = pixelColor.toRGB();
                image.setRGB(x, y, rgb);
            }
        }
        
        return image;
    }
    
    /**
     * Traces a ray through the scene.
     * 
     * @param ray The ray to trace
     * @param depth The current recursion depth
     * @return The color at the ray intersection
     */
    private renderer.utils.Color traceRay(Ray ray, int depth) {
        if (depth >= MAX_DEPTH) {
            return renderer.utils.Color.BLACK;
        }
        
        // Find the closest intersection
        Intersection closestIntersection = null;
        double closestDistance = Double.POSITIVE_INFINITY;
        
        for (Shape shape : shapes) {
            Intersection intersection = shape.intersect(ray);
            if (intersection != null && intersection.isValid() && 
                intersection.getDistance() < closestDistance) {
                closestIntersection = intersection;
                closestDistance = intersection.getDistance();
            }
        }
        
        if (closestIntersection == null) {
            return getSkyColor(ray);
        }
        
        // Calculate lighting
        renderer.utils.Color color = calculateLighting(closestIntersection, ray, depth);
        
        return color;
    }
    
    /**
     * Calculates lighting at an intersection point.
     * 
     * @param intersection The intersection point
     * @param ray The incident ray
     * @param depth The current recursion depth
     * @return The lit color
     */
    private renderer.utils.Color calculateLighting(Intersection intersection, Ray ray, int depth) {
        renderer.utils.Color ambient = intersection.getMaterial().getAmbientColor(intersection)
                           .multiply(intersection.getMaterial().getAmbientCoefficient());
        
        renderer.utils.Color diffuse = renderer.utils.Color.BLACK;
        renderer.utils.Color specular = renderer.utils.Color.BLACK;
        
        // Calculate lighting from each light source
        for (Light light : lights) {
            if (!light.isVisible(intersection.getPoint())) {
                continue;
            }
            
            Light.Illumination illumination = light.calculateIllumination(intersection);
            Vector3D lightDirection = illumination.getDirection();
            renderer.utils.Color lightColor = illumination.getColor();
            double lightIntensity = illumination.getIntensity();
            
            // Check for shadows
            if (light.castsShadows() && isInShadow(intersection.getPoint(), lightDirection, illumination.getDistance())) {
                continue;
            }
            
            // Calculate diffuse component
            double diffuseFactor = Math.max(0, intersection.getNormal().dot(lightDirection));
            renderer.utils.Color diffuseComponent = intersection.getMaterial().getDiffuseColor(intersection)
                                                  .multiply(lightColor)
                                                  .multiply(diffuseFactor * intersection.getMaterial().getDiffuseCoefficient());
            diffuse = diffuse.add(diffuseComponent);
            
            // Calculate specular component (Blinn-Phong)
            Vector3D viewDirection = ray.getDirection().multiply(-1);
            Vector3D halfVector = viewDirection.add(lightDirection).normalize();
            double specularFactor = Math.pow(Math.max(0, intersection.getNormal().dot(halfVector)), 
                                           intersection.getMaterial().getShininess());
            renderer.utils.Color specularComponent = lightColor.multiply(specularFactor * intersection.getMaterial().getSpecularCoefficient());
            specular = specular.add(specularComponent);
        }
        
        renderer.utils.Color directLighting = ambient.add(diffuse).add(specular);
        
        // Handle reflections and refractions
        renderer.utils.Color indirectLighting = renderer.utils.Color.BLACK;
        
        // Reflection
        if (intersection.getMaterial().isReflective()) {
            Ray reflectedRay = intersection.getMaterial().calculateReflection(intersection, ray);
            if (reflectedRay != null) {
                renderer.utils.Color reflectionColor = traceRay(reflectedRay, depth + 1);
                indirectLighting = indirectLighting.add(reflectionColor.multiply(intersection.getMaterial().getReflectivity()));
            }
        }
        
        // Refraction
        if (intersection.getMaterial().isTransparent()) {
            Ray refractedRay = intersection.getMaterial().calculateRefraction(intersection, ray, 
                                                                           intersection.getMaterial().getIndexOfRefraction());
            if (refractedRay != null) {
                renderer.utils.Color refractionColor = traceRay(refractedRay, depth + 1);
                indirectLighting = indirectLighting.add(refractionColor.multiply(intersection.getMaterial().getTransparency()));
            }
        }
        
        return directLighting.add(indirectLighting);
    }
    
    /**
     * Checks if a point is in shadow from a light source.
     * 
     * @param point The point to check
     * @param lightDirection The direction to the light
     * @param lightDistance The distance to the light
     * @return true if the point is in shadow
     */
    private boolean isInShadow(Vector3D point, Vector3D lightDirection, double lightDistance) {
        Vector3D shadowRayOrigin = point.add(lightDirection.multiply(1e-6));
        Ray shadowRay = new Ray(shadowRayOrigin, lightDirection);
        
        for (Shape shape : shapes) {
            Intersection intersection = shape.intersect(shadowRay, 0.001, lightDistance);
            if (intersection != null && intersection.isValid()) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Gets the sky color for rays that don't hit any objects.
     * 
     * @param ray The ray that missed all objects
     * @return The sky color
     */
    private renderer.utils.Color getSkyColor(Ray ray) {
        // Animated sky gradient
        double t = 0.5 * (ray.getDirection().y + 1.0);
        renderer.utils.Color skyTop = new renderer.utils.Color(0.2, 0.4, 0.8);    // Dark blue
        renderer.utils.Color skyBottom = new renderer.utils.Color(0.8, 0.9, 1.0);  // Light blue
        return skyTop.lerp(skyBottom, t);
    }
    
    /**
     * Saves the rendered image to a file.
     * 
     * @param image The image to save
     * @param filename The output filename
     */
    public void saveImage(BufferedImage image, String filename) {
        try {
            File outputFile = new File(filename);
            ImageIO.write(image, "PNG", outputFile);
        } catch (IOException e) {
            System.err.println("Error saving image: " + e.getMessage());
        }
    }
    
    /**
     * Renders the complete animation sequence.
     */
    public void renderAnimation() {
        System.out.println("=== 3D Renderer Animated Demo ===");
        System.out.println();
        System.out.println("Rendering animation...");
        System.out.println("Resolution: " + WIDTH + "x" + HEIGHT);
        System.out.println("Samples per pixel: " + SAMPLES_PER_PIXEL);
        System.out.println("Max depth: " + MAX_DEPTH);
        System.out.println("Total frames: " + TOTAL_FRAMES);
        System.out.println("FPS: " + FPS);
        System.out.println("Objects: " + shapes.size());
        System.out.println("Lights: " + lights.size());
        System.out.println();
        
        long startTime = System.currentTimeMillis();
        
        // Create output directory
        File outputDir = new File("output/animation_frames");
        outputDir.mkdirs();
        
        // Render each frame
        for (int frame = 0; frame < TOTAL_FRAMES; frame++) {
            System.out.printf("Rendering frame %d/%d (%.1f%%)\n", frame + 1, TOTAL_FRAMES, 
                            (double) (frame + 1) / TOTAL_FRAMES * 100);
            
            BufferedImage image = renderFrame(frame);
            String filename = String.format("output/animation_frames/frame_%04d.png", frame);
            saveImage(image, filename);
        }
        
        long endTime = System.currentTimeMillis();
        double renderTime = (endTime - startTime) / 1000.0;
        
        System.out.println();
        System.out.printf("Animation rendering complete! Time: %.2f seconds\n", renderTime);
        System.out.println("Frames saved in: output/animation_frames/");
        System.out.println();
        System.out.println("To create video, run:");
        System.out.println("ffmpeg -framerate " + FPS + " -i output/animation_frames/frame_%04d.png -c:v libx264 -pix_fmt yuv420p output/animated_raytracer.mp4");
    }
    
    /**
     * Main method to run the animated demo.
     * 
     * @param args Command line arguments (unused)
     */
    public static void main(String[] args) {
        AnimatedRaytracerDemo demo = new AnimatedRaytracerDemo();
        demo.renderAnimation();
    }
} 