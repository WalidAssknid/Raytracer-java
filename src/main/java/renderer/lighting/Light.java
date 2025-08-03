package renderer.lighting;

import renderer.core.Intersection;
import renderer.utils.Color;
import renderer.utils.Vector3D;

/**
 * Interface for all light sources in the renderer.
 * Defines the contract for light calculations and illumination.
 * 
 * @author 3D Renderer Team
 * @version 1.0
 */
public interface Light {
    
    /**
     * Gets the position of the light source.
     * 
     * @return The light position
     */
    Vector3D getPosition();
    
    /**
     * Gets the color of the light.
     * 
     * @return The light color
     */
    Color getColor();
    
    /**
     * Gets the intensity of the light.
     * 
     * @return The light intensity
     */
    double getIntensity();
    
    /**
     * Calculates the direction from a point to the light source.
     * 
     * @param point The point to calculate direction from
     * @return The direction vector (normalized)
     */
    Vector3D getDirection(Vector3D point);
    
    /**
     * Calculates the distance from a point to the light source.
     * 
     * @param point The point to calculate distance from
     * @return The distance to the light
     */
    double getDistance(Vector3D point);
    
    /**
     * Calculates the attenuation factor based on distance.
     * 
     * @param distance The distance to the light
     * @return The attenuation factor (0-1)
     */
    double getAttenuation(double distance);
    
    /**
     * Calculates the illumination at a given intersection point.
     * 
     * @param intersection The intersection point
     * @return The illumination color and intensity
     */
    Illumination calculateIllumination(Intersection intersection);
    
    /**
     * Checks if the light is visible from a given point.
     * 
     * @param point The point to check visibility from
     * @return true if the light is visible
     */
    boolean isVisible(Vector3D point);
    
    /**
     * Gets the light type.
     * 
     * @return The light type
     */
    LightType getType();
    
    /**
     * Gets the name of the light.
     * 
     * @return The light name
     */
    String getName();
    
    /**
     * Sets the name of the light.
     * 
     * @param name The new name
     */
    void setName(String name);
    
    /**
     * Creates a copy of this light.
     * 
     * @return A new instance with the same properties
     */
    Light copy();
    
    /**
     * Checks if this light casts shadows.
     * 
     * @return true if the light casts shadows
     */
    boolean castsShadows();
    
    /**
     * Sets whether this light casts shadows.
     * 
     * @param castsShadows Whether to cast shadows
     */
    void setCastsShadows(boolean castsShadows);
    
    /**
     * Gets the shadow softness factor.
     * 
     * @return The shadow softness (0 = hard shadows, 1 = soft shadows)
     */
    double getShadowSoftness();
    
    /**
     * Sets the shadow softness factor.
     * 
     * @param softness The shadow softness (0-1)
     */
    void setShadowSoftness(double softness);
    
    /**
     * Gets the number of shadow samples for soft shadows.
     * 
     * @return The number of shadow samples
     */
    int getShadowSamples();
    
    /**
     * Sets the number of shadow samples for soft shadows.
     * 
     * @param samples The number of shadow samples
     */
    void setShadowSamples(int samples);
    
    /**
     * Enumeration of light types.
     */
    enum LightType {
        POINT,      // Omnidirectional point light
        DIRECTIONAL, // Parallel light (like the sun)
        SPOT,       // Focused beam light
        AREA,       // Area light source
        AMBIENT     // Ambient light
    }
    
    /**
     * Represents the illumination from a light source.
     */
    class Illumination {
        private final Color color;
        private final Vector3D direction;
        private final double intensity;
        private final double distance;
        
        /**
         * Creates a new illumination.
         * 
         * @param color The light color
         * @param direction The light direction
         * @param intensity The light intensity
         * @param distance The distance to the light
         */
        public Illumination(Color color, Vector3D direction, double intensity, double distance) {
            this.color = color;
            this.direction = direction;
            this.intensity = intensity;
            this.distance = distance;
        }
        
        /**
         * Gets the light color.
         * 
         * @return The light color
         */
        public Color getColor() {
            return color;
        }
        
        /**
         * Gets the light direction.
         * 
         * @return The light direction
         */
        public Vector3D getDirection() {
            return direction;
        }
        
        /**
         * Gets the light intensity.
         * 
         * @return The light intensity
         */
        public double getIntensity() {
            return intensity;
        }
        
        /**
         * Gets the distance to the light.
         * 
         * @return The distance to the light
         */
        public double getDistance() {
            return distance;
        }
        
        /**
         * Calculates the final illumination color.
         * 
         * @return The final illumination color
         */
        public renderer.utils.Color getFinalColor() {
            return color.multiply(intensity);
        }
        
        @Override
        public String toString() {
            return String.format("Illumination(color=%s, direction=%s, intensity=%.3f, distance=%.3f)",
                               color, direction, intensity, distance);
        }
    }
} 