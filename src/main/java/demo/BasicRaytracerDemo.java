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
 * Basic raytracer demo demonstrating core functionality.
 * Renders a scene with multiple spheres, different materials, and lighting.
 * 
 * @author 3D Renderer Team
 * @version 1.0
 */
public class BasicRaytracerDemo {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int SAMPLES_PER_PIXEL = 4;
    private static final int MAX_DEPTH = 6;
    
    private List<Shape> shapes;
    private List<Light> lights;
    private Camera camera;
    
    public BasicRaytracerDemo() {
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
        
        // Create spheres
        shapes.add(new Sphere(new Vector3D(-2, 0, -5), 1.0, redMaterial));
        shapes.add(new Sphere(new Vector3D(0, 0, -5), 1.0, greenMaterial));
        shapes.add(new Sphere(new Vector3D(2, 0, -5), 1.0, blueMaterial));
        shapes.add(new Sphere(new Vector3D(-1, 2, -3), 0.5, mirrorMaterial));
        shapes.add(new Sphere(new Vector3D(1, 2, -3), 0.5, glassMaterial));
        
        // Create lights
        lights.add(new PointLight(new Vector3D(5, 5, 5), renderer.utils.Color.WHITE, 1.0));
        lights.add(new PointLight(new Vector3D(-5, 3, 0), renderer.utils.Color.YELLOW, 0.5));
        
        // Create camera
        camera = new Camera(new Vector3D(0, 0, 5), new Vector3D(0, 0, -5), 60);
    }
    
    /**
     * Renders the scene to a BufferedImage.
     * 
     * @return The rendered image
     */
    public BufferedImage render() {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        
        System.out.println("Rendering scene...");
        System.out.println("Resolution: " + WIDTH + "x" + HEIGHT);
        System.out.println("Samples per pixel: " + SAMPLES_PER_PIXEL);
        System.out.println("Max depth: " + MAX_DEPTH);
        System.out.println("Objects: " + shapes.size());
        System.out.println("Lights: " + lights.size());
        
        long startTime = System.currentTimeMillis();
        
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
            
            // Progress indicator
            if (y % 50 == 0) {
                double progress = (double) y / HEIGHT * 100;
                System.out.printf("Progress: %.1f%%\n", progress);
            }
        }
        
        long endTime = System.currentTimeMillis();
        double renderTime = (endTime - startTime) / 1000.0;
        System.out.printf("Rendering complete! Time: %.2f seconds\n", renderTime);
        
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
        Color color = calculateLighting(closestIntersection, ray, depth);
        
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
        Vector3D shadowRayOrigin = point.add(lightDirection.multiply(1e-6)); // Small offset to prevent self-intersection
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
        // Simple gradient sky
        double t = 0.5 * (ray.getDirection().y + 1.0);
        renderer.utils.Color skyTop = new renderer.utils.Color(0.5, 0.7, 1.0);    // Light blue
        renderer.utils.Color skyBottom = new renderer.utils.Color(1.0, 1.0, 1.0);  // White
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
            System.out.println("Image saved: " + outputFile.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Error saving image: " + e.getMessage());
        }
    }
    
    /**
     * Main method to run the demo.
     * 
     * @param args Command line arguments (unused)
     */
    public static void main(String[] args) {
        System.out.println("=== 3D Renderer Basic Raytracer Demo ===");
        System.out.println();
        
        BasicRaytracerDemo demo = new BasicRaytracerDemo();
        BufferedImage image = demo.render();
        
        // Save the image
        demo.saveImage(image, "output/basic_raytracer_demo.png");
        
        System.out.println();
        System.out.println("Demo complete! Check the output directory for the rendered image.");
    }
} 