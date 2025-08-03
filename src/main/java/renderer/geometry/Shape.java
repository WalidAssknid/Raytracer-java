package renderer.geometry;

import renderer.core.Intersection;
import renderer.core.Ray;
import renderer.materials.Material;
import renderer.utils.Matrix4x4;
import renderer.utils.Vector3D;

/**
 * Interface for all 3D shapes in the renderer.
 * Defines the contract for intersection testing and geometric operations.
 * 
 * @author 3D Renderer Team
 * @version 1.0
 */
public interface Shape {
    
    /**
     * Tests for intersection between a ray and this shape.
     * 
     * @param ray The ray to test against
     * @return The intersection information, or null if no intersection
     */
    Intersection intersect(Ray ray);
    
    /**
     * Tests for intersection between a ray and this shape within a distance range.
     * 
     * @param ray The ray to test against
     * @param minDistance The minimum distance to consider
     * @param maxDistance The maximum distance to consider
     * @return The intersection information, or null if no intersection in range
     */
    Intersection intersect(Ray ray, double minDistance, double maxDistance);
    
    /**
     * Gets the material of this shape.
     * 
     * @return The material
     */
    Material getMaterial();
    
    /**
     * Sets the material of this shape.
     * 
     * @param material The new material
     */
    void setMaterial(Material material);
    
    /**
     * Gets the transformation matrix of this shape.
     * 
     * @return The transformation matrix
     */
    Matrix4x4 getTransform();
    
    /**
     * Sets the transformation matrix of this shape.
     * 
     * @param transform The new transformation matrix
     */
    void setTransform(Matrix4x4 transform);
    
    /**
     * Gets the inverse transformation matrix of this shape.
     * 
     * @return The inverse transformation matrix
     */
    Matrix4x4 getInverseTransform();
    
    /**
     * Gets the inverse transpose transformation matrix of this shape.
     * 
     * @return The inverse transpose transformation matrix
     */
    Matrix4x4 getInverseTransposeTransform();
    
    /**
     * Gets the bounding box of this shape.
     * 
     * @return The bounding box as [minX, minY, minZ, maxX, maxY, maxZ]
     */
    double[] getBoundingBox();
    
    /**
     * Gets the center point of this shape.
     * 
     * @return The center point
     */
    Vector3D getCenter();
    
    /**
     * Gets the surface area of this shape.
     * 
     * @return The surface area
     */
    double getSurfaceArea();
    
    /**
     * Gets the volume of this shape.
     * 
     * @return The volume
     */
    double getVolume();
    
    /**
     * Checks if a point is inside this shape.
     * 
     * @param point The point to test
     * @return true if the point is inside the shape
     */
    boolean contains(Vector3D point);
    
    /**
     * Gets the surface normal at a given point on the shape.
     * 
     * @param point The point on the surface
     * @return The surface normal (unit vector)
     */
    Vector3D getNormal(Vector3D point);
    
    /**
     * Gets the closest point on the surface to a given point.
     * 
     * @param point The point
     * @return The closest point on the surface
     */
    Vector3D getClosestPoint(Vector3D point);
    
    /**
     * Calculates texture coordinates for a given point on the surface.
     * 
     * @param point The point on the surface
     * @return Texture coordinates [u, v] in range [0, 1]
     */
    double[] getTextureCoordinates(Vector3D point);
    
    /**
     * Gets the name of this shape.
     * 
     * @return The shape name
     */
    String getName();
    
    /**
     * Sets the name of this shape.
     * 
     * @param name The new name
     */
    void setName(String name);
    
    /**
     * Creates a copy of this shape.
     * 
     * @return A new instance with the same properties
     */
    Shape copy();
    
    /**
     * Checks if this shape is emissive (light-emitting).
     * 
     * @return true if the shape emits light
     */
    boolean isEmissive();
    
    /**
     * Checks if this shape is transparent.
     * 
     * @return true if the shape is transparent
     */
    boolean isTransparent();
    
    /**
     * Checks if this shape is reflective.
     * 
     * @return true if the shape reflects light
     */
    boolean isReflective();
} 