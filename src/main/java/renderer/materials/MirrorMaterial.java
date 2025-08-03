package renderer.materials;

import renderer.core.Intersection;
import renderer.core.Ray;
import renderer.utils.Color;
import renderer.utils.Vector3D;

/**
 * Mirror material for highly reflective surfaces.
 * Implements perfect mirror reflection with optional color tinting.
 * 
 * @author 3D Renderer Team
 * @version 1.0
 */
public class MirrorMaterial implements Material {
    private final Color mirrorColor;
    private final double reflectivity;
    private final double fresnelPower;
    private final String name;
    
    /**
     * Creates a perfect mirror material.
     */
    public MirrorMaterial() {
        this(renderer.utils.Color.WHITE, 1.0, 5.0, "Mirror");
    }
    
    /**
     * Creates a colored mirror material.
     * 
     * @param mirrorColor The color tint of the mirror
     */
    public MirrorMaterial(Color mirrorColor) {
        this(mirrorColor, 1.0, 5.0, "ColoredMirror");
    }
    
    /**
     * Creates a mirror material with custom properties.
     * 
     * @param mirrorColor The color tint of the mirror
     * @param reflectivity The reflectivity coefficient (0-1)
     * @param fresnelPower The Fresnel power for realistic reflections
     * @param name Material name
     */
    public MirrorMaterial(Color mirrorColor, double reflectivity, double fresnelPower, String name) {
        this.mirrorColor = mirrorColor;
        this.reflectivity = Math.max(0, Math.min(1, reflectivity));
        this.fresnelPower = Math.max(1, fresnelPower);
        this.name = name;
    }
    
    @Override
    public Color getDiffuseColor(Intersection intersection) {
        return renderer.utils.Color.BLACK; // Mirrors don't have diffuse reflection
    }
    
    @Override
    public Color getAmbientColor(Intersection intersection) {
        return renderer.utils.Color.BLACK; // Mirrors don't have ambient reflection
    }
    
    @Override
    public double getAmbientCoefficient() {
        return 0.0;
    }
    
    @Override
    public double getDiffuseCoefficient() {
        return 0.0;
    }
    
    @Override
    public double getSpecularCoefficient() {
        return 1.0;
    }
    
    @Override
    public double getShininess() {
        return 1000.0; // Very shiny
    }
    
    @Override
    public double getReflectivity() {
        return reflectivity;
    }
    
    @Override
    public double getTransparency() {
        return 0.0;
    }
    
    @Override
    public double getIndexOfRefraction() {
        return 1.0;
    }
    
    @Override
    public Color getEmissionColor(Intersection intersection) {
        return renderer.utils.Color.BLACK;
    }
    
    @Override
    public double getEmissionIntensity(Intersection intersection) {
        return 0.0;
    }
    
    @Override
    public Color calculateBRDF(Intersection intersection, Vector3D viewDirection, 
                              Vector3D lightDirection, Color lightColor) {
        Vector3D normal = intersection.getNormal();
        
        // Calculate Fresnel effect for realistic mirror reflections
        double fresnel = calculateFresnel(viewDirection, normal);
        
        // Perfect mirror reflection - all light is reflected
        return mirrorColor.multiply(lightColor).multiply(fresnel * reflectivity);
    }
    
    /**
     * Calculates the Fresnel effect for realistic mirror reflections.
     * 
     * @param viewDirection The view direction
     * @param normal The surface normal
     * @return Fresnel coefficient (0-1)
     */
    private double calculateFresnel(Vector3D viewDirection, Vector3D normal) {
        double cosTheta = Math.abs(viewDirection.dot(normal));
        double fresnel = Math.pow(1 - cosTheta, fresnelPower);
        return Math.max(0.1, Math.min(1.0, fresnel)); // Clamp to reasonable range
    }
    
    @Override
    public Ray calculateReflection(Intersection intersection, Ray incidentRay) {
        Vector3D normal = intersection.getNormal();
        Vector3D incidentDirection = incidentRay.getDirection();
        Vector3D reflectedDirection = incidentDirection.reflect(normal);
        
        // Add small offset to prevent self-intersection
        Vector3D reflectionPoint = intersection.getPoint().add(normal.multiply(1e-6));
        
        return new Ray(reflectionPoint, reflectedDirection);
    }
    
    @Override
    public Ray calculateRefraction(Intersection intersection, Ray incidentRay, double ior) {
        // Mirrors don't refract light
        return null;
    }
    
    @Override
    public boolean isEmissive() {
        return false;
    }
    
    @Override
    public boolean isTransparent() {
        return false;
    }
    
    @Override
    public boolean isReflective() {
        return reflectivity > 0;
    }
    
    @Override
    public String getName() {
        return name;
    }
    
    @Override
    public Material copy() {
        return new MirrorMaterial(mirrorColor, reflectivity, fresnelPower, name);
    }
    
    @Override
    public String toString() {
        return String.format("MirrorMaterial(name=%s, color=%s, reflectivity=%.2f, fresnel=%.1f)",
                           name, mirrorColor, reflectivity, fresnelPower);
    }
} 