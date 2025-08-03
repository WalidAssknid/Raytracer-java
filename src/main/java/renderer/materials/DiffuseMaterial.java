package renderer.materials;

import renderer.core.Intersection;
import renderer.core.Ray;
import renderer.utils.Color;
import renderer.utils.Vector3D;

/**
 * Diffuse material for matte surfaces.
 * Implements Lambertian reflection model for realistic matte surfaces.
 * 
 * @author 3D Renderer Team
 * @version 1.0
 */
public class DiffuseMaterial implements Material {
    private final Color diffuseColor;
    private final double ambientCoefficient;
    private final double diffuseCoefficient;
    private final double specularCoefficient;
    private final double shininess;
    private final double reflectivity;
    private final double transparency;
    private final double indexOfRefraction;
    private final String name;
    
    /**
     * Creates a diffuse material with default properties.
     * 
     * @param diffuseColor The diffuse color
     */
    public DiffuseMaterial(Color diffuseColor) {
        this(diffuseColor, 0.1, 0.8, 0.0, 1.0, 0.0, 0.0, 1.0, "Diffuse");
    }
    
    /**
     * Creates a diffuse material with custom properties.
     * 
     * @param diffuseColor The diffuse color
     * @param ambientCoefficient Ambient reflection coefficient
     * @param diffuseCoefficient Diffuse reflection coefficient
     * @param specularCoefficient Specular reflection coefficient
     * @param shininess Shininess exponent
     * @param reflectivity Reflectivity coefficient
     * @param transparency Transparency coefficient
     * @param indexOfRefraction Index of refraction
     * @param name Material name
     */
    public DiffuseMaterial(Color diffuseColor, double ambientCoefficient, double diffuseCoefficient,
                          double specularCoefficient, double shininess, double reflectivity,
                          double transparency, double indexOfRefraction, String name) {
        this.diffuseColor = diffuseColor;
        this.ambientCoefficient = Math.max(0, Math.min(1, ambientCoefficient));
        this.diffuseCoefficient = Math.max(0, Math.min(1, diffuseCoefficient));
        this.specularCoefficient = Math.max(0, Math.min(1, specularCoefficient));
        this.shininess = Math.max(1, shininess);
        this.reflectivity = Math.max(0, Math.min(1, reflectivity));
        this.transparency = Math.max(0, Math.min(1, transparency));
        this.indexOfRefraction = Math.max(1, indexOfRefraction);
        this.name = name;
    }
    
    @Override
    public Color getDiffuseColor(Intersection intersection) {
        return diffuseColor;
    }
    
    @Override
    public Color getAmbientColor(Intersection intersection) {
        return diffuseColor;
    }
    
    @Override
    public double getAmbientCoefficient() {
        return ambientCoefficient;
    }
    
    @Override
    public double getDiffuseCoefficient() {
        return diffuseCoefficient;
    }
    
    @Override
    public double getSpecularCoefficient() {
        return specularCoefficient;
    }
    
    @Override
    public double getShininess() {
        return shininess;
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
        
        // Calculate diffuse component (Lambertian reflection)
        double diffuseFactor = Math.max(0, normal.dot(lightDirection));
        Color diffuseComponent = diffuseColor.multiply(lightColor).multiply(diffuseFactor * diffuseCoefficient);
        
        // Calculate specular component (Blinn-Phong model)
        Color specularComponent = renderer.utils.Color.BLACK;
        if (specularCoefficient > 0) {
            Vector3D halfVector = viewDirection.add(lightDirection).normalize();
            double specularFactor = Math.pow(Math.max(0, normal.dot(halfVector)), shininess);
            specularComponent = lightColor.multiply(specularFactor * specularCoefficient);
        }
        
        return diffuseComponent.add(specularComponent);
    }
    
    @Override
    public Ray calculateReflection(Intersection intersection, Ray incidentRay) {
        if (reflectivity <= 0) {
            return null;
        }
        
        Vector3D normal = intersection.getNormal();
        Vector3D incidentDirection = incidentRay.getDirection();
        Vector3D reflectedDirection = incidentDirection.reflect(normal);
        
        // Add small offset to prevent self-intersection
        Vector3D reflectionPoint = intersection.getPoint().add(normal.multiply(1e-6));
        
        return new Ray(reflectionPoint, reflectedDirection);
    }
    
    @Override
    public Ray calculateRefraction(Intersection intersection, Ray incidentRay, double ior) {
        if (transparency <= 0) {
            return null;
        }
        
        Vector3D normal = intersection.getNormal();
        Vector3D incidentDirection = incidentRay.getDirection();
        Vector3D refractedDirection = incidentDirection.refract(normal, ior);
        
        if (refractedDirection.equals(Vector3D.ZERO)) {
            return null; // Total internal reflection
        }
        
        // Add small offset to prevent self-intersection
        Vector3D refractionPoint = intersection.getPoint().add(normal.multiply(-1e-6));
        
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
        return new DiffuseMaterial(diffuseColor, ambientCoefficient, diffuseCoefficient,
                                 specularCoefficient, shininess, reflectivity,
                                 transparency, indexOfRefraction, name);
    }
    
    @Override
    public String toString() {
        return String.format("DiffuseMaterial(name=%s, color=%s, kd=%.2f, ks=%.2f, shininess=%.1f)",
                           name, diffuseColor, diffuseCoefficient, specularCoefficient, shininess);
    }
} 