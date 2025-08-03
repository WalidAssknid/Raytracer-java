package renderer.core;

import renderer.utils.Vector3D;
import renderer.utils.Matrix4x4;

/**
 * Represents a ray in 3D space with an origin point and direction vector.
 * Used as the fundamental building block for ray tracing operations.
 * 
 * @author 3D Renderer Team
 * @version 1.0
 */
public class Ray {
    private final Vector3D origin;
    private final Vector3D direction;
    
    /**
     * Creates a new ray with the specified origin and direction.
     * The direction will be automatically normalized.
     * 
     * @param origin The starting point of the ray
     * @param direction The direction vector (will be normalized)
     */
    public Ray(Vector3D origin, Vector3D direction) {
        this.origin = origin;
        this.direction = direction.normalize();
    }
    
    /**
     * Creates a ray from origin to a target point.
     * 
     * @param origin The starting point
     * @param target The target point
     * @return A ray pointing from origin to target
     */
    public static Ray fromTo(Vector3D origin, Vector3D target) {
        return new Ray(origin, target.subtract(origin));
    }
    
    /**
     * Gets the origin point of the ray.
     * 
     * @return The origin vector
     */
    public Vector3D getOrigin() {
        return origin;
    }
    
    /**
     * Gets the normalized direction vector of the ray.
     * 
     * @return The direction vector (unit length)
     */
    public Vector3D getDirection() {
        return direction;
    }
    
    /**
     * Calculates a point along the ray at the specified distance.
     * 
     * @param t The distance along the ray
     * @return The point at distance t from the origin
     */
    public Vector3D pointAt(double t) {
        return origin.add(direction.multiply(t));
    }
    
    /**
     * Creates a new ray with a transformed origin and direction.
     * 
     * @param transform The transformation matrix to apply
     * @return A new transformed ray
     */
    public Ray transform(Matrix4x4 transform) {
        Vector3D newOrigin = transform.transformPoint(origin);
        Vector3D newDirection = transform.transformVector(direction);
        return new Ray(newOrigin, newDirection);
    }
    
    /**
     * Reflects the ray around a normal vector.
     * 
     * @param normal The surface normal (should be unit length)
     * @param intersectionPoint The point where the ray intersects the surface
     * @return A new reflected ray
     */
    public Ray reflect(Vector3D normal, Vector3D intersectionPoint) {
        Vector3D reflectedDirection = direction.reflect(normal);
        return new Ray(intersectionPoint, reflectedDirection);
    }
    
    /**
     * Refracts the ray through a surface.
     * 
     * @param normal The surface normal (should be unit length)
     * @param intersectionPoint The point where the ray intersects the surface
     * @param ior The index of refraction ratio
     * @return A new refracted ray, or null if total internal reflection occurs
     */
    public Ray refract(Vector3D normal, Vector3D intersectionPoint, double ior) {
        Vector3D refractedDirection = direction.refract(normal, ior);
        if (refractedDirection.equals(Vector3D.ZERO)) {
            return null; // Total internal reflection
        }
        return new Ray(intersectionPoint, refractedDirection);
    }
    
    /**
     * Creates a ray with a slight offset to prevent self-intersection.
     * 
     * @param offset The offset distance
     * @return A new ray with offset origin
     */
    public Ray offset(double offset) {
        return new Ray(origin.add(direction.multiply(offset)), direction);
    }
    
    /**
     * Creates a ray with a random direction within a cone.
     * 
     * @param angle The cone angle in radians
     * @return A new ray with random direction within the cone
     */
    public Ray randomize(double angle) {
        // Generate a random direction within a cone
        double cosAngle = Math.cos(angle);
        double r1 = Math.random();
        double r2 = Math.random();
        
        double z = cosAngle + (1 - cosAngle) * r1;
        double phi = 2 * Math.PI * r2;
        double sinTheta = Math.sqrt(1 - z * z);
        
        Vector3D randomDir = new Vector3D(
            sinTheta * Math.cos(phi),
            sinTheta * Math.sin(phi),
            z
        );
        
        // Transform the random direction to align with the ray direction
        Vector3D up = Math.abs(direction.y) < 0.9 ? Vector3D.UP : Vector3D.RIGHT;
        Vector3D right = direction.cross(up).normalize();
        Vector3D newUp = right.cross(direction);
        
        Vector3D newDirection = right.multiply(randomDir.x)
                                   .add(newUp.multiply(randomDir.y))
                                   .add(direction.multiply(randomDir.z))
                                   .normalize();
        
        return new Ray(origin, newDirection);
    }
    
    /**
     * Calculates the distance to a point.
     * 
     * @param point The point to measure distance to
     * @return The distance from the ray to the point
     */
    public double distanceTo(Vector3D point) {
        Vector3D toPoint = point.subtract(origin);
        double projection = toPoint.dot(direction);
        Vector3D closestPoint = origin.add(direction.multiply(projection));
        return point.distanceTo(closestPoint);
    }
    
    /**
     * Finds the closest point on the ray to a given point.
     * 
     * @param point The point
     * @return The closest point on the ray
     */
    public Vector3D closestPoint(Vector3D point) {
        Vector3D toPoint = point.subtract(origin);
        double projection = toPoint.dot(direction);
        return origin.add(direction.multiply(projection));
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Ray other = (Ray) obj;
        return origin.equals(other.origin) && direction.equals(other.direction);
    }
    
    @Override
    public int hashCode() {
        return origin.hashCode() * 31 + direction.hashCode();
    }
    
    @Override
    public String toString() {
        return String.format("Ray(origin=%s, direction=%s)", origin, direction);
    }
} 