package renderer.materials;

import renderer.core.Intersection;
import renderer.core.Ray;
import renderer.utils.Color;
import renderer.utils.Vector3D;

/**
 * Glass material for transparent surfaces.
 * Implements realistic glass with refraction, reflection, and Fresnel effects.
 * 
 * @author 3D Renderer Team
 * @version 1.0
 */
public class GlassMaterial implements Material {
    private final Color glassColor;
    private final double indexOfRefraction;
    private final double reflectivity;
    private final double transparency;
    private final double fresnelPower;
    private final String name;
    
    /**
     * Creates a clear glass material.
     */
    public GlassMaterial() {
        this(renderer.utils.Color.WHITE, 1.5, 0.1, 0.9, 5.0, "Glass");
    }
    
    /**
     * Creates a colored glass material.
     * 
     * @param glassColor The color tint of the glass
     */
    public GlassMaterial(Color glassColor) {
        this(glassColor, 1.5, 0.1, 0.9, 5.0, "ColoredGlass");
    }
    
    /**
     * Creates a glass material with custom properties.
     * 
     * @param glassColor The color tint of the glass
     * @param indexOfRefraction The index of refraction
     * @param reflectivity The reflectivity coefficient (0-1)
     * @param transparency The transparency coefficient (0-1)
     * @param fresnelPower The Fresnel power for realistic reflections
     * @param name Material name
     */
    public GlassMaterial(Color glassColor, double indexOfRefraction, double reflectivity,
                        double transparency, double fresnelPower, String name) {
        this.glassColor = glassColor;
        this.indexOfRefraction = Math.max(1.0, indexOfRefraction);
        this.reflectivity = Math.max(0, Math.min(1, reflectivity));
        this.transparency = Math.max(0, Math.min(1, transparency));
        this.fresnelPower = Math.max(1, fresnelPower);
        this.name = name;
    }
    
    @Override
    public Color getDiffuseColor(Intersection intersection) {
        return renderer.utils.Color.BLACK; // Glass doesn't have diffuse reflection
    }
    
    @Override
    public Color getAmbientColor(Intersection intersection) {
        return renderer.utils.Color.BLACK; // Glass doesn't have ambient reflection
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
        return transparency;
    }
    
    @Override
    public double getIndexOfRefraction() {
        return indexOfRefraction;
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
        
        // Calculate Fresnel effect for realistic glass reflections
        double fresnel = calculateFresnel(viewDirection, normal);
        
        // Glass reflects some light and transmits the rest
        Color reflectedColor = glassColor.multiply(lightColor).multiply(fresnel * reflectivity);
        Color transmittedColor = glassColor.multiply(lightColor).multiply((1 - fresnel) * transparency);
        
        return reflectedColor.add(transmittedColor);
    }
    
    /**
     * Calculates the Fresnel effect for realistic glass reflections.
     * 
     * @param viewDirection The view direction
     * @param normal The surface normal
     * @return Fresnel coefficient (0-1)
     */
    private double calculateFresnel(Vector3D viewDirection, Vector3D normal) {
        double cosTheta = Math.abs(viewDirection.dot(normal));
        
        // Schlick's approximation for Fresnel effect
        double f0 = Math.pow((indexOfRefraction - 1) / (indexOfRefraction + 1), 2);
        double fresnel = f0 + (1 - f0) * Math.pow(1 - cosTheta, fresnelPower);
        
        return Math.max(0.0, Math.min(1.0, fresnel));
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
        Vector3D normal = intersection.getNormal();
        Vector3D incidentDirection = incidentRay.getDirection();
        
        // Determine if we're entering or exiting the glass
        boolean entering = normal.dot(incidentDirection) < 0;
        Vector3D surfaceNormal = entering ? normal : normal.multiply(-1);
        double currentIOR = entering ? 1.0 : indexOfRefraction;
        double nextIOR = entering ? indexOfRefraction : 1.0;
        double iorRatio = currentIOR / nextIOR;
        
        // Calculate refracted direction
        Vector3D refractedDirection = incidentDirection.refract(surfaceNormal, iorRatio);
        
        if (refractedDirection.equals(Vector3D.ZERO)) {
            return null; // Total internal reflection
        }
        
        // Add small offset to prevent self-intersection
        Vector3D refractionPoint = intersection.getPoint().add(surfaceNormal.multiply(entering ? 1e-6 : -1e-6));
        
        return new Ray(refractionPoint, refractedDirection);
    }
    
    @Override
    public boolean isEmissive() {
        return false;
    }
    
    @Override
    public boolean isTransparent() {
        return transparency > 0;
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
        return new GlassMaterial(glassColor, indexOfRefraction, reflectivity,
                               transparency, fresnelPower, name);
    }
    
    @Override
    public String toString() {
        return String.format("GlassMaterial(name=%s, color=%s, ior=%.2f, reflectivity=%.2f, transparency=%.2f)",
                           name, glassColor, indexOfRefraction, reflectivity, transparency);
    }
} 