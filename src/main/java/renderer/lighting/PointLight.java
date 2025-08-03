package renderer.lighting;

import renderer.core.Intersection;
import renderer.utils.Color;
import renderer.utils.Vector3D;

/**
 * Point light implementation.
 * Provides omnidirectional illumination from a point source with distance attenuation.
 * 
 * @author 3D Renderer Team
 * @version 1.0
 */
public class PointLight implements Light {
    private Vector3D position;
    private Color color;
    private double intensity;
    private String name;
    private boolean castsShadows;
    private double shadowSoftness;
    private int shadowSamples;
    
    // Attenuation constants
    private double constantAttenuation;
    private double linearAttenuation;
    private double quadraticAttenuation;
    
    /**
     * Creates a point light with default properties.
     * 
     * @param position The light position
     * @param color The light color
     * @param intensity The light intensity
     */
    public PointLight(Vector3D position, Color color, double intensity) {
        this(position, color, intensity, 1.0, 0.0, 0.0, "PointLight");
    }
    
    /**
     * Creates a point light with custom properties.
     * 
     * @param position The light position
     * @param color The light color
     * @param intensity The light intensity
     * @param constantAttenuation The constant attenuation factor
     * @param linearAttenuation The linear attenuation factor
     * @param quadraticAttenuation The quadratic attenuation factor
     * @param name The light name
     */
    public PointLight(Vector3D position, Color color, double intensity,
                     double constantAttenuation, double linearAttenuation, double quadraticAttenuation,
                     String name) {
        this.position = position;
        this.color = color;
        this.intensity = Math.max(0, intensity);
        this.constantAttenuation = Math.max(0, constantAttenuation);
        this.linearAttenuation = Math.max(0, linearAttenuation);
        this.quadraticAttenuation = Math.max(0, quadraticAttenuation);
        this.name = name;
        this.castsShadows = true;
        this.shadowSoftness = 0.0;
        this.shadowSamples = 1;
    }
    
    @Override
    public Vector3D getPosition() {
        return position;
    }
    
    /**
     * Sets the position of the light.
     * 
     * @param position The new position
     */
    public void setPosition(Vector3D position) {
        this.position = position;
    }
    
    @Override
    public Color getColor() {
        return color;
    }
    
    /**
     * Sets the color of the light.
     * 
     * @param color The new color
     */
    public void setColor(Color color) {
        this.color = color;
    }
    
    @Override
    public double getIntensity() {
        return intensity;
    }
    
    /**
     * Sets the intensity of the light.
     * 
     * @param intensity The new intensity
     */
    public void setIntensity(double intensity) {
        this.intensity = Math.max(0, intensity);
    }
    
    @Override
    public Vector3D getDirection(Vector3D point) {
        return point.subtract(position).normalize();
    }
    
    @Override
    public double getDistance(Vector3D point) {
        return point.distanceTo(position);
    }
    
    @Override
    public double getAttenuation(double distance) {
        if (distance <= 0) {
            return 1.0;
        }
        
        double attenuation = constantAttenuation + 
                           linearAttenuation * distance + 
                           quadraticAttenuation * distance * distance;
        
        return Math.max(0, 1.0 / attenuation);
    }
    
    @Override
    public Illumination calculateIllumination(Intersection intersection) {
        Vector3D point = intersection.getPoint();
        Vector3D direction = getDirection(point);
        double distance = getDistance(point);
        double attenuation = getAttenuation(distance);
        
        return new Illumination(color, direction, intensity * attenuation, distance);
    }
    
    @Override
    public boolean isVisible(Vector3D point) {
        // Point lights are always visible (no directional constraints)
        return true;
    }
    
    @Override
    public LightType getType() {
        return LightType.POINT;
    }
    
    @Override
    public String getName() {
        return name;
    }
    
    @Override
    public void setName(String name) {
        this.name = name;
    }
    
    @Override
    public Light copy() {
        PointLight copy = new PointLight(position, color, intensity,
                                       constantAttenuation, linearAttenuation, quadraticAttenuation, name);
        copy.castsShadows = castsShadows;
        copy.shadowSoftness = shadowSoftness;
        copy.shadowSamples = shadowSamples;
        return copy;
    }
    
    @Override
    public boolean castsShadows() {
        return castsShadows;
    }
    
    @Override
    public void setCastsShadows(boolean castsShadows) {
        this.castsShadows = castsShadows;
    }
    
    @Override
    public double getShadowSoftness() {
        return shadowSoftness;
    }
    
    @Override
    public void setShadowSoftness(double softness) {
        this.shadowSoftness = Math.max(0, Math.min(1, softness));
    }
    
    @Override
    public int getShadowSamples() {
        return shadowSamples;
    }
    
    @Override
    public void setShadowSamples(int samples) {
        this.shadowSamples = Math.max(1, samples);
    }
    
    /**
     * Gets the constant attenuation factor.
     * 
     * @return The constant attenuation
     */
    public double getConstantAttenuation() {
        return constantAttenuation;
    }
    
    /**
     * Sets the constant attenuation factor.
     * 
     * @param constantAttenuation The constant attenuation
     */
    public void setConstantAttenuation(double constantAttenuation) {
        this.constantAttenuation = Math.max(0, constantAttenuation);
    }
    
    /**
     * Gets the linear attenuation factor.
     * 
     * @return The linear attenuation
     */
    public double getLinearAttenuation() {
        return linearAttenuation;
    }
    
    /**
     * Sets the linear attenuation factor.
     * 
     * @param linearAttenuation The linear attenuation
     */
    public void setLinearAttenuation(double linearAttenuation) {
        this.linearAttenuation = Math.max(0, linearAttenuation);
    }
    
    /**
     * Gets the quadratic attenuation factor.
     * 
     * @return The quadratic attenuation
     */
    public double getQuadraticAttenuation() {
        return quadraticAttenuation;
    }
    
    /**
     * Sets the quadratic attenuation factor.
     * 
     * @param quadraticAttenuation The quadratic attenuation
     */
    public void setQuadraticAttenuation(double quadraticAttenuation) {
        this.quadraticAttenuation = Math.max(0, quadraticAttenuation);
    }
    
    /**
     * Sets the attenuation factors for realistic light falloff.
     * 
     * @param constant The constant attenuation
     * @param linear The linear attenuation
     * @param quadratic The quadratic attenuation
     */
    public void setAttenuation(double constant, double linear, double quadratic) {
        this.constantAttenuation = Math.max(0, constant);
        this.linearAttenuation = Math.max(0, linear);
        this.quadraticAttenuation = Math.max(0, quadratic);
    }
    
    /**
     * Creates a point light with realistic attenuation.
     * 
     * @param position The light position
     * @param color The light color
     * @param intensity The light intensity
     * @param range The effective range of the light
     * @return A point light with appropriate attenuation
     */
    public static PointLight createWithRange(Vector3D position, Color color, double intensity, double range) {
        // Calculate attenuation factors for the given range
        // At range distance, the light should have 1% of its original intensity
        double targetIntensity = 0.01;
        double rangeSquared = range * range;
        
        double quadratic = (1.0 - targetIntensity) / (targetIntensity * rangeSquared);
        double linear = 0.0;
        double constant = 1.0;
        
        return new PointLight(position, color, intensity, constant, linear, quadratic, "RangeLight");
    }
    
    @Override
    public String toString() {
        return String.format("PointLight(name=%s, position=%s, color=%s, intensity=%.2f, attenuation=(%.2f,%.2f,%.2f))",
                           name, position, color, intensity, constantAttenuation, linearAttenuation, quadraticAttenuation);
    }
} 