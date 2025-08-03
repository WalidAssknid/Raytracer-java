package renderer.materials;

import renderer.core.Intersection;
import renderer.core.Ray;
import renderer.utils.Color;
import renderer.utils.Vector3D;

/**
 * Interface for all materials in the renderer.
 * Defines the contract for material properties and shading calculations.
 * 
 * @author 3D Renderer Team
 * @version 1.0
 */
public interface Material {
    
    /**
     * Calculates the diffuse color at a given intersection point.
     * 
     * @param intersection The intersection information
     * @return The diffuse color
     */
    Color getDiffuseColor(Intersection intersection);
    
    /**
     * Calculates the ambient color at a given intersection point.
     * 
     * @param intersection The intersection information
     * @return The ambient color
     */
    Color getAmbientColor(Intersection intersection);
    
    /**
     * Gets the ambient coefficient (how much ambient light the material reflects).
     * 
     * @return Ambient coefficient (0-1)
     */
    double getAmbientCoefficient();
    
    /**
     * Gets the diffuse coefficient (how much diffuse light the material reflects).
     * 
     * @return Diffuse coefficient (0-1)
     */
    double getDiffuseCoefficient();
    
    /**
     * Gets the specular coefficient (how much specular light the material reflects).
     * 
     * @return Specular coefficient (0-1)
     */
    double getSpecularCoefficient();
    
    /**
     * Gets the shininess exponent for specular highlights.
     * 
     * @return Shininess exponent (typically 1-1000)
     */
    double getShininess();
    
    /**
     * Gets the reflectivity coefficient (how much light the material reflects).
     * 
     * @return Reflectivity coefficient (0-1)
     */
    double getReflectivity();
    
    /**
     * Gets the transparency coefficient (how much light passes through).
     * 
     * @return Transparency coefficient (0-1)
     */
    double getTransparency();
    
    /**
     * Gets the index of refraction for transparent materials.
     * 
     * @return Index of refraction (typically 1.0-2.5)
     */
    double getIndexOfRefraction();
    
    /**
     * Calculates the emission color (for light-emitting materials).
     * 
     * @param intersection The intersection information
     * @return The emission color (usually black for non-emitting materials)
     */
    Color getEmissionColor(Intersection intersection);
    
    /**
     * Calculates the emission intensity (for light-emitting materials).
     * 
     * @param intersection The intersection information
     * @return The emission intensity (usually 0 for non-emitting materials)
     */
    double getEmissionIntensity(Intersection intersection);
    
    /**
     * Calculates the BRDF (Bidirectional Reflectance Distribution Function).
     * This is the core shading function that determines how light is reflected.
     * 
     * @param intersection The intersection information
     * @param viewDirection The direction from surface to camera
     * @param lightDirection The direction from surface to light
     * @param lightColor The color of the incoming light
     * @return The reflected light color
     */
    Color calculateBRDF(Intersection intersection, Vector3D viewDirection, 
                       Vector3D lightDirection, Color lightColor);
    
    /**
     * Calculates the reflected ray direction for mirror reflections.
     * 
     * @param intersection The intersection information
     * @param incidentRay The incident ray
     * @return The reflected ray, or null if no reflection
     */
    Ray calculateReflection(Intersection intersection, Ray incidentRay);
    
    /**
     * Calculates the refracted ray direction for transparent materials.
     * 
     * @param intersection The intersection information
     * @param incidentRay The incident ray
     * @param ior The index of refraction ratio
     * @return The refracted ray, or null if total internal reflection
     */
    Ray calculateRefraction(Intersection intersection, Ray incidentRay, double ior);
    
    /**
     * Checks if this material is emissive (light-emitting).
     * 
     * @return true if the material emits light
     */
    boolean isEmissive();
    
    /**
     * Checks if this material is transparent.
     * 
     * @return true if the material is transparent
     */
    boolean isTransparent();
    
    /**
     * Checks if this material is reflective.
     * 
     * @return true if the material reflects light
     */
    boolean isReflective();
    
    /**
     * Gets the material name for identification.
     * 
     * @return The material name
     */
    String getName();
    
    /**
     * Creates a copy of this material.
     * 
     * @return A new instance with the same properties
     */
    Material copy();
} 